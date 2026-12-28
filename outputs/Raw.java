package trail;
import android.content.*;
import android.hardware.camera2.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Log;
import java.io.*;
import java.lang.ref.WeakReference;

public class Raw extends CameraCaptureSession.CaptureCallback {
 static final String TAG="IntervalRaw";
 static volatile WeakReference<ImageReader> stream;
 static volatile WeakReference<CameraCaptureSession> live;
 static volatile TotalCaptureResult last;
 static volatile String rawId;
 static volatile WeakReference<ImageReader> jpegStream;
 // Mirror ZoomController levels, indexed by Samsung's device IDs.
 static final java.util.concurrent.ConcurrentHashMap<String,Integer> levels=new java.util.concurrent.ConcurrentHashMap<String,Integer>();
 public static void lensLevel(int device,int level){
  if(device<0||level<=0)return;
  Integer old=levels.put(String.valueOf(device),level);
  if(old==null||old.intValue()!=level)Log.i(TAG,"Samsung device="+device+" level="+level);
 }
 static final class Lens {
  final String id;
  final android.graphics.Rect active;
  final android.hardware.camera2.params.StreamConfigurationMap map;
  final float ratio;
  final boolean physical,front;
  static float scale(CameraCharacteristics c){
   float[] f=c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
   android.util.SizeF size=c.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE);
   return f!=null&&f.length>0&&size!=null&&size.getWidth()>0?f[0]/size.getWidth():0;
  }
  static boolean rear(CameraCharacteristics c){
   return Integer.valueOf(CameraCharacteristics.LENS_FACING_BACK).equals(c.get(CameraCharacteristics.LENS_FACING));
  }
  Lens(CameraManager mgr,String name)throws Exception{
   id=name;
   CameraCharacteristics c=mgr.getCameraCharacteristics(name);
   active=c.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
   map=c.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
   front=Integer.valueOf(CameraCharacteristics.LENS_FACING_FRONT).equals(c.get(CameraCharacteristics.LENS_FACING));
   physical=rear(c)&&c.getPhysicalCameraIds().isEmpty();
   float base=0;
   try{
    Class<?> ids=Class.forName("com.samsung.android.app.galaxyraw.engine.request.CameraId");
    Object normal=ids.getMethod("getCameraIDByLensType",int.class).invoke(null,0);
    String main=String.valueOf(ids.getMethod("getDeviceId",int.class).invoke(null,normal));
    base=scale(mgr.getCameraCharacteristics(main));
    Log.i(TAG,"Samsung main="+main);
   }catch(Exception ex){Log.w(TAG,"Unknown primary lens",ex);}
   ratio=base>0&&rear(c)?scale(c)/base:0;
   Log.i(TAG,"lens="+id+" active="+active+" optical="+ratio+" physical="+physical+
    " RAW="+java.util.Arrays.toString(map==null?null:map.getOutputSizes(32)));
  }
  android.util.Size select(int w,int h,int format){
   if(map==null||active==null||(format!=32&&format!=256&&format!=35))return null;
   android.util.Size[] sizes=map.getOutputSizes(format);
   if(sizes==null)return null;
   android.util.Size best=null;
   double score=Double.MAX_VALUE;
   for(android.util.Size size:sizes){
    int x=size.getWidth(),y=size.getHeight();
    if(x==w&&y==h)return size;
    if(format!=32&&(x>active.width()||y>active.height()))continue;
    double aspect=Math.abs((double)x*h/(y*(double)w)-1);
    double distance=Math.abs(Math.log((double)x*y/(w*(double)h)));
    double cost=aspect*20+distance;
    if(cost<score){best=size;score=cost;}
   }
   return best;
  }
 }
 static volatile Lens lens;
 static synchronized Lens profile(String id){
  if(lens!=null&&id.equals(lens.id))return lens;
  lens=null;
  Context context=app;
  if(context==null&&Interval.current!=null)context=Interval.current.a;
  if(context!=null)try{
   lens=new Lens((CameraManager)context.getSystemService(Context.CAMERA_SERVICE),id);
  }catch(Exception e){Log.w(TAG,"Keep native camera configuration for "+id,e);}
  return lens;
 }
 public static Object physicalSetting(CaptureRequest.Key<?> key,Object value){
  Lens l=lens;
  if(l==null||!l.physical||l.ratio<1.4f||key==null||l.active==null)return value;
  // Samsung may request the nominal optical step again on a fixed lens.
  Integer level=levels.get(l.id);
  float nominal=level==null?l.ratio:level/1000f;
  if(Math.abs(nominal-l.ratio)>l.ratio*.08f)nominal=l.ratio;
  if("samsung.android.scaler.zoomRatio".equals(key.getName())&&value instanceof Float){
   float factor=(Float)value;
   if(factor>=nominal-.01f)return Float.valueOf(Math.max(1f,factor/nominal));
  }
  if(CaptureRequest.SCALER_CROP_REGION.equals(key)&&value instanceof android.graphics.Rect){
   android.graphics.Rect r=(android.graphics.Rect)value,a=l.active;
   if(r.width()>0&&r.height()>0&&r.width()*nominal<=a.width()+2&&r.height()*nominal<=a.height()+2
      &&r.centerX()==a.centerX()&&r.centerY()==a.centerY()){
    int x=Math.min(a.width()/2,Math.round(r.width()*nominal/2));
    int y=Math.min(a.height()/2,Math.round(r.height()*nominal/2));
    return new android.graphics.Rect(a.centerX()-x,a.centerY()-y,a.centerX()+x,a.centerY()+y);
   }
  }
  return value;
 }
 public static ImageReader pictureReader(int w,int h,int format,int max,String id){
  Lens l=profile(id);
  if(format==32){rawId=id;last=null;live=null;}
  if(l!=null)try{
   android.util.Size size=l.select(w,h,format);
   if(size!=null){w=size.getWidth();h=size.getHeight();}
  }catch(RuntimeException e){Log.w(TAG,"Keep native stream size",e);}
  Log.i(TAG,"reader lens="+id+" format="+format+" "+w+"x"+h);
  ImageReader reader=ImageReader.newInstance(w,h,format,(format==35||format==32||format==256)?Math.max(max,3):max);
  if(format==35)yuvStream=new WeakReference<ImageReader>(reader);if(format==256)jpegStream=new WeakReference<ImageReader>(reader);
  return reader;
 }

 static volatile WeakReference<ImageReader> yuvStream;
 boolean heif;
 static class EncoderThread {
  static final HandlerThread thread=new HandlerThread("IntervalHeif");
  static {thread.start();}
  static final Handler handler=new Handler(thread.getLooper());
 }
 static byte[] planar(Image im){
  int w=im.getWidth(),h=im.getHeight(),off=0;
  byte[] data=new byte[w*h*3/2];
  for(int i=0;i<3;i++){
   Image.Plane p=im.getPlanes()[i];
   java.nio.ByteBuffer buf=p.getBuffer().duplicate();
   int cols=i==0?w:w/2,rows=i==0?h:h/2,step=p.getPixelStride(),start=buf.position();
   byte[] line=new byte[(cols-1)*step+1];
   for(int row=0;row<rows;row++){
    buf.position(start+row*p.getRowStride());
    if(step==1){buf.get(data,off,cols);off+=cols;}
    else{buf.get(line);for(int j=0;j<line.length;j+=step)data[off++]=line[j];}
   }
  }
  return data;
 }
 void encode(ContentResolver cr,Uri uri)throws Exception{
  long start=SystemClock.elapsedRealtime();
  ParcelFileDescriptor fd=cr.openFileDescriptor(uri,"rw");
  try{
   androidx.heifwriter.HeifWriter writer=new androidx.heifwriter.HeifWriter.Builder(
    fd.getFileDescriptor(),jpeg.getWidth(),jpeg.getHeight(),androidx.heifwriter.HeifWriter.INPUT_MODE_BUFFER)
    .setHandler(EncoderThread.handler).setQuality(90).setRotation(angle).build();
   try{writer.start();writer.addYuvBuffer(35,planar(jpeg));writer.stop(10000);}
   finally{writer.close();}
  }finally{fd.close();}
  Log.i(TAG,"HEIF "+jpeg.getWidth()+"x"+jpeg.getHeight()+" rotation="+angle+" ms="+(SystemClock.elapsedRealtime()-start));
 }
 static volatile Raw pending;
 static class Background {
  static final HandlerThread thread=new HandlerThread("IntervalStore");
  static {thread.start();}
  static final Handler writer=new Handler(thread.getLooper());
 }
 final int session;
 final String destination;
 boolean pipelined;

 static final HandlerThread worker=new HandlerThread("DngWriter");
 static {worker.start();}
 static final Handler io=new Handler(worker.getLooper());
 public static void reader(ImageReader r){

  if(r.getImageFormat()==32){
   stream=new WeakReference<ImageReader>(r);
   Log.i(TAG,"RAW "+r.getWidth()+"x"+r.getHeight());
  }
 }
 public static void preview(CameraCaptureSession s,CaptureRequest q,TotalCaptureResult result){
  if(!s.getDevice().getId().equals(rawId))return;
  if(live==null||live.get()!=s){live=new WeakReference<CameraCaptureSession>(s);Log.i(TAG,"preview "+rawId+" crop="+result.get(CaptureResult.SCALER_CROP_REGION)+" zoom="+result.get(CaptureResult.CONTROL_ZOOM_RATIO));}
  last=result;
 }
 final boolean lossless,vignette,distortion;
 final Interval owner;
 final int token;
 final ImageReader input;
 final CameraCharacteristics cc;
 Image image,jpeg;
 ImageReader jpgReader;
 int format,angle;
 TotalCaptureResult meta;
 void writeRaw(DngCreator creator,OutputStream out,android.media.Image image)throws IOException{
  if(vignette&&distortion){creator.writeImage(out,image);return;}
  LensHeader header=new LensHeader(out,vignette,distortion);
  creator.writeImage(header,image);
  header.finish();
 }
 Raw(Interval c,ImageReader r,CameraCharacteristics info){
  owner=c;
  lossless=Interval.rawEnabled(c.a,Interval.LOSSLESS_KEY);
  vignette=Interval.rawEnabled(c.a,Interval.VIGNETTE_KEY);
  distortion=Interval.rawEnabled(c.a,Interval.DISTORTION_KEY);
  token=c.id;session=c.session;destination=c.destination;input=r;cc=info;}
 // Reuse the still template only within a single burst. Camera2 build() takes
 // a snapshot. Exposure, focus and rotation are updated before each request.
 static final class Burst {
  final CameraCaptureSession session;
  final CameraCharacteristics info;
  final CaptureRequest.Builder builder;
  final ImageReader raw,other;
  Burst(Interval c,CameraCaptureSession s,ImageReader r,ImageReader j)throws Exception{
   session=s;raw=r;other=j;
   CameraDevice camera=s.getDevice();
   info=((CameraManager)c.a.getSystemService("camera")).getCameraCharacteristics(camera.getId());
   builder=camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
   if(raw!=null)builder.addTarget(raw.getSurface());
   if(other!=null){builder.addTarget(other.getSurface());builder.set(CaptureRequest.JPEG_QUALITY,(byte)97);}
  }
 }
 static void shoot(Interval c,long manual)throws Exception{
  CameraCaptureSession s=live==null?null:live.get();
  ImageReader r=stream==null?null:stream.get();
  TotalCaptureResult m=last;
  if(s==null||r==null||m==null||pending!=null)throw new IOException("RAW not ready");
  CameraDevice camera=s.getDevice();
  if(!camera.getId().equals(rawId))throw new IOException("Switching lens");
  Object presenter=Interval.presenter==null?null:Interval.presenter.get();
  int option=presenter==null?1:(Integer)presenter.getClass().getMethod("intervalFormat").invoke(presenter);
  boolean useHeif=c.heifMode>=3;int format=useHeif?(c.heifMode==4?2:1):option==0?2:option==1?0:1;
  int meter=presenter==null?-1:(Integer)presenter.getClass().getMethod("intervalMeter").invoke(presenter);
  ImageReader jr=useHeif?(yuvStream==null?null:yuvStream.get()):jpegStream==null?null:jpegStream.get();
  if(format!=0&&jr==null)throw new IOException(useHeif?"YUV not ready":"JPEG not ready");
  ImageReader rawTarget=format==1?null:r,otherTarget=format==0?null:jr;
  Burst burst=c.burst;
  if(burst==null||burst.session!=s||burst.raw!=rawTarget||burst.other!=otherTarget){
   burst=new Burst(c,s,rawTarget,otherTarget);
   if(c.enabled)c.burst=burst;
  }
  CameraCharacteristics info=burst.info;
  CaptureRequest.Builder b=burst.builder;
  int rotation=c.a.getDisplay().getRotation()*90;
  boolean front=Integer.valueOf(CameraCharacteristics.LENS_FACING_FRONT).equals(info.get(CameraCharacteristics.LENS_FACING));
  int angle=(info.get(CameraCharacteristics.SENSOR_ORIENTATION)+(front?rotation:-rotation)+360)%360;
  Log.i(TAG,"format="+format+" meter="+meter);
  if(format!=0)b.set(CaptureRequest.JPEG_ORIENTATION,angle);
  Long time=m.get(CaptureResult.SENSOR_EXPOSURE_TIME);
  Integer iso=m.get(CaptureResult.SENSOR_SENSITIVITY);
  Float focus=m.get(CaptureResult.LENS_FOCUS_DISTANCE);
  if(manual>0)time=manual;if(time==null||iso==null||focus==null)c.burst=null;
  if(time!=null&&iso!=null){
   b.set(CaptureRequest.CONTROL_AE_MODE,0);
   b.set(CaptureRequest.SENSOR_EXPOSURE_TIME,time);
   b.set(CaptureRequest.SENSOR_SENSITIVITY,iso);
   b.set(CaptureRequest.SENSOR_FRAME_DURATION,Math.max(time,33333333L));
  }
  if(focus!=null){b.set(CaptureRequest.CONTROL_AF_MODE,0);b.set(CaptureRequest.LENS_FOCUS_DISTANCE,focus);}
  if(time!=null&&time>0&&iso!=null){
   c.details=(time>=1000000000L?new java.text.DecimalFormat("0.##").format(time/1e9)+"s":"1/"+Math.round(1e9/time)+"s")+"   ISO "+iso;
   if(!c.enabled||c.period!=0)c.render();
  }
  Log.i(TAG,"capture "+camera.getId()+" ns="+time+" manual="+manual+" ISO="+iso);
  Raw job=new Raw(c,r,info);job.heif=useHeif;job.pipelined=c.enabled;job.format=format;job.angle=angle;job.jpgReader=jr;pending=job;
  try{s.capture(b.build(),job,io);}catch(Exception e){pending=null;throw e;}
 }
 public static boolean take(ImageReader r){
  final Raw j=pending;
  if(j==null||(j.input!=r&&j.jpgReader!=r))return false;
  final Image x=r.acquireNextImage();
  if(x!=null)io.post(new Runnable(){public void run(){
   if(pending!=j){x.close();return;}
   j.accept(x);j.write();
  }});
  return true;
 }
 void accept(Image x){
  if(x==null)return;
  if(meta!=null&&x.getTimestamp()!=meta.get(CaptureResult.SENSOR_TIMESTAMP).longValue()){x.close();return;}
  if(x.getFormat()==256||x.getFormat()==35){if(jpeg!=null)jpeg.close();jpeg=x;}
  else{if(image!=null)image.close();image=x;}
 }
 public void onCaptureCompleted(CameraCaptureSession s,CaptureRequest q,TotalCaptureResult result){
  if(pending!=this)return;
  meta=result;Log.i(TAG,"exposure sensor="+result.get(CaptureResult.SENSOR_TIMESTAMP)+" actualNs="+result.get(CaptureResult.SENSOR_EXPOSURE_TIME));signal(2);write();
  // Samsung may leave the picture listener detached outside its own capture.
  if(pending==this)io.postDelayed(new Runnable(){
   int attempts;
   public void run(){
    if(pending!=Raw.this)return;
    try{
     if(format!=1&&image==null)accept(input.acquireNextImage());
     if(format!=0&&jpeg==null)accept(jpgReader.acquireNextImage());
     write();if(pending!=Raw.this)return;
     if(++attempts<500){io.postDelayed(this,8);return;}
    }catch(Exception e){Log.e(TAG,"read",e);}
    Log.e(TAG,"missing image");end(4);
   }
  },5);
 }
 public void onCaptureFailed(CameraCaptureSession s,CaptureRequest q,CaptureFailure f){
  Log.e(TAG,"failure "+f.getReason());if(pending==this)end(4);
 }
 void signal(final int type){
  owner.h.post(new Runnable(){public void run(){
   if(Interval.current==owner&&owner.id==token&&owner.busy)owner.receive(type);
  }});
 }
 void end(int type){
  if(jpeg!=null){jpeg.close();jpeg=null;}
  if(image!=null){image.close();image=null;}
  if(pending==this)pending=null;
  if(type!=0)signal(type);
 }
 static void cancel(final Interval owner){
  final Raw j=pending;
  if(j!=null&&j.owner==owner)io.post(new Runnable(){public void run(){if(pending==j)j.end(0);}});
 }
 void write(){
  if(meta==null)return;
  long stamp=meta.get(CaptureResult.SENSOR_TIMESTAMP);
  if(image!=null&&image.getTimestamp()!=stamp){image.close();image=null;}
  if(jpeg!=null&&jpeg.getTimestamp()!=stamp){jpeg.close();jpeg=null;}
  if((format!=1&&image==null)||(format!=0&&jpeg==null))return;
  if(!pipelined){store(stamp);return;}
  // Both images and metadata now belong to this job. Release the camera slot,
  // but keep the image planes alive until the writer has finished with them.
  pending=null;
  final long sensor=stamp;
  owner.h.post(new Runnable(){public void run(){
   if(Interval.current==owner&&owner.id==token&&owner.active)owner.queued();
  }});
  Background.writer.post(new Runnable(){public void run(){store(sensor);}});
 }
 void finishWrite(final boolean ok){
  if(!pipelined){end(ok?3:4);return;}
  end(0);
  owner.h.post(new Runnable(){public void run(){
   if(Interval.current==owner&&owner.session==session&&owner.active)owner.stored(ok);
  }});
 }
 void store(long stamp){
  ContentResolver cr=owner.a.getContentResolver();
  java.util.List<Uri> files=new java.util.ArrayList<Uri>();
  String base="Interval_"+System.currentTimeMillis();
  try{
   for(int i=0;i<2;i++){
    boolean raw=i==0;
    if((raw&&format==1)||(!raw&&format==0))continue;
    String file=base+(raw?".dng":heif?".heic":".jpg");
    ContentValues v=new ContentValues();
    v.put("_display_name",file);v.put("mime_type",raw?"image/x-adobe-dng":heif?"image/heic":"image/jpeg");
    v.put("relative_path",destination);v.put("is_pending",1);
    Uri uri=cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
    if(uri==null)throw new IOException("insert failed");
    files.add(uri);
    long expected=raw?(long)image.getWidth()*image.getHeight()*2:1024L;
    if(!raw&&heif)encode(cr,uri);else {OutputStream out=cr.openOutputStream(uri);
    try{
     if(raw){
      DngCreator d=new DngCreator(cc,meta);
      try{
       d.setOrientation(new int[]{1,6,3,8}[angle/90]);
       Runtime rt=Runtime.getRuntime();
       long available=rt.maxMemory()-rt.totalMemory()+rt.freeMemory();
       if(lossless&&available>expected*3+16777216L){
        int w=image.getWidth(),h=image.getHeight();
        LosslessDng data=new LosslessDng(w*h);
        writeRaw(d,data,image);
        expected=data.save(out,w,h);
        Log.i(TAG,"DNG original="+data.size()+" stored="+expected);
       }else writeRaw(d,out,image);
      }finally{d.close();}
     }else{
      java.nio.ByteBuffer b=jpeg.getPlanes()[0].getBuffer().duplicate();
      if(b.remaining()<4||b.get(0)!=(byte)255||b.get(1)!=(byte)216)throw new IOException("invalid JPEG");
      java.nio.channels.WritableByteChannel ch=java.nio.channels.Channels.newChannel(out);
      while(b.hasRemaining())ch.write(b);
     }
    }finally{out.close();}}
    ParcelFileDescriptor fd=cr.openFileDescriptor(uri,"r");
    long bytes=fd.getStatSize();fd.close();
    if(bytes<expected)throw new IOException("short file");
    Log.i(TAG,"wrote "+file+" bytes="+bytes+" sensor="+stamp);
   }
   ContentValues pub=new ContentValues();pub.put("is_pending",0);
   for(Uri u:files)if(cr.update(u,pub,null,null)!=1)throw new IOException("publish failed");
   if(!pipelined)Interval.refreshGallery();
   Log.i(TAG,"published "+base+" files="+files.size());finishWrite(true);
  }catch(Exception e){
   Log.e(TAG,"save",e);
   for(Uri u:files)try{cr.delete(u,null,null);}catch(Exception ignored){}
   finishWrite(false);
  }
 }
 static Context app;
 public static void saveMultiExposure(java.nio.ByteBuffer b,long when,Object type){saveLab("Multi",b,when,type);}
 public static void saveAstro(java.nio.ByteBuffer b,long when,Object type){saveLab("Astro",b,when,type);}
 static void saveLab(final String mode,java.nio.ByteBuffer buffer,long when,Object type){
  java.nio.ByteBuffer b=buffer.duplicate();b.rewind();
  final int marker=b.remaining()>=2?(b.get(0)&255)*256+(b.get(1)&255):0;
  final boolean raw=marker==0x4949||marker==0x4d4d;
  Log.i(TAG,mode+" output "+type+" time="+when+" size="+b.remaining()+" header="+marker);
  if(!raw&&marker!=0xffd8){Log.e(TAG,"Unexpected lab output");return;}
  final byte[] data=new byte[b.remaining()];b.get(data);
  final String name=mode+"_"+(when>0?when:System.currentTimeMillis())+(raw?".dng":".jpg");
  io.post(new Runnable(){public void run(){
   ContentResolver cr=app.getContentResolver();Uri uri=null;
   try{
    ContentValues v=new ContentValues();
    v.put("_display_name",name);v.put("mime_type",raw?"image/x-adobe-dng":"image/jpeg");
    v.put("relative_path","DCIM/Interval/");v.put("is_pending",1);
    uri=cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
    if(uri==null)throw new IOException("insert");
    OutputStream out=cr.openOutputStream(uri);
    try{out.write(data);}finally{out.close();}
    ParcelFileDescriptor fd=cr.openFileDescriptor(uri,"r");
    try{if(fd.getStatSize()!=data.length)throw new IOException("size");}finally{fd.close();}
    v.clear();v.put("is_pending",0);
    if(cr.update(uri,v,null,null)!=1)throw new IOException("publish");
    Interval.refreshGallery();
    Log.i(TAG,"published "+name);
    if(raw)notice(Ui.SAVED.get()+name);
   }catch(Exception e){
    Log.e(TAG,"Lab save",e);if(uri!=null)try{cr.delete(uri,null,null);}catch(Exception ignored){}
    notice(Ui.SAVE_ERROR.get()+name);
   }
  }});
 }
 static void notice(final String msg){
  new Handler(Looper.getMainLooper()).post(new Runnable(){public void run(){android.widget.Toast.makeText(app,msg,0).show();}});
 }
}

