package app.volumestyles;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.animation.ValueAnimator;
/** Consistent icon actions with full-size touch targets. */
final class PanelActionButton extends View {
 static final int SOUND=0,VIBRATE=1,SILENT=2,EXPAND=3,COLLAPSE=4;
 static final int EXPAND_LEFT=5,EXPAND_RIGHT=6,COLLAPSE_LEFT=7,COLLAPSE_RIGHT=8;
 static int arrow(boolean vertical,boolean expanded,boolean leftEdge){if(!vertical)return expanded?COLLAPSE:EXPAND;return expanded?(leftEdge?COLLAPSE_LEFT:COLLAPSE_RIGHT):(leftEdge?EXPAND_RIGHT:EXPAND_LEFT);}
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final ButtonGlyph glyph=new ButtonGlyph();
 private final RectF box=new RectF();
 private final Typeface font=Typeface.create("sans-serif",Typeface.NORMAL);
 private int icon;private boolean selected;private final String label;
 private int previousIcon;private float modeProgress=1;private ValueAnimator modeAnimation;
 int blurInset(){paint.setTextSize(Ui.dp(getContext(),11));paint.setTypeface(font);int face=Math.max(Ui.dp(getContext(),ButtonFrame.of(Ui.style(getContext())).width),Math.round(paint.measureText(label)));return BlurWidthGeometry.faceInset(getWidth(),face);}
 PanelActionButton(Context c,int icon,String label,Runnable action){
  super(c);this.icon=icon;this.label=label;setClickable(true);setFocusable(true);setContentDescription(label);
  setOnClickListener(v->{Haptics.tap(c);action.run();});
 }
 void icon(int value,String description){
  if(icon!=value){previousIcon=icon;icon=value;if(modeAnimation!=null)modeAnimation.cancel();
   if(Motion.enabled(getContext())&&isAttachedToWindow()){modeProgress=0;modeAnimation=ValueAnimator.ofFloat(0,1);modeAnimation.setDuration(140);modeAnimation.addUpdateListener(a->{modeProgress=(Float)a.getAnimatedValue();invalidate();});modeAnimation.start();}else modeProgress=1;invalidate();
  }setContentDescription(description);
 }
 void selected(boolean value){if(selected!=value){selected=value;invalidate();if(value&&Motion.enabled(getContext())&&isAttachedToWindow())animate().scaleX(1.05f).scaleY(1.05f).setDuration(70).withEndAction(()->animate().scaleX(1).scaleY(1).setDuration(80).start()).start();}setSelected(value);}
 @Override protected void onDetachedFromWindow(){if(modeAnimation!=null)modeAnimation.cancel();animate().cancel();super.onDetachedFromWindow();}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
  super.onSizeChanged(w,h,oldw,oldh);Context c=getContext();float d=getResources().getDisplayMetrics().density;ButtonFrame f=ButtonFrame.of(Ui.style(c));
  int left=Math.round((w-f.width*d)/2),top=Math.round(ButtonFrame.centerY(h,!label.isEmpty(),d)-f.height*d/2);
  int right=w-left-Math.round(f.width*d),bottom=h-top-Math.round(f.height*d);
  android.graphics.drawable.Drawable mask=new android.graphics.drawable.InsetDrawable(Ui.shape(c,Color.WHITE,f.radius),left,top,right,bottom);
  android.graphics.drawable.RippleDrawable ripple=new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(Ui.track(c)),null,mask);
  ripple.setHotspotBounds(left,top,w-right,h-bottom);setBackground(ripple);
 }
 @Override public void setPressed(boolean value){super.setPressed(value);if(Motion.enabled(getContext()))animate().scaleX(value?.94f:1).scaleY(value?.94f:1).setDuration(90).start();}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float d=getResources().getDisplayMetrics().density;
  float cx=getWidth()/2f,cy=ButtonFrame.centerY(getHeight(),!label.isEmpty(),d);
  int style=Ui.style(getContext());boolean highlight=selected||label.isEmpty()&&icon<=SILENT&&(style==4||style==6);
  paint.setStyle(Paint.Style.FILL);paint.setColor(highlight?Ui.accent(getContext()):Ui.track(getContext()));
  if(style==8){
   if(selected)c.drawCircle(cx,cy,16*d,paint);paint.setColor(Ui.monet(getContext())?Ui.accent(getContext()):Ui.text(getContext()));
   for(int i=0;i<20;i++){double angle=i*Math.PI/10;c.drawCircle(cx+(float)Math.cos(angle)*19*d,cy+(float)Math.sin(angle)*19*d,1*d,paint);}
  }else if(style==9){
   paint.setColor(Ui.monet(getContext())?(highlight?Ui.accent(getContext()):PanelColors.alpha(Ui.track(getContext()),170)):(highlight?0xDDEEF3FA:0x997C818A));box.set(cx-26*d,cy-17*d,cx+26*d,cy+17*d);c.drawRoundRect(box,14*d,14*d,paint);
   paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(d*.7f);paint.setColor(0x66FFFFFF);c.drawRoundRect(box,14*d,14*d,paint);paint.setStyle(Paint.Style.FILL);
  }else if(style==7){paint.setAlpha(highlight?255:170);box.set(cx-19*d,cy-17*d,cx+19*d,cy+17*d);c.drawRoundRect(box,14*d,14*d,paint);}
  else if(style==5){box.set(cx-19*d,cy-19*d,cx+19*d,cy+19*d);c.drawRoundRect(box,12*d,12*d,paint);}
  else if(style==3){if(selected){box.set(cx-19*d,cy-16*d,cx+19*d,cy+16*d);c.drawRoundRect(box,12*d,12*d,paint);}}
  else c.drawCircle(cx,cy,19*d,paint);
  paint.setAlpha(255);paint.setColor(highlight?Ui.onAccent(getContext()):Ui.text(getContext()));paint.setStrokeWidth((style==3?1.5f:1.8f)*d);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
  if(modeProgress<1){paint.setAlpha(Math.round(255*(1-modeProgress)));glyph.draw(c,paint,previousIcon,style,cx,cy,d,getContext());paint.setAlpha(Math.round(255*modeProgress));glyph.draw(c,paint,icon,style,cx,cy,d*(.92f+.08f*modeProgress),getContext());paint.setAlpha(255);}
  else glyph.draw(c,paint,icon,style,cx,cy,d,getContext());
  if(!label.isEmpty()){paint.setStyle(Paint.Style.FILL);paint.setColor(Ui.text(getContext()));paint.setTextSize(11*d);paint.setTypeface(font);paint.setTextAlign(Paint.Align.CENTER);c.drawText(label,cx,getHeight()-7*d,paint);}
 }
}
