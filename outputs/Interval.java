package trail;
import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;

import java.lang.ref.WeakReference;

public class Interval implements Runnable, View.OnClickListener {
 static WeakReference<Object> shutter;
 static volatile Interval current; static WeakReference<Object> presenter; public static void pro(Object p){
  presenter=new WeakReference<Object>(p);
  final Interval c=current;
  if(c!=null)c.h.post(new Runnable(){public void run(){if(current==c)c.place();}});
 }
 public static void bind(Object o){shutter=new WeakReference<Object>(o);}
 public static void attach(final Activity a){
  if(current!=null)detach(current.a);
  current=new Interval(a);
  refreshGallery();
 }
 public static void detach(Activity a){
  Interval c=current;
  if(c!=null && c.a==a){
   current=null;c.stop("");
   c.dispose();
  }
 }
 Activity a;  Handler h=new Handler(Looper.getMainLooper());
 int total,seconds,count,errors;
 volatile int id;
 long start;
 boolean active,busy,exposed,raw,keep;
 float brightness;
 FrameLayout layer;
 TextView status;
 View timer,release,guard;

 int yellow=0xffffcf36,white=0xfffafafa,muted=0xffb7b7bd,card=0xff343438;
 int dp(int v){return Math.round(v*a.getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable bg(int color,int radius){
  android.graphics.drawable.GradientDrawable b=new android.graphics.drawable.GradientDrawable();
  b.setColor(color);b.setCornerRadius(dp(radius));return b;
 }
 TextView text(String s,int size,int color){
  TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);return t;
 }
 class TimerIcon extends View{
  android.graphics.Paint p=new android.graphics.Paint(1);
  TimerIcon(){super(a);setContentDescription(Ui.TITLE.get());setOnClickListener(Interval.this);}
  protected void onDraw(android.graphics.Canvas c){
   float k=getWidth()/48f;c.scale(k,k);
   p.setStyle(android.graphics.Paint.Style.FILL);p.setColor(isPressed()?0xff656565:(enabled||active)?yellow:0xff404040);
   c.drawCircle(24,24,18,p);
   if(active){p.setColor(0xff171717);c.drawRoundRect(17,17,31,31,3,3,p);return;}
   p.setColor(enabled?0xff141414:white);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(2.1f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
   c.drawCircle(24,26,9,p);c.drawLine(21,13,27,13,p);c.drawLine(24,13,24,16,p);
   c.drawLine(31,19,33,17,p);c.drawLine(24,26,27,21,p);
  }
 }
 Interval(Activity activity){
  a=activity;Ui.select(activity);Raw.app=a.getApplicationContext();
  prefs=a.getSharedPreferences("interval_ui",0);
  total=prefs.getInt("count",200);seconds=prefs.getInt("sec",5);enabled=prefs.getBoolean("enabled",false);
  layer=new FrameLayout(a);
  timer=new TimerIcon();release=new View(a);release.setContentDescription(enabled?Ui.START.get():Ui.SINGLE.get());
  release.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
   if(active)stop(Ui.STOPPED.get());else begin();
  }});
  status=text("",14,white);status.setPadding(dp(13),dp(7),dp(13),dp(7));status.setBackground(bg(0xda18181a,18));
  status.setVisibility(View.GONE);status.setOnClickListener(this);
  setupGallery();setupFormats();
  guard=new View(a);guard.setClickable(true);guard.setVisibility(8);guard.setContentDescription(Ui.LOCK.get());layer.addView(guard,-1,-1);
  layer.addView(timer,dp(48),dp(48));layer.addView(release,dp(78),dp(78));
  layer.addView(status,new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  panelUI();a.addContentView(layer,new FrameLayout.LayoutParams(-1,-1));
  layer.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener(){
   public void onGlobalLayout(){if(current==Interval.this)place();}
  });
 }
 TextView formatBadge;
 LinearLayout formats;
 final String[] names={"RAW\nJPEG","RAW","JPEG","HEIF","RAW\nHEIF"};
 final String[] commands={"RAW_AND_JPEG","RAW_ONLY","JPEG"};
 int heifMode;
 View formatView(String suffix){
  return a.getWindow().getDecorView().findViewWithTag("PICTURE_FORMAT_INDICATOR_"+suffix);
 }
 void setupFormats(){
  heifMode=prefs.getInt("heif",0);
  formatBadge=text("",10,white);formatBadge.setBackgroundColor(0xff191919);
  formatBadge.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
  formatBadge.setVisibility(View.GONE);layer.addView(formatBadge,dp(40),dp(36));
  formats=new LinearLayout(a);formats.setBackground(bg(0xff212124,23));formats.setVisibility(View.GONE);
  for(int i=0;i<names.length;i++){
   final int k=i;TextView item=text(names[i],12,white);item.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
   item.setSoundEffectsEnabled(false);
   item.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
    if(active||busy)return;
    View nativeItem=formatView(commands[k==4?0:k==3?2:k]);
    if(nativeItem==null)return;
    heifMode=k>=3?k:0;prefs.edit().putInt("heif",heifMode).apply();
    android.util.Log.i("IntervalRaw","selected="+k);
    nativeItem.performClick();formats.setVisibility(View.GONE);
    h.postDelayed(new Runnable(){public void run(){if(current==Interval.this)place();}},300);
   }});
   formats.addView(item,new LinearLayout.LayoutParams(0,-1,1));
  }
  layer.addView(formats,dp(318),dp(48));
 }
 void placeFormats(boolean labs){
  View key=formatView("MENU"),opt=formatView("RAW_ONLY");
  android.graphics.Rect rect=new android.graphics.Rect();
  int[] pos=new int[2];layer.getLocationInWindow(pos);
  if(!labs&&heifMode>=3&&key!=null&&key.isShown()&&key.getGlobalVisibleRect(rect)){
   formatBadge.setX(rect.centerX()-pos[0]-dp(20));formatBadge.setY(rect.centerY()-pos[1]-dp(18));
   formatBadge.setRotation(key.getRotation());
   if(!names[heifMode].equals(formatBadge.getText().toString()))formatBadge.setText(names[heifMode]);
   formatBadge.setVisibility(View.VISIBLE);
  }else formatBadge.setVisibility(View.GONE);
  if(!labs&&opt!=null&&opt.isShown()&&opt.getGlobalVisibleRect(rect)&&rect.height()>dp(20)){
   int sel=heifMode;
   if(sel==0)for(int i=0;i<3;i++){View v=formatView(commands[i]);if(v!=null&&v.isSelected())sel=i;}
   for(int i=0;i<5;i++)((TextView)formats.getChildAt(i)).setTextColor(i==sel?yellow:white);
   formats.setX(Math.max(0,Math.min(layer.getWidth()-dp(318),rect.centerX()-pos[0]-dp(159))));
   formats.setY(rect.centerY()-pos[1]-dp(24));formats.setVisibility(View.VISIBLE);
  }else formats.setVisibility(View.GONE);
 }
 ImageView gallery;
 int galleryGeneration;
 boolean locked(){return a.getSystemService(KeyguardManager.class).isKeyguardLocked();}
 void setupGallery(){
  gallery=new ImageView(a);
  gallery.setContentDescription(Ui.GALLERY.get());
  gallery.setScaleType(ImageView.ScaleType.CENTER_CROP);
  gallery.setBackground(bg(0x00000000,24));
  gallery.setClipToOutline(true);
  gallery.setVisibility(View.INVISIBLE);
  gallery.setSoundEffectsEnabled(false);
  gallery.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
   if(!active&&!locked()&&closePanel())loadGallery(true);
  }});
  layer.addView(gallery,dp(48),dp(48));
 }
 static void refreshGallery(){
  final Interval c=current;
  if(c!=null)c.h.post(new Runnable(){public void run(){
   if(current==c&&!c.locked())c.loadGallery(false);
  }});
 }
 void loadGallery(final boolean open){
  final int generation=++galleryGeneration;
  Raw.io.post(new Runnable(){public void run(){
   if(current!=Interval.this)return;
   android.content.ContentResolver cr=a.getContentResolver();
   android.net.Uri collection=android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
   android.net.Uri uri=null;
   android.graphics.Bitmap bitmap=null;
   try{
    android.database.Cursor cursor=cr.query(collection,new String[]{"_id"},
      "relative_path LIKE ? AND is_pending=0 AND is_trashed=0",new String[]{ROOT+"%"},"_id DESC");
    if(cursor!=null)try{
     if(cursor.moveToFirst())uri=android.content.ContentUris.withAppendedId(collection,cursor.getLong(0));
    }finally{cursor.close();}
    if(!open&&uri!=null)bitmap=cr.loadThumbnail(uri,new android.util.Size(180,180),null);
   }catch(Exception ex){android.util.Log.w("IntervalRaw","Gallery lookup",ex);}
   final android.net.Uri photo=uri;
   final android.graphics.Bitmap thumb=bitmap;
   h.post(new Runnable(){public void run(){
    if(current!=Interval.this||generation!=galleryGeneration||locked())return;
    if(!open){
     gallery.setImageBitmap(thumb);
     android.util.Log.i("IntervalRaw","gallery thumbnail="+(thumb!=null));return;
    }
    if(!active)openGallery(photo);
   }});
  }});
 }
 void openGallery(android.net.Uri uri){
  android.content.Intent view=new android.content.Intent(android.content.Intent.ACTION_VIEW);
  if(uri==null)view.setType("image/*");
  else view.setDataAndType(uri,"image/*").addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
  try{
   view.setPackage("com.sec.android.gallery3d");
   if(view.resolveActivity(a.getPackageManager())==null)view.setPackage(null);
   a.startActivity(view);
  }catch(RuntimeException ex){
   android.util.Log.w("IntervalRaw","Open gallery",ex);
   Toast.makeText(a,Ui.GALLERY_ERROR.get(),Toast.LENGTH_SHORT).show();
  }
 }
 boolean inLab(){
  Object p=presenter==null?null:presenter.get();
  if(p==null)return false;
  try{int mode=(Integer)p.getClass().getMethod("intervalLab").invoke(p);return mode==0||mode==1;}
  catch(Exception e){return false;}
 }
 void place(){
  // Let Samsung control quick view and camera switching in each mode.
  android.graphics.Rect z=bounds(0x7f0a063b),menu=bounds(0x7f0a0441),b=bounds(0x7f0a0103);
  int w=layer.getWidth(),h=layer.getHeight(),r=dp(24);
  android.graphics.Rect q=bounds(0x7f0a045d);
  if(q!=null){
   gallery.setX(q.centerX()-dp(24));gallery.setY(q.centerY()-dp(24));
   gallery.setVisibility(View.VISIBLE);
  }else gallery.setVisibility(View.INVISIBLE);
  boolean land=w>h;
  int rot=a.getDisplay().getRotation();
  boolean labs=inLab();placeFormats(labs);
  if(labs&&panel.isShown())closePanel();
  // The front camera has no zoom strip. Anchor to the adjacent menu instead.
  if(!labs&&z==null&&menu!=null&&b!=null&&Raw.lens!=null&&Raw.lens.front){
   int x=land?menu.centerX():menu.centerX()-dp(60);
   int y=land?menu.centerY()+(menu.centerY()<h/2?dp(60):-dp(60)):menu.centerY();
   timer.setX(Math.max(0,Math.min(w-2*r,x-r)));
   timer.setY(Math.max(0,Math.min(h-2*r,y-r)));timer.setVisibility(View.VISIBLE);
  }else if(!labs&&z!=null&&menu!=null){
   int x=land?z.centerX():(z.right+menu.left)/2;
   int y=!land?z.centerY():menu.centerY()<z.centerY()?(menu.bottom+z.top)/2:(z.bottom+menu.top)/2;
   timer.setX(Math.max(0,Math.min(w-2*r,x-r)));
   timer.setY(Math.max(0,Math.min(h-2*r,y-r)));timer.setVisibility(View.VISIBLE);
  }else timer.setVisibility(View.INVISIBLE);
  if(!labs&&b!=null){
   release.setX(b.centerX()-dp(39));release.setY(b.centerY()-dp(39));release.setVisibility(View.VISIBLE);
  }else release.setVisibility(View.INVISIBLE);
  if(panel.getVisibility()==0){
   int width=Math.min(dp(370),w-dp(20));
   if(panel.getLayoutParams().width!=width){ViewGroup.LayoutParams lp=panel.getLayoutParams();lp.width=width;panel.setLayoutParams(lp);}
   int left=(w-width)/2;
   if(land)left=rot==1?w*2/5-width/2:w*3/5-width/2;
   panel.setX(Math.max(dp(8),Math.min(w-width-dp(8),left)));
   panel.setY(land?(h-panel.getHeight())/2:Math.max(dp(20),timer.getY()-panel.getHeight()-dp(63)));
  }
  status.setY(land?dp(16):Math.max(dp(44),h*.2f));
 }
 android.graphics.Rect bounds(int id){
  View v=a.findViewById(id);
  if(v==null||!v.isShown()||v.getWidth()==0)return null;
  android.graphics.Rect rect=new android.graphics.Rect();
  if(!v.getGlobalVisibleRect(rect))return null;
  int[] pos=new int[2];layer.getLocationInWindow(pos);rect.offset(-pos[0],-pos[1]);return rect;
 }
 boolean enabled,night;
 int target,period,originalUi;
 long began,next;
 String phase="",details="";
 TextView shade;
 LinearLayout panel,fields;
 EditText shots,delay;
 Switch toggle;
 android.content.SharedPreferences prefs;
 void quiet(View v){
  v.setSoundEffectsEnabled(false);
  if(v instanceof ViewGroup){
   ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)quiet(g.getChildAt(i));
  }
 }
 static final String LOSSLESS_KEY="lossless", VIGNETTE_KEY="raw_vignette", DISTORTION_KEY="raw_distortion";
 public static String rawKey(int index){
  return index==0?LOSSLESS_KEY:index==1?VIGNETTE_KEY:DISTORTION_KEY;
 }
 public static String rawTitle(int index){
  return (index==0?Ui.LOSSLESS:index==1?Ui.VIGNETTE:Ui.DISTORTION).get();
 }
 public static boolean rawEnabled(android.content.Context context,String key){
  return context.getSharedPreferences("interval_ui",0).getBoolean(key,true);
 }
 public static void setRawEnabled(android.content.Context context,String key,boolean on){
  context.getSharedPreferences("interval_ui",0).edit().putBoolean(key,on).apply();
 }
 void panelUI(){
  panel=new LinearLayout(a);panel.setOrientation(1);panel.setBackground(bg(0xf91d1d20,20));
  panel.setPadding(dp(16),dp(4),dp(16),dp(12));
  toggle=new Switch(new ContextThemeWrapper(a,android.R.style.Theme_Material));
  toggle.setText(Ui.TITLE.get());toggle.setTextColor(white);toggle.setTextSize(17);toggle.setChecked(enabled);
  android.content.res.ColorStateList colors=new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{yellow,0xffbbbbbb});
  toggle.setThumbTintList(colors);toggle.setTrackTintList(colors.withAlpha(115));
  panel.addView(toggle,-1,dp(46));
  fields=new LinearLayout(a);panel.addView(fields,-1,dp(48));
  shots=number(Ui.SHOTS.get(),total,Ui.UNIT.get());delay=number(Ui.DELAY.get(),seconds,Ui.SEC.get());
  fields.setVisibility(enabled?0:8);
  toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){public void onCheckedChanged(CompoundButton v,boolean on){
   enabled=on;timer.invalidate();fields.setVisibility(on?0:8);prefs.edit().putBoolean("enabled",on).apply();
   release.setContentDescription(on?Ui.START.get():Ui.SINGLE.get());
   if(!on){status.setVisibility(View.GONE);hideKeys();}
  }});
  FrameLayout.LayoutParams box=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
  box.setMargins(dp(10),0,dp(10),dp(20));layer.addView(panel,box);
  panel.setVisibility(8);panel.setClickable(true);
  shade=text("",19,0xffaa3027);shade.setBackgroundColor(0xff000000);shade.setLineSpacing(dp(9),1);shade.setVisibility(8);
  shade.setOnClickListener(new View.OnClickListener(){public void onClick(View v){wake();}});
  layer.addView(shade,-1,-1);
  quiet(layer);
 }
 EditText number(String name,int value,String unit){
  LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(9),0,dp(9),0);
  row.setBackground(bg(card,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
  if(fields.getChildCount()>0)lp.leftMargin=dp(10);fields.addView(row,lp);
  row.addView(text(name,14,white));
  final EditText e=new EditText(a);e.setInputType(2);e.setTextSize(18);e.setTextColor(yellow);e.setText(""+value);e.setPadding(0,0,dp(4),0);
  e.setBackground(null);e.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);e.setSelectAllOnFocus(true);e.setSingleLine();
  e.setContentDescription(name+(name.equals(Ui.SHOTS.get())?Ui.COUNT_HINT.get():Ui.TIME_HINT.get()));
  e.setImeOptions(6);e.setOnEditorActionListener(new TextView.OnEditorActionListener(){public boolean onEditorAction(TextView t,int action,KeyEvent k){return closePanel();}});
  row.addView(e,new LinearLayout.LayoutParams(0,-1,1));row.addView(text(unit,14,white));
  row.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
   e.requestFocus();e.selectAll();((android.view.inputmethod.InputMethodManager)a.getSystemService("input_method")).showSoftInput(e,1);
  }});
  return e;
 }
 void hideKeys(){
  ((android.view.inputmethod.InputMethodManager)a.getSystemService("input_method")).hideSoftInputFromWindow(layer.getWindowToken(),0);
  shots.clearFocus();delay.clearFocus();
 }
 int value(EditText e,int max){
  try{int val=Integer.parseInt(e.getText().toString());if(val>=0&&val<=max)return val;}catch(Exception ignore){}
  e.requestFocus();e.setError(max==99999?Ui.COUNT_ERROR.get():Ui.TIME_ERROR.get());return -1;
 }
 boolean closePanel(){
  if(panel.getVisibility()!=0)return true;
  if(enabled){
   int n=value(shots,99999);if(n<0)return false;
   int s=value(delay,3600);if(s<0)return false;
   total=n;seconds=s;prefs.edit().putInt("count",n).putInt("sec",s).apply();
  }
  hideKeys();panel.setVisibility(8);return true;
 }
 public void onClick(View v){
  if(active){stop(Ui.STOPPED.get());return;}
  if(v==status){status.setVisibility(8);return;}
  if(panel.getVisibility()==0){closePanel();return;}
  shots.setText(""+total);delay.setText(""+seconds);panel.setVisibility(0);
 }
 void dispose(){if(layer.getParent() instanceof ViewGroup)((ViewGroup)layer.getParent()).removeView(layer);}
 static final String ROOT="DCIM/Interval/";
 String destination=ROOT;
 void begin(){
  if(!closePanel())return;
  destination=ROOT;
  if(enabled){
   String date=new java.text.SimpleDateFormat("yyyyMMdd_HHmmss_SSS",java.util.Locale.US).format(new java.util.Date());
   destination=ROOT+date+"_"+java.util.UUID.randomUUID().toString().substring(0,6)+"/";
  }
  android.util.Log.i("IntervalRaw","destination="+destination);
  session++;writing=0;draining=false;saveFailed=false;
  target=enabled?total:1;period=enabled?seconds:0;
  guard.setVisibility(0);active=true;count=errors=0;next=0;details="";began=SystemClock.elapsedRealtime();
  Window w=a.getWindow();WindowManager.LayoutParams p=w.getAttributes();
  brightness=p.screenBrightness;keep=(p.flags&128)!=0;w.addFlags(128);
  show(Ui.READY.get());h.postDelayed(this,200);if(enabled)h.postDelayed(tick,250);
  if(enabled)h.postDelayed(sleep,10000);
 }
 void light(float level){
  Window w=a.getWindow();WindowManager.LayoutParams p=w.getAttributes();p.screenBrightness=level;w.setAttributes(p);
 }
 final Runnable sleep=new Runnable(){public void run(){
  if(!active||!enabled)return;
  night=true;originalUi=layer.getSystemUiVisibility();layer.setSystemUiVisibility(5894);
  shade.setVisibility(0);light(0.03f);render();
 }};
 void wake(){
  if(night){night=false;shade.setVisibility(8);layer.setSystemUiVisibility(originalUi);light(brightness);}
  h.removeCallbacks(sleep);if(active&&enabled)h.postDelayed(sleep,10000);
 }
 final Runnable tick=new Runnable(){public void run(){if(active){render();h.postDelayed(this,250);}}};
 String clock(long secs){return String.format(java.util.Locale.US,"%02d:%02d:%02d",secs/3600,secs/60%60,secs%60);}
 void render(){
  if(!enabled)return;
  long elapsed=(SystemClock.elapsedRealtime()-began)/1000;
  long left=Math.max(0,next-SystemClock.uptimeMillis()+999)/1000;
  String state=left>0?Ui.COUNTDOWN.format(phase,left):phase;
  String progress=count+" / "+(target==0?"∞":""+target);
  int remaining=Math.max(0,target-count);
  String rest=target==0?Ui.UNLIMITED.get():remaining==1?Ui.ONE.get():Ui.REMAIN.format(remaining);
  String info=progress+"   ·   "+rest;
  String time=Ui.ELAPSED.get()+"  "+clock(elapsed);
  status.setText(info+"\n"+time+"\n"+state+(details.length()==0?"":"    "+details));
  if(night){
   shade.setText(info+"\n"+time+"\n"+state+"\n"+details);
   int offset=dp((int)((elapsed/60)%5-2)*9);shade.setPadding(0,Math.max(0,offset),0,Math.max(0,-offset));
  }
 }
 void show(String msg){
  phase=msg;timer.invalidate();timer.setContentDescription(active?Ui.STOP.get():Ui.TITLE.get());
  release.setContentDescription(active?Ui.STOP.get():enabled?Ui.START.get():Ui.SINGLE.get());
  if(!enabled){
   status.setVisibility(View.GONE);
   if(msg.equals(Ui.FAILED.get())||msg.equals(Ui.TIMEOUT.get()))
    Toast.makeText(a,msg,Toast.LENGTH_SHORT).show();
   return;
  }
  render();status.setVisibility(0);
  if(!active)h.postDelayed(new Runnable(){public void run(){if(!active)status.setVisibility(8);}},4500);
 }
 Raw.Burst burst;
 int session,writing;
 boolean draining,saveFailed;
 // Only the main thread changes counters. "count" means published, never queued.
 void queued(){
  h.removeCallbacks(this);busy=false;writing++;
  if(draining||writing>=2||(target>0&&count+writing>=target)){
   show(Ui.SAVING.get());return;
  }
  scheduleNext();
 }
 void scheduleNext(){
  // queued() is already on the main thread. Avoid another UI cycle at zero delay.
  if(period==0){run();return;}
  long delay=period*1000L;next=SystemClock.uptimeMillis()+delay;
  show(Ui.NEXT.get());h.postDelayed(this,delay);
 }
 void stored(boolean ok){
  writing--;
  if(ok){count++;if(!busy)errors=0;}
  else{saveFailed=true;draining=true;}
  if(draining){
   if(!busy&&writing==0)stop(saveFailed?Ui.FAILED.get():Ui.STOPPED.get());
   return;
  }
  if(target>0&&count==target){stop(Ui.DONE.get());return;}
  if(!busy&&writing==1&&(target==0||count+writing<target)&&!h.hasCallbacks(this))scheduleNext();
  else render();
 }
 void stop(String msg){
  if(active&&current==this&&enabled&&
     (writing>0||(busy&&exposed&&msg.equals(Ui.STOPPED.get())))){
   draining=true;
   if(msg.equals(Ui.TIMEOUT.get())||msg.equals(Ui.FAILED.get())){
    saveFailed=true;Raw.cancel(this);id++;busy=false;
   }
   if(!busy)h.removeCallbacks(this);
   next=0;show(Ui.SAVING.get());return;
  }
  if(active&&current==this&&enabled)refreshGallery();
  burst=null;Raw.cancel(this);h.removeCallbacksAndMessages(null);id++;busy=false;
  if(!active)return;
  guard.setVisibility(8);active=false;next=0;wake();if(!keep)a.getWindow().clearFlags(128);show(msg);
 }
 public void run(){
  if(!active||current!=this)return;
  if(busy){stop(Ui.TIMEOUT.get());return;}
  if(draining)return;
  id++;busy=true;exposed=raw=false;start=SystemClock.uptimeMillis();next=0;if(enabled&&period==0&&writing>0)phase=Ui.EXPOSING.get();else show(Ui.EXPOSING.get());
  try{
   Object p=presenter==null?null:presenter.get();
   long ns=p==null?0:((Long)p.getClass().getMethod("intervalTime").invoke(p)).longValue();
   Raw.shoot(this,ns);
   h.postDelayed(this,90000);
  }catch(Exception e){android.util.Log.e("IntervalRaw","capture",e);receive(4);}
 }
 public static void started(){}
 public static void complete(){}
 public static void saved(boolean ok){}
 public static void fail(){}
 void receive(int type){
  h.removeCallbacks(this);
  if(type==4){burst=null;
   if(draining){busy=false;saveFailed=true;stop(Ui.FAILED.get());return;}
   busy=false;if(++errors>3){stop(Ui.FAILED.get());return;}
   next=SystemClock.uptimeMillis()+3000L*errors;show(Ui.RETRY.get()+errors);h.postDelayed(this,3000L*errors);return;
  }
  if(type==2)exposed=true;if(type==3)raw=true;
  if(!exposed||!raw){
   if(enabled&&period==0)phase=Ui.SAVING.get();else show(exposed?Ui.SAVING.get():Ui.EXPOSING.get());
   h.postDelayed(this,exposed?180000L:1800000L);return;
  }
  count++;errors=0;busy=false;
  if(count==target){stop(Ui.DONE.get());return;}
  long wait=period*1000L;next=SystemClock.uptimeMillis()+wait;
  show(Ui.NEXT.get());h.postDelayed(this,wait);
 }
}

enum Ui {
 GALLERY("開啟相簿","打开相册","Open gallery"),
 GALLERY_ERROR("無法開啟相簿","无法打开相册","Could not open gallery"),
 VIGNETTE("RAW 暗角校正","RAW 暗角校正","RAW vignette correction"),
 DISTORTION("RAW 畸變校正","RAW 畸变校正","RAW distortion correction"),
 LOSSLESS("RAW 無損壓縮","RAW 无损压缩","Lossless RAW compression"),
 TITLE("間隔拍攝","间隔拍摄","Interval shooting"),
 SINGLE("拍攝一張照片","拍摄一张照片","Take a photo"),
 START("開始間隔拍攝","开始间隔拍摄","Start interval shooting"),
 STOP("停止拍攝","停止拍摄","Stop shooting"),
 STOPPED("已停止","已停止","Stopped"),
 LOCK("拍攝中，請先停止再切換鏡頭","拍摄中，请先停止再切换镜头","Stop shooting before switching lenses"),
 SHOTS("張數","张数","Shots"),
 DELAY("間隔","间隔","Interval"),
 UNIT("張","张",""),
 SEC("秒","秒","s"),
 COUNT_HINT("，0 代表無限","，0 代表无限",", 0 for unlimited"),
 TIME_HINT("，0 到 3600 秒","，0 到 3600 秒",", 0 to 3600 seconds"),
 COUNT_ERROR("0～99999，0 代表無限","0～99999，0 代表无限","Enter 0–99999. Use 0 for unlimited."),
 TIME_ERROR("0～3600 秒","0～3600 秒","Enter 0–3600 seconds."),
 READY("準備拍攝","准备拍摄","Preparing"),
 TIMEOUT("事件逾時，請查 RAW","事件超时，请检查 RAW","Timed out. Check RAW files."),
 EXPOSING("曝光中","曝光中","Exposing"),
 FAILED("拍攝失敗","拍摄失败","Capture failed"),
 RETRY("重試 ","重试 ","Retry "),
 SAVING("儲存照片","正在保存","Saving"),
 DONE("完成","完成","Completed"),
 NEXT("下一張","下一张","Next shot"),
 SAVED("已儲存 ","已保存 ","Saved "),
 SAVE_ERROR("儲存失敗 ","保存失败 ","Could not save "),
 ELAPSED("已經過","已用时","Elapsed"),
 REMAIN("剩餘 %d 張","剩余 %d 张","%d shots left"),
 ONE("剩餘 1 張","剩余 1 张","1 shot left"),
 UNLIMITED("無限","无限","Unlimited"),
 COUNTDOWN("%s %d 秒","%s %d 秒","%s in %ds");
 private final String[] words;
 private static volatile int index=2;
 Ui(String traditional,String simplified,String english){words=new String[]{traditional,simplified,english};}
 String get(){return words[index];}
 String format(Object... args){return String.format(java.util.Locale.US,get(),args);}
 static void select(Activity a){
  LocaleManager manager=a.getSystemService(LocaleManager.class);
  LocaleList locales=manager.getApplicationLocales();
  if(locales.isEmpty())locales=manager.getSystemLocales();
  java.util.Locale locale=locales.isEmpty()?java.util.Locale.ENGLISH:locales.get(0);
  String script=locale.getScript(),region=locale.getCountry();
  boolean traditional="Hant".equals(script)||(script.isEmpty()&&
    ("TW".equals(region)||"HK".equals(region)||"MO".equals(region)));
  index="zh".equals(locale.getLanguage())?(traditional?0:1):2;
  android.util.Log.i("IntervalRaw","UI "+locale.toLanguageTag()+" -> "+TITLE.get());
 }
}
