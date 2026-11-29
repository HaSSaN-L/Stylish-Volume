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
 private final boolean vertical;
 private int progress,max=100;
 private Listener listener;
 StyleSlider(Context c,boolean v){super(c);vertical=v;setFocusable(true);setClickable(true);}
 void listener(Listener l){listener=l;} void max(int n){max=Math.max(1,n);} int max(){return max;} void progress(int n){set(n,false);}
 private void set(int n,boolean user){n=Math.max(0,Math.min(max,n));if(n==progress&&!user)return;progress=n;invalidate();if(listener!=null)listener.changed(n,user);if(user)sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);}
 private float d(float n){return Ui.dp(getContext(),n);}
 @Override protected void onMeasure(int w,int h){setMeasuredDimension(resolveSize((int)d(vertical?64:220),w),resolveSize((int)d(vertical?190:60),h));}
 private void color(int c){p.setColor(c);p.setAlpha(isEnabled()?255:95);}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float f=progress/(float)max;int s=Ui.style(getContext());
  if(vertical){
   float x=getWidth()/2f,t=d(12),b=getHeight()-d(12);
   if(s==5){
    rect.set(x-d(4),t,x+d(4),b);color(Ui.track(getContext()));c.drawRoundRect(rect,d(4),d(4),p);
    float y=b-f*(b-t);rect.top=y;color(Ui.accent(getContext()));c.drawRoundRect(rect,d(4),d(4),p);
    color(Ui.text(getContext()));c.drawCircle(x,y,d(12),p);color(Ui.accent(getContext()));c.drawCircle(x,y,d(5),p);
   }else{
    rect.set(x-d(26),t,x+d(26),b);color(Ui.track(getContext()));c.drawRoundRect(rect,d(26),d(26),p);
    Path path=new Path();path.addRoundRect(rect,d(26),d(26),Path.Direction.CW);c.save();c.clipPath(path);
    color(Ui.accent(getContext()));c.drawRect(rect.left,b-f*(b-t),rect.right,b,p);c.restore();
    color(f>.2?Ui.onAccent(getContext()):Ui.muted(getContext()));p.setStrokeWidth(d(3));p.setStrokeCap(Paint.Cap.ROUND);
    float y=b-d(24);c.drawLine(x-d(5),y-d(4),x-d(5),y+d(4),p);c.drawLine(x+d(2),y-d(8),x+d(2),y+d(8),p);
   }
  }else{
   float l=d(12),r=getWidth()-d(12),y=getHeight()/2f,half=d(s==4?20:s==6?22:5),radius=d(s==6?16:24);
   rect.set(l,y-half,r,y+half);color(Ui.track(getContext()));c.drawRoundRect(rect,radius,radius,p);
   float x=l+f*(r-l);
   if(f>0){Path path=new Path();path.addRoundRect(rect,radius,radius,Path.Direction.CW);c.save();c.clipPath(path);color(Ui.accent(getContext()));c.drawRect(l,y-half,x,y+half,p);c.restore();}
   color(Ui.accent(getContext()));
   if(s==6){rect.set(x-d(3),y-d(27),x+d(3),y+d(27));c.drawRoundRect(rect,d(3),d(3),p);}
   else if(s!=4)c.drawCircle(x,y,d(10),p);
   else{color(f>.15?Ui.onAccent(getContext()):Ui.muted(getContext()));p.setTextSize(d(16));p.setTextAlign(Paint.Align.LEFT);c.drawText(progress==0?"Ã—":"â™ª",l+d(14),y+d(6),p);}
  }
 }
 private void touch(MotionEvent e){float f=vertical?(getHeight()-d(12)-e.getY())/(getHeight()-d(24)):(e.getX()-d(12))/(getWidth()-d(24));set(Math.round(Math.max(0,Math.min(1,f))*max),true);}
 @Override public boolean onTouchEvent(MotionEvent e){
  if(!isEnabled())return false;
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:getParent().requestDisallowInterceptTouchEvent(true);if(listener!=null)listener.tracking(true);touch(e);return true;
   case MotionEvent.ACTION_MOVE:touch(e);return true;
   case MotionEvent.ACTION_UP:touch(e);performClick();
   case MotionEvent.ACTION_CANCEL:getParent().requestDisallowInterceptTouchEvent(false);if(listener!=null)listener.tracking(false);return true;
   default:return false;
  }
 }
 @Override public boolean performClick(){super.performClick();return true;}
 @Override public boolean onKeyDown(int key,KeyEvent e){
  if(!isEnabled())return false;int step=Math.max(1,max/20);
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