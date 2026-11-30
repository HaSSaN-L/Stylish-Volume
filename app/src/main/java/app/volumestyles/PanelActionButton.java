package app.volumestyles;
import android.content.Context;
import android.graphics.*;
import android.view.*;
/** Consistent icon actions with full-size touch targets. */
final class PanelActionButton extends View {
 static final int SOUND=0,VIBRATE=1,SILENT=2,EXPAND=3,COLLAPSE=4;
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Path path=new Path();
 private final RectF box=new RectF();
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
  int style=Ui.style(getContext());boolean highlight=selected||label.isEmpty()&&icon<=SILENT&&(style==4||style==6);
  paint.setStyle(Paint.Style.FILL);paint.setColor(highlight?Ui.accent(getContext()):Ui.track(getContext()));
  if(style==8){
   if(selected)c.drawCircle(cx,cy,16*d,paint);paint.setColor(Ui.text(getContext()));
   for(int i=0;i<20;i++){double angle=i*Math.PI/10;c.drawCircle(cx+(float)Math.cos(angle)*19*d,cy+(float)Math.sin(angle)*19*d,1*d,paint);}
  }else if(style==9){
   paint.setColor(highlight?0xDDEEF3FA:0x997C818A);box.set(cx-26*d,cy-17*d,cx+26*d,cy+17*d);c.drawRoundRect(box,14*d,14*d,paint);
   paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(d*.7f);paint.setColor(0x66FFFFFF);c.drawRoundRect(box,14*d,14*d,paint);paint.setStyle(Paint.Style.FILL);
  }else if(style==7){paint.setAlpha(highlight?255:170);box.set(cx-19*d,cy-17*d,cx+19*d,cy+17*d);c.drawRoundRect(box,14*d,14*d,paint);}
  else if(style==5){box.set(cx-19*d,cy-19*d,cx+19*d,cy+19*d);c.drawRoundRect(box,12*d,12*d,paint);}
  else if(style==3){if(selected){box.set(cx-19*d,cy-16*d,cx+19*d,cy+16*d);c.drawRoundRect(box,12*d,12*d,paint);}}
  else c.drawCircle(cx,cy,19*d,paint);
  paint.setAlpha(255);paint.setColor(highlight?Ui.onAccent(getContext()):Ui.text(getContext()));paint.setStrokeWidth((style==3?1.5f:1.8f)*d);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
  c.save();c.translate(cx,cy);c.scale(d,d);paint.setStyle(Paint.Style.STROKE);
  path.reset();
  if(icon==EXPAND&&style!=3){paint.setStyle(Paint.Style.FILL);for(int i=-1;i<=1;i++){c.drawCircle(i*5,style==8?-2:0,1.5f,paint);if(style==8)c.drawCircle(i*5,3,1.5f,paint);}paint.setStyle(Paint.Style.STROKE);}
  else if(icon==EXPAND||icon==COLLAPSE){float sign=icon==EXPAND?1:-1;path.moveTo(-5,-2*sign);path.lineTo(0,3*sign);path.lineTo(5,-2*sign);c.drawPath(path,paint);}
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
