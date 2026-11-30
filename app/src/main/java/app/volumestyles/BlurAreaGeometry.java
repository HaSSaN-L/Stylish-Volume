package app.volumestyles;
/** Keeps optional blur surroundings local without taking space from the controls. */
final class BlurAreaGeometry {
 static int area(int value){return Math.max(-32,Math.min(32,value));}
 static int inset(int area,int width,int height,int minimum){return Math.min(Math.max(0,-area),Math.max(0,(Math.min(width,height)-minimum)/2));}
 static int padding(int requested,int width,int height,int contentWidth,int minimumHeight){return Math.min(Math.max(0,requested),Math.min(Math.max(0,(width-contentWidth)/2),Math.max(0,(height-minimumHeight)/2)));}
 static boolean surround(int action,float x,float y,int width,int height,int padding){return action==0&&padding>0&&(x<padding||y<padding||x>=width-padding||y>=height-padding);}
}
