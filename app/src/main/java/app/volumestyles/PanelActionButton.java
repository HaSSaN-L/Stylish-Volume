package app.volumestyles;
import android.content.Context;
import android.graphics.*;
import android.view.*;
/** Consistent icon actions with full-size touch targets. */
final class PanelActionButton extends View {
 static final int SOUND=0,VIBRATE=1,SILENT=2,EXPAND=3,COLLAPSE=4;
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Path path=new Path();
 private final Typeface font=Typeface.create("sans-serif",Typeface.NORMAL);
 private int icon;private boolean selected;private final String label;
 PanelActionButton(Context c,int icon,String label,Runnable action){
  super(c);this.icon=icon;this.label=label;setClickable(true);setFocusable(true);setContentDescription(label);
  setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(Ui.track(c)),Ui.shape(c,0x00000000,24),Ui.shape(c,Color.WHITE,24)));
  setOnClickListener(v->{Haptics.tap(c);action.run();});
 }
 void icon(int value,String description){if(icon!=value){icon=value;invalidate();}setContentDescription(description);}
 void selected(boolean value){if(selected!=value){selected=value;invalidate();}setSelected(value);}
 @Override public void setPressed(boolean value){super.setPressed(value);if(Motion.enabled(getContext()))animate().scaleX(value?.94f:1).scaleY(value?.94f:1).setDuration(90).start();}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float d=getResources().getDisplayMetrics().density;
  float cx=getWidth()/2f,cy=label.isEmpty()?getHeight()/2f:Ui.dp(getContext(),23);
  paint.setStyle(Paint.Style.FILL);paint.setColor(selected?Ui.accent(getContext()):Ui.track(getContext()));
  paint.setAlpha(selected?255:125);c.drawCircle(cx,cy,19*d,paint);paint.setAlpha(255);
  paint.setColor(selected?Ui.onAccent(getContext()):Ui.text(getContext()));paint.setStrokeWidth(1.8f*d);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
  c.save();c.translate(cx,cy);c.scale(d,d);paint.setStyle(Paint.Style.STROKE);
  path.reset();
  if(icon==EXPAND||icon==COLLAPSE){float sign=icon==EXPAND?1:-1;path.moveTo(-5,-2*sign);path.lineTo(0,3*sign);path.lineTo(5,-2*sign);c.drawPath(path,paint);}
  else if(icon==VIBRATE){
   c.drawRoundRect(-4,-8,4,8,1.5f,1.5f,paint);
   c.drawLine(-8,-5,-10,-2,paint);c.drawLine(-10,-2,-8,1,paint);c.drawLine(-8,1,-10,4,paint);
   c.drawLine(8,-5,10,-2,paint);c.drawLine(10,-2,8,1,paint);c.drawLine(8,1,10,4,paint);
  }else{
   path.moveTo(-9,-3);path.lineTo(-5,-3);path.lineTo(0,-7);path.lineTo(0,7);path.lineTo(-5,3);path.lineTo(-9,3);path.close();c.drawPath(path,paint);
   if(icon==SILENT){c.drawLine(4,-3,10,3,paint);c.drawLine(4,3,10,-3,paint);}
   else {c.drawArc(0,-5,8,5,-60,120,false,paint);c.drawArc(-1,-9,14,9,-60,120,false,paint);}
  }
  c.restore();
  if(!label.isEmpty()){paint.setStyle(Paint.Style.FILL);paint.setColor(Ui.text(getContext()));paint.setTextSize(11*d);paint.setTypeface(font);paint.setTextAlign(Paint.Align.CENTER);c.drawText(label,cx,getHeight()-7*d,paint);}
 }
}
