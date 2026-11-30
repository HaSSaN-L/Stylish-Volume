package app.volumestyles;
/** One coordinate model for the button face, icon center and ripple mask. */
final class ButtonFrame {
 final int width,height,radius;
 private ButtonFrame(int width,int height,int radius){this.width=width;this.height=height;this.radius=radius;}
 static ButtonFrame of(int style){
  switch(style){case 3:return new ButtonFrame(38,32,12);case 5:return new ButtonFrame(38,38,12);case 7:return new ButtonFrame(38,34,14);case 8:return new ButtonFrame(40,40,20);case 9:return new ButtonFrame(52,34,14);default:return new ButtonFrame(38,38,19);}
 }
 static float centerY(float viewHeight,boolean hasLabel,float density){return hasLabel?23*density:viewHeight/2;}
 static float centerOffset(float min,float max){return -(min+max)/2;}
}
