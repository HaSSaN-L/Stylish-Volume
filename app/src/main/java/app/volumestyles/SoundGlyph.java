package app.volumestyles;
import android.graphics.*;
/** Stream glyphs; geometry is independently drawn, with no proprietary assets. */
final class SoundGlyph {
 private final Path path=new Path();
 void draw(Canvas c,Paint p,float x,float y,float scale,int tint,int stream,boolean muted){
  c.save();c.translate(x,y);c.scale(scale,scale);p.setShader(null);p.setColor(tint);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);path.reset();
  if(stream==3){ // music
   c.drawLine(-1,-7,-1,4,p);c.drawLine(-1,-7,7,-9,p);c.drawLine(7,-9,7,2,p);p.setStyle(Paint.Style.FILL);c.drawOval(-7,2,0,7,p);c.drawOval(1,0,8,5,p);
  }else if(stream==2||stream==5){ // bell
   path.moveTo(-7,4);path.lineTo(-5,1);path.lineTo(-5,-3);path.cubicTo(-5,-10,5,-10,5,-3);path.lineTo(5,1);path.lineTo(7,4);path.close();c.drawPath(path,p);c.drawArc(-2,4,2,9,0,180,false,p);
  }else if(stream==4){ // alarm
   c.drawCircle(0,0,7,p);c.drawLine(0,-4,0,0,p);c.drawLine(0,0,4,2,p);c.drawLine(-8,-6,-4,-9,p);c.drawLine(4,-9,8,-6,p);c.drawLine(-4,6,-6,9,p);c.drawLine(4,6,6,9,p);
  }else if(stream==0){ // call
   path.moveTo(-7,-8);path.cubicTo(-10,0,-2,9,6,8);path.lineTo(8,4);path.lineTo(3,1);path.lineTo(1,4);path.cubicTo(-2,3,-5,0,-4,-3);path.lineTo(-1,-5);path.lineTo(-4,-9);path.close();c.drawPath(path,p);
  }else { // speaker, used for app/system audio
   path.moveTo(-8,-3);path.lineTo(-4,-3);path.lineTo(1,-7);path.lineTo(1,7);path.lineTo(-4,3);path.lineTo(-8,3);path.close();p.setStyle(Paint.Style.FILL);c.drawPath(path,p);p.setStyle(Paint.Style.STROKE);c.drawArc(0,-6,10,6,-55,110,false,p);
  }
  if(muted){p.setStyle(Paint.Style.STROKE);c.drawLine(-9,-9,9,9,p);}
  p.setStyle(Paint.Style.FILL);c.restore();
 }
}
