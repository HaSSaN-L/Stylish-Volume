package app.volumestyles;
import android.graphics.*;
import android.content.Context;
import android.graphics.drawable.Drawable;
/** Filled, normalized glyphs centered using the bounds of the complete silhouette. */
final class ButtonGlyph {
 private final Path fill=new Path(),stroke=new Path(),outline=new Path();
 private final RectF bounds=new RectF();
 private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 private int lastIcon=-1,lastStyle=-1;
 private final Drawable[] modes=new Drawable[3];
 void draw(Canvas c,Paint paint,int icon,int style,float x,float y,float density,Context context){
  if(icon>=PanelActionButton.SOUND&&icon<=PanelActionButton.SILENT){
   if(modes[icon]==null){modes[icon]=context.getDrawable(icon==PanelActionButton.SOUND?R.drawable.ic_mode_sound:icon==PanelActionButton.VIBRATE?R.drawable.ic_mode_vibrate:R.drawable.ic_mode_silent).mutate();modes[icon].setBounds(-12,-12,12,12);}Drawable modeDrawable=modes[icon];
   modeDrawable.setTint(paint.getColor());modeDrawable.setAlpha(paint.getAlpha());c.save();c.translate(x,y);c.scale(density,density);modeDrawable.draw(c);c.restore();return;
  }
  if(icon!=lastIcon||style!=lastStyle){lastIcon=icon;lastStyle=style;prepare(icon,style);}
  c.save();c.translate(x,y);c.scale(density,density);c.translate(ButtonFrame.centerOffset(bounds.left,bounds.right),ButtonFrame.centerOffset(bounds.top,bounds.bottom));paint.setStyle(Paint.Style.FILL);c.drawPath(fill,paint);c.restore();
 }
 private void prepare(int icon,int style){
  fill.reset();stroke.reset();outline.reset();
  if(icon>=PanelActionButton.EXPAND_LEFT){
   boolean left=icon==PanelActionButton.EXPAND_LEFT||icon==PanelActionButton.COLLAPSE_LEFT;
   float sign=left?-1:1;stroke.moveTo(-2*sign,-5);stroke.lineTo(3*sign,0);stroke.lineTo(-2*sign,5);
  }else if(icon==PanelActionButton.EXPAND&&style!=3){
   for(int i=-1;i<=1;i++){fill.addCircle(i*5,style==8?-2.5f:0,1.5f,Path.Direction.CW);if(style==8)fill.addCircle(i*5,2.5f,1.5f,Path.Direction.CW);}
  }else if(icon==PanelActionButton.EXPAND||icon==PanelActionButton.COLLAPSE){
   float sign=icon==PanelActionButton.EXPAND?1:-1;stroke.moveTo(-5,-2*sign);stroke.lineTo(0,3*sign);stroke.lineTo(5,-2*sign);
  }
  pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(style==3?1.5f:1.8f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
  pen.getFillPath(stroke,outline);fill.addPath(outline);fill.computeBounds(bounds,true);
 }
}
