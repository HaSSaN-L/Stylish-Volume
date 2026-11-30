package app.volumestyles;
import android.content.Context;
import android.graphics.Rect;
import android.view.*;
import android.widget.FrameLayout;
/** Keeps the footer arrow beneath the actual main track, including rail scrolling. */
final class SliderFooter extends FrameLayout {
 private final View action,track;private final Rect bounds=new Rect();
 private final ViewTreeObserver.OnScrollChangedListener scroll=this::align;
 SliderFooter(Context c,View action,View track,int width){super(c);this.action=action;this.track=track;addView(action,new LayoutParams(Ui.dp(c,width),Ui.dp(c,48)));}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();getViewTreeObserver().addOnScrollChangedListener(scroll);}
 @Override protected void onDetachedFromWindow(){if(getViewTreeObserver().isAlive())getViewTreeObserver().removeOnScrollChangedListener(scroll);super.onDetachedFromWindow();}
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);align();}
 private void align(){
  if(!(getParent() instanceof ViewGroup)||track.getWidth()==0||action.getMeasuredWidth()==0)return;
  ViewGroup root=(ViewGroup)getParent();track.getDrawingRect(bounds);root.offsetDescendantRectToMyCoords(track,bounds);
  int x=left(bounds.centerX()-getLeft(),action.getMeasuredWidth(),getWidth());action.layout(x,0,x+action.getMeasuredWidth(),action.getMeasuredHeight());
 }
 static int left(int trackCenter,int actionWidth,int footerWidth){return Math.max(0,Math.min(Math.max(0,footerWidth-actionWidth),trackCenter-actionWidth/2));}
}
