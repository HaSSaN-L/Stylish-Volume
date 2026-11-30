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
 private final Path clip=new Path();
 private final SoundGlyph glyph=new SoundGlyph();
 private int stream=3;
 private boolean zeroMutes=true;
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
 void stream(int value){stream=value;}
 int blurInset(){SliderGeometry g=SliderGeometry.of(Ui.style(getContext()));return vertical?BlurWidthGeometry.faceInset(getWidth(),Ui.dp(getContext(),g.line?14:g.thickness)):Ui.dp(getContext(),g.line?2:g.dots?6:Ui.style(getContext())==9?9:10);}
 void zeroMutes(boolean value){zeroMutes=value;}
 void listener(Listener l){listener=l;} void max(int n){max=Math.max(1,n);} int max(){return max;} void progress(int n){set(n,false);}
 private void set(int n,boolean user){n=Math.max(0,Math.min(max,n));boolean changed=n!=progress;if(!changed)return;if(changed&&user)Haptics.tick(getContext(),n==0||n==max);progress=n;invalidate();if(listener!=null)listener.changed(n,user);if(user)sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);}
 private float d(float n){return Ui.dp(getContext(),n);}
 @Override protected void onMeasure(int w,int h){setMeasuredDimension(resolveSize((int)d(vertical?64:220),w),resolveSize((int)d(vertical?190:60),h));}
 private void color(int c){p.setShader(null);p.setColor(c);p.setAlpha(Math.round(Color.alpha(c)*(isEnabled()?1f:.37f)));}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);colors=null;}
 // Visual geometry follows Volume++ Android 11/12/15 render modes.
 @Override protected void onDraw(Canvas canvas){
  super.onDraw(canvas);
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
   return;
  }
  if(geometry.line){
   float end=d(10)+length,value=vertical?end-f*length:d(10)+f*length;
   color(track);p.setStrokeWidth(d(3));p.setStrokeCap(Paint.Cap.ROUND);
   if(vertical)canvas.drawLine(center,d(10),center,end,p);else canvas.drawLine(d(10),center,end,center,p);
   color(accent);
   if(vertical)canvas.drawLine(center,value,center,end,p);else canvas.drawLine(d(10),center,value,center,p);
   canvas.drawCircle(vertical?center:value,vertical?value:center,d(style==5?7:9),p);return;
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
  int content=colors.icon;
  float x=vertical?center:(geometry.leadingIcon?filled.right-thickness/2:start+thickness/2),y=vertical?(geometry.leadingIcon?filled.top+thickness/2:end-thickness/2):center;
  if(style!=3)glyph.draw(canvas,p,x,y,d(1),!geometry.capsule&&f<.18f?Ui.text(getContext()):content,stream,progress==0&&zeroMutes,getContext());
  if(style==9){color(0x77FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(1));canvas.drawRoundRect(rect,radius,radius,p);p.setStyle(Paint.Style.FILL);}
 }
 private boolean hit(float x,float y){SliderGeometry g=SliderGeometry.of(Ui.style(getContext()));float thickness=g.line?14:g.dots?8:g.thickness;if(!vertical)thickness=Math.min(thickness,getHeight()/getResources().getDisplayMetrics().density-14);return PanelInteraction.hit(vertical,getWidth(),getHeight(),x,y,d(thickness),d(10),d(4));}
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
