package app.volumestyles;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.os.Build;
import android.view.*;
import android.view.accessibility.*;
import android.widget.SeekBar;
final class StyleSlider extends View {
 interface Listener{void changed(int value,boolean user);void tracking(boolean active);}
 private final Paint p=new Paint(3);
 private final RectF rect=new RectF();
 private final RectF filled=new RectF();
 private final Path clip=new Path();
 private final Paint valuePaint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF valueBadge=new RectF();
 private String value;
 private LinearGradient glass;
 private int colorKey;private PanelColors colors;
 private SliderGeometry geometry;
 private int geometryStyle=-1;
 private final boolean vertical;
 private int previewStyle=-1;
 private int progress,max=100;
 private Listener listener;
 private int pointer=-1;private float downX,downY;private boolean sliding;
 StyleSlider(Context c,boolean v){super(c);vertical=v;setFocusable(true);setClickable(true);}
 StyleSlider(Context c,boolean v,int style){this(Ui.preview(c,style),v);previewStyle=style;setFocusable(false);setClickable(false);}
 int blurInset(){SliderGeometry g=SliderGeometry.of(Ui.style(getContext()));return vertical?BlurWidthGeometry.faceInset(getWidth(),Ui.dp(getContext(),g.line||g.dots?28:g.thickness)):Ui.dp(getContext(),g.line||g.dots?0:Ui.style(getContext())==9?9:10);}
 void value(String text){if(!java.util.Objects.equals(value,text)){value=text;invalidate();}}
 void listener(Listener l){listener=l;} void max(int n){max=Math.max(1,n);} int max(){return max;} void progress(int n){set(n,false);}
 private void set(int n,boolean user){n=Math.max(0,Math.min(max,n));boolean changed=n!=progress;if(!changed)return;if(changed&&user)Haptics.tick(getContext(),n==0||n==max);progress=n;invalidate();if(listener!=null)listener.changed(n,user);if(user)sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);}
 private float d(float n){return Ui.dp(getContext(),n);}
 @Override protected void onMeasure(int w,int h){setMeasuredDimension(resolveSize((int)d(vertical?64:220),w),resolveSize((int)d(vertical?190:60),h));}
 private void color(int c){p.setShader(null);p.setColor(c);p.setAlpha(Math.round(Color.alpha(c)*(isEnabled()?1f:.37f)));}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);colors=null;}
 // Visual geometry follows Volume++ Android 11/12/15 render modes.
 @Override protected void onDraw(Canvas canvas){
  super.onDraw(canvas);
  valueBadge.setEmpty();
  int style=previewStyle>=0?previewStyle:Ui.style(getContext());
  int key=Ui.panelPalette(getContext())*31+style;
  if(colors==null||key!=colorKey){colorKey=key;colors=Ui.panelColors(getContext(),style);glass=new LinearGradient(0,0,Math.max(1,getWidth()),Math.max(1,getHeight()),Ui.monet(getContext())?new int[]{colors.glassTop,colors.glassBottom}:new int[]{0xB8B8BCC3,0x887B8089,0xB89DA2AA},null,Shader.TileMode.CLAMP);}
  int accent=colors.fill,track=colors.track;
  float f=progress/(float)max;
  if(geometryStyle!=style){geometryStyle=style;geometry=SliderGeometry.of(style);}
  float length=vertical?getHeight()-d(20):getWidth()-d(20);
  float center=vertical?getWidth()/2f:getHeight()/2f;
  if(geometry.dots){
   int count=16,filled=Math.round(f*count);
   float gap=length/(count-1),radius=Math.min(d(3.8f),gap*.38f);
   for(int i=0;i<count;i++){
    color(i<filled?accent:track);
    float point=vertical?d(10)+length-gap*i:d(10)+gap*i;
    canvas.drawCircle(vertical?center:point,vertical?point:center,radius,p);
   }
   float point=vertical?d(10)+length*(1-f):d(10)+length*f;drawValue(canvas,vertical?center:point,vertical?point:center,d(28),d(22),accent,true);return;
  }
  if(geometry.line){
   float end=d(10)+length,value=vertical?end-f*length:d(10)+f*length;
   color(track);p.setStrokeWidth(d(3));p.setStrokeCap(Paint.Cap.ROUND);
   if(vertical)canvas.drawLine(center,d(10),center,end,p);else canvas.drawLine(d(10),center,end,center,p);
   color(accent);
   if(vertical)canvas.drawLine(center,value,center,end,p);else canvas.drawLine(d(10),center,value,center,p);
   canvas.drawCircle(vertical?center:value,vertical?value:center,d(style==5?7:9),p);drawValue(canvas,vertical?center:value,vertical?value:center,d(28),d(22),accent,true);return;
  }
  float thickness=d(geometry.thickness),radius=d(geometry.radius);
  if(!vertical)thickness=Math.min(thickness,getHeight()-d(14));
  radius=Math.min(radius,thickness/2);
  float start=d(10),end=start+length;
  if(vertical)rect.set(center-thickness/2,start,center+thickness/2,end);
  else rect.set(start,center-thickness/2,end,center+thickness/2);
  if(geometry.stick){
   // Android 12: a thin stick behind a capsule whose minimum length is its diameter.
   color(Ui.muted(getContext()));
   if(vertical)canvas.drawRoundRect(center-d(2),start,center+d(2),end,d(2),d(2),p);
   else canvas.drawRoundRect(start,center-d(2),end,center+d(2),d(2),d(2),p);
  }else{color(track);if(style==9){p.setShader(glass);p.setAlpha(isEnabled()?255:95);}canvas.drawRoundRect(rect,radius,radius,p);p.setShader(null);}
  float fill=geometry.fill(length,f,thickness);
  filled.set(rect);
  if(vertical)filled.top=end-fill;else filled.right=start+fill;
  color(accent);
  if(geometry.capsule)canvas.drawRoundRect(filled,radius,radius,p);
  else {clip.reset();clip.addRoundRect(rect,radius,radius,Path.Direction.CW);canvas.save();canvas.clipPath(clip);canvas.drawRect(filled,p);canvas.restore();}
  boolean insideFill=fill>=d(24);RectF area=insideFill?filled:rect;
  drawValue(canvas,area.centerX(),area.centerY(),area.width(),area.height(),insideFill?accent:track,false);
  if(style==9){color(0x77FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(1));canvas.drawRoundRect(rect,radius,radius,p);p.setStyle(Paint.Style.FILL);}
 }
 private void drawValue(Canvas canvas,float x,float y,float width,float height,int background,boolean badge){
  float w=Math.max(1,Math.min(getWidth(),width)),h=Math.max(1,Math.min(getHeight(),height));x=Math.max(w/2,Math.min(getWidth()-w/2,x));y=Math.max(h/2,Math.min(getHeight()-h/2,y));
  if(badge){valueBadge.set(x-w/2,y-h/2,x+w/2,y+h/2);color(background);p.setStyle(Paint.Style.FILL);canvas.drawRoundRect(valueBadge,d(9),d(9),p);}
  String text=value==null?Integer.toString(progress):value;valuePaint.setShader(null);valuePaint.setTypeface(Ui.style(getContext())==8?Typeface.MONOSPACE:Typeface.DEFAULT_BOLD);valuePaint.setTextSize(d(12));float measured=valuePaint.measureText(text);if(measured>w-d(3))valuePaint.setTextSize(d(12)*Math.max(1,w-d(3))/Math.max(1,measured));valuePaint.setColor(PanelColors.contrast(background));valuePaint.setAlpha(isEnabled()?255:100);valuePaint.setTextAlign(Paint.Align.CENTER);canvas.drawText(text,x,y-(valuePaint.ascent()+valuePaint.descent())/2,valuePaint);
 }
 private boolean hit(float x,float y){SliderGeometry g=SliderGeometry.of(Ui.style(getContext()));float thickness=g.line?14:g.dots?8:g.thickness;if(!vertical)thickness=Math.min(thickness,getHeight()/getResources().getDisplayMetrics().density-14);return valueBadge.contains(x,y)||PanelInteraction.hit(vertical,getWidth(),getHeight(),x,y,d(thickness),d(10),d(4));}
 private void touch(float x,float y){set(Math.round(PanelInteraction.fraction(vertical,getWidth(),getHeight(),x,y,d(10))*max),true);}
 private void finish(){pointer=-1;sliding=false;setPressed(false);invalidate();if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);if(listener!=null)listener.tracking(false);}
 @Override public boolean onTouchEvent(MotionEvent e){
  if(previewStyle>=0||!isEnabled())return false;
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    if(!hit(e.getX(),e.getY()))return false;pointer=e.getPointerId(0);downX=e.getX();downY=e.getY();sliding=false;setPressed(true);invalidate();getParent().requestDisallowInterceptTouchEvent(true);if(listener!=null)listener.tracking(true);return true;
   case MotionEvent.ACTION_MOVE:{
    int i=e.findPointerIndex(pointer);if(i<0)return false;float x=e.getX(i),y=e.getY(i);int slop=ViewConfiguration.get(getContext()).getScaledTouchSlop();
    if(!sliding&&PanelInteraction.crossSwipe(vertical,x-downX,y-downY,slop)){finish();return false;}
    if(Math.abs(vertical?y-downY:x-downX)>slop)sliding=true;if(sliding)touch(x,y);return true;
   }
   case MotionEvent.ACTION_UP:{
    int i=e.findPointerIndex(pointer);if(i<0)return false;float x=e.getX(i),y=e.getY(i);if(sliding||hit(x,y)){touch(x,y);performClick();}finish();return true;
   }
   case MotionEvent.ACTION_POINTER_UP:if(e.getPointerId(e.getActionIndex())==pointer)finish();return true;
   case MotionEvent.ACTION_CANCEL:if(pointer<0)return false;finish();return true;
   default:return pointer>=0;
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
  String current=value==null?Integer.toString(progress):value;if(Build.VERSION.SDK_INT>=30)info.setStateDescription(current);else info.setText(current);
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
