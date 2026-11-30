package app.volumestyles;
import android.content.Context;
import android.view.*;
import android.widget.FrameLayout;
/** Shares one row between playback status and the physical edge collapse action. */
final class PanelFooter extends FrameLayout {
 private final View status,action;private final boolean left;private final int actionWidth;
 PanelFooter(Context c,View status,View action,boolean left){super(c);this.status=status;this.action=action;this.left=left;actionWidth=Ui.dp(c,Ui.style(c)==9?56:48);addView(status);addView(action);}
 @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);status.measure(MeasureSpec.makeMeasureSpec(Math.max(1,width-actionWidth),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));action.measure(MeasureSpec.makeMeasureSpec(actionWidth,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Ui.dp(getContext(),48),MeasureSpec.EXACTLY));setMeasuredDimension(resolveSize(width,w),resolveSize(Math.max(status.getMeasuredHeight(),action.getMeasuredHeight()),h));}
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){int x=actionLeft(left,getWidth(),actionWidth),y=centerTop(action.getMeasuredHeight(),getHeight());action.layout(x,y,x+actionWidth,y+action.getMeasuredHeight());int sx=left?actionWidth:0,sy=centerTop(status.getMeasuredHeight(),getHeight());status.layout(sx,sy,sx+status.getMeasuredWidth(),sy+status.getMeasuredHeight());}
 static int actionLeft(boolean left,int width,int actionWidth){return left?0:Math.max(0,width-actionWidth);}
 static int centerTop(int childHeight,int height){return Math.max(0,(height-childHeight)/2);}
}
