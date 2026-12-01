package app.volumestyles;
import android.content.Context;
import android.graphics.*;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.*;
/** Current overlay display bounds, excluding stable system bars and cutouts. */
final class PanelViewport {
 final int left,top,right,bottom,leftInset,rightInset;
 PanelViewport(int left,int top,int right,int bottom){this(left,top,right,bottom,left,0);}
 PanelViewport(int left,int top,int right,int bottom,int leftInset,int rightInset){this.left=left;this.top=top;this.right=Math.max(left+1,right);this.bottom=Math.max(top+1,bottom);this.leftInset=Math.max(0,leftInset);this.rightInset=Math.max(0,rightInset);}
 int width(){return right-left;}int height(){return bottom-top;}
 // An edge-relative distance stays anchored even while rotation metrics settle.
 int edgeDistance(int gap,boolean leftEdge){return (leftEdge?leftInset:rightInset)+Math.max(0,gap);}
 static PanelViewport read(Context c){
  WindowManager wm=c.getSystemService(WindowManager.class);
  if(Build.VERSION.SDK_INT>=30){
   WindowMetrics metrics=wm.getCurrentWindowMetrics();Rect b=metrics.getBounds();Insets i=metrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   return new PanelViewport(b.left+i.left,b.top+i.top,b.right-i.right,b.bottom-i.bottom,i.left,i.right);
  }
  DisplayMetrics full=new DisplayMetrics(),usable=new DisplayMetrics();Display display=wm.getDefaultDisplay();display.getRealMetrics(full);display.getMetrics(usable);
  int statusId=c.getResources().getIdentifier("status_bar_height","dimen","android");int status=statusId==0?Ui.dp(c,24):c.getResources().getDimensionPixelSize(statusId);
  int side=Math.max(0,full.widthPixels-usable.widthPixels),nav=Math.max(0,full.heightPixels-usable.heightPixels);
  boolean navLeft=display.getRotation()==Surface.ROTATION_270;
  return new PanelViewport(navLeft?side:0,status,full.widthPixels-(navLeft?0:side),full.heightPixels-nav,navLeft?side:0,navLeft?0:side);
 }
 static int maxTrackDp(int usableHeightDp,boolean expanded){return Math.max(32,usableHeightDp-(expanded?238:184));}
 static int horizontalInset(int requested,int width,int minimum){return Math.min(Math.max(0,requested),Math.max(0,(width-minimum)/2));}
 static int position(int start,int available,int length,int percent,int margin){int safeMargin=Math.min(Math.max(0,margin),Math.max(0,(available-length)/2));return start+safeMargin+Math.max(0,available-length-2*safeMargin)*Math.max(0,Math.min(100,percent))/100;}
 static int edgeX(int left,int right,int width,int inset,boolean leftEdge){return leftEdge?left+inset:right-inset-width;}
}
