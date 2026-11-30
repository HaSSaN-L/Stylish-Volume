package app.volumestyles;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.view.accessibility.*;
import android.widget.SeekBar;
final class StyleSlider extends View {
 interface Listener{void changed(int value,boolean user);void tracking(boolean active);}
 private final Paint p=new Paint(3);
 private final RectF rect=new RectF();
 private final RectF filled=new RectF();
 private final boolean vertical;
 private int previewStyle=-1;
 private int progress,max=100;
 private Listener listener;
 StyleSlider(Context c,boolean v){super(c);vertical=v;setFocusable(true);setClickable(true);}
 StyleSlider(Context c,boolean v,int style){this(Ui.panel(c),v);previewStyle=style;setFocusable(false);setClickable(false);}
 void listener(Listener l){listener=l;} void max(int n){max=Math.max(1,n);} int max(){return max;} void progress(int n){set(n,false);}
 private void set(int n,boolean user){n=Math.max(0,Math.min(max,n));boolean changed=n!=progress;if(!changed)return;if(changed&&user)Haptics.tick(getContext(),n==0||n==max);progress=n;invalidate();if(listener!=null)listener.changed(n,user);if(user)sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);}
 private float d(float n){return Ui.dp(getContext(),n);}
 @Override protected void onMeasure(int w,int h){setMeasuredDimension(resolveSize((int)d(vertical?64:220),w),resolveSize((int)d(vertical?190:60),h));}
 private void color(int c){p.setColor(c);p.setAlpha(isEnabled()?255:95);}
 // Visual geometry follows Volume++ Android 11/12/15 render modes.
 @Override protected void onDraw(Canvas canvas){
  super.onDraw(canvas);
  int style=previewStyle>=0?previewStyle:Ui.style(getContext());
  int accent=Ui.accentFor(getContext(),style),track=Ui.track(getContext());
  if(style==9){accent=0xEAF8FCFF;track=0x66425060;}
  float f=progress/(float)max;
  boolean line=style<=2||style==5;
  float length=vertical?getHeight()-d(20):getWidth()-d(20);
  float center=vertical?getWidth()/2f:getHeight()/2f;
  if(style==8){
   int count=16,filled=Math.round(f*count);
   float gap=length/(count-1),radius=Math.min(d(3.8f),gap*.38f);
   for(int i=0;i<count;i++){
    color(i<filled?accent:Color.rgb(76,76,76));
    float point=vertical?d(10)+length-gap*i:d(10)+gap*i;
    canvas.drawCircle(vertical?center:point,vertical?point:center,radius,p);
   }
   return;
  }
  if(line){
   float end=d(10)+length,value=vertical?end-f*length:d(10)+f*length;
   color(track);p.setStrokeWidth(d(3));p.setStrokeCap(Paint.Cap.ROUND);
   if(vertical)canvas.drawLine(center,d(10),center,end,p);else canvas.drawLine(d(10),center,end,center,p);
   color(accent);
   if(vertical)canvas.drawLine(center,value,center,end,p);else canvas.drawLine(d(10),center,value,center,p);
   canvas.drawCircle(vertical?center:value,vertical?value:center,d(style==5?7:9),p);return;
  }
  float thickness=d(style==7?(isPressed()?20:32):style==3?44:40),radius=thickness/2;
  if(!vertical)thickness=Math.min(thickness,getHeight()-d(14));
  float start=d(10),end=start+length;
  if(vertical)rect.set(center-thickness/2,start,center+thickness/2,end);
  else rect.set(start,center-thickness/2,end,center+thickness/2);
  if(style==6){
   // Android 12: a thin stick behind a capsule whose minimum length is its diameter.
   color(Ui.muted(getContext()));
   if(vertical)canvas.drawRoundRect(center-d(2),start,center+d(2),end,d(2),d(2),p);
   else canvas.drawRoundRect(start,center-d(2),end,center+d(2),d(2),d(2),p);
  }else{color(track);canvas.drawRoundRect(rect,radius,radius,p);}
  float fill=Math.min(length,thickness+(length-thickness)*f);
  filled.set(rect);
  if(vertical)filled.top=end-fill;else filled.right=start+fill;
  color(accent);canvas.drawRoundRect(filled,radius,radius,p);
  int content=Color.luminance(accent)>.35?Color.rgb(20,28,36):Color.WHITE;
  float x=vertical?center:start+thickness/2,y=vertical?end-thickness/2:center;
  speaker(canvas,x,y,content,progress==0);
  if(style==9){color(0x77FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(1));canvas.drawRoundRect(rect,radius,radius,p);p.setStyle(Paint.Style.FILL);}
 }
 private void speaker(Canvas c,float x,float y,int tint,boolean mute){
  color(tint);p.setStyle(Paint.Style.FILL);
  Path path=new Path();path.moveTo(x-d(8),y-d(3));path.lineTo(x-d(4),y-d(3));path.lineTo(x+d(1),y-d(7));path.lineTo(x+d(1),y+d(7));path.lineTo(x-d(4),y+d(3));path.lineTo(x-d(8),y+d(3));path.close();c.drawPath(path,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(1.7f));p.setStrokeCap(Paint.Cap.ROUND);
  if(mute){c.drawLine(x+d(4),y-d(3),x+d(9),y+d(3),p);c.drawLine(x+d(4),y+d(3),x+d(9),y-d(3),p);}
  else{c.drawArc(x-d(1),y-d(6),x+d(9),y+d(6),-55,110,false,p);}
  p.setStyle(Paint.Style.FILL);
 }
 private void touch(MotionEvent e){float f=vertical?(getHeight()-d(12)-e.getY())/(getHeight()-d(24)):(e.getX()-d(12))/(getWidth()-d(24));set(Math.round(Math.max(0,Math.min(1,f))*max),true);}
 @Override public boolean onTouchEvent(MotionEvent e){
  if(previewStyle>=0||!isEnabled())return false;
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:setPressed(true);invalidate();getParent().requestDisallowInterceptTouchEvent(true);if(listener!=null)listener.tracking(true);touch(e);return true;
   case MotionEvent.ACTION_MOVE:touch(e);return true;
   case MotionEvent.ACTION_UP:touch(e);performClick();
   case MotionEvent.ACTION_CANCEL:setPressed(false);invalidate();getParent().requestDisallowInterceptTouchEvent(false);if(listener!=null)listener.tracking(false);return true;
   default:return false;
  }
 }
 @Override public boolean performClick(){super.performClick();return true;}
 @Override public boolean onKeyDown(int key,KeyEvent e){
  if(previewStyle>=0||!isEnabled())return false;int step=Math.max(1,max/20);
  if(key==KeyEvent.KEYCODE_DPAD_UP||key==KeyEvent.KEYCODE_DPAD_RIGHT){set(progress+step,true);return true;}
  if(key==KeyEvent.KEYCODE_DPAD_DOWN||key==KeyEvent.KEYCODE_DPAD_LEFT){set(progress-step,true);return true;}
  return super.onKeyDown(key,e);
 }
 @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
  super.onInitializeAccessibilityNodeInfo(info);info.setClassName(SeekBar.class.getName());info.setScrollable(isEnabled());
  info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(0,0,max,progress));
  if(isEnabled()){info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);info.addAction(4096);info.addAction(8192);}
 }
 @Override public boolean performAccessibilityAction(int action,Bundle args){
  if(isEnabled()){
   if(action==4096){set(progress+Math.max(1,max/20),true);return true;}
   if(action==8192){set(progress-Math.max(1,max/20),true);return true;}
   if(action==AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId()&&args!=null){float v=args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE);if(!Float.isNaN(v)&&!Float.isInfinite(v)){set(Math.round(v),true);return true;}}
  }return super.performAccessibilityAction(action,args);
 }
}
