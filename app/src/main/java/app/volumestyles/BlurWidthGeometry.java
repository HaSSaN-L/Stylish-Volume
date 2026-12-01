package app.volumestyles;
/** Horizontal blur follows the visible rail and icon faces, excluding layout gutters. */
final class BlurWidthGeometry {
 static int width(int value){return Math.max(0,Math.min(16,value));}
 static int faceInset(int viewWidth,int faceWidth){return Math.max(0,(viewWidth-faceWidth)/2);}
 static int left(int border,int extra,int windowWidth){return Math.max(0,Math.min(Math.max(0,windowWidth-1),border-extra));}
 static int right(int border,int extra,int left,int windowWidth){return Math.max(left+1,Math.min(windowWidth,border+extra));}
 static int edgeOffset(int left,int right,int windowWidth,boolean leftEdge){return leftEdge?left:windowWidth-right;}
 static int padding(int requested,int availableWidth,int contentWidth){return Math.min(Math.max(0,requested),Math.max(0,(availableWidth-contentWidth)/2));}
 static boolean surround(int action,float x,int width,int padding){return action==0&&padding>0&&(x<padding||x>=width-padding);}
}
