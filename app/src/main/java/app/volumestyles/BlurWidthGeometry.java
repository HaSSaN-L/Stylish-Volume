package app.volumestyles;
/** Horizontal blur growth starts at the complete panel and icon border. */
final class BlurWidthGeometry {
 static int width(int value){return Math.max(0,Math.min(32,value));}
 static int padding(int requested,int availableWidth,int contentWidth){return Math.min(Math.max(0,requested),Math.max(0,(availableWidth-contentWidth)/2));}
 static boolean surround(int action,float x,int width,int padding){return action==0&&padding>0&&(x<padding||x>=width-padding);}
}
