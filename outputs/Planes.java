package trail;
import android.media.Image;
import java.nio.ByteBuffer;
public class Planes {
 public static int copy(Image im,ByteBuffer target){
  Image.Plane[] p=im.getPlanes();
  ByteBuffer out=target.duplicate(),y=p[0].getBuffer().duplicate();
  if(p.length==1){if(out.remaining()<y.remaining())return -1;out.put(y);return 0;}
  int w=im.getWidth(),h=im.getHeight(),stride=p[0].getRowStride();
  if(p.length!=3||out.remaining()<w*h*3/2)return -1;
  int pitch=out.remaining()>=stride*h*3/2?stride:w,base=out.position();
  for(int r=0;r<h;r++){
   y.limit(r*stride+w);y.position(r*stride);out.position(base+pitch*r);out.put(y);
  }
  ByteBuffer v=p[2].getBuffer().duplicate(),u=p[1].getBuffer().duplicate();
  for(int r=0;r<h/2;r++){
   out.position(base+pitch*(h+r));
   int row=r*p[2].getRowStride();
   if(p[2].getPixelStride()==2 && row+w<=v.capacity()){
    v.limit(row+w);v.position(row);out.put(v);
   }else{
    v.clear();
    for(int c=0;c<w/2;c++){
     out.put(v.get(row+c*p[2].getPixelStride()));
     out.put(u.get(r*p[1].getRowStride()+c*p[1].getPixelStride()));
    }
   }
  }
  return 0;
 }
 public static int nativeGetDataSpaceFromImage(Image im){return im.getDataSpace();}
 public static int nativeGetJpegSize(Image im){return im.getPlanes()[0].getBuffer().remaining();}
 public static ByteBuffer nativeGetBufferFromImage(Image im){
  Image.Plane[] planes=im.getPlanes();
  if(planes.length==1)return planes[0].getBuffer().slice();
  ByteBuffer out=ByteBuffer.allocateDirect(planes[0].getRowStride()*im.getHeight()*3/2);
  if(copy(im,out)!=0)throw new IllegalArgumentException("image format");
  return out;
 }
}
