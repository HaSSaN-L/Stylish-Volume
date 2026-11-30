package app.volumestyles;
import android.content.Context;
import android.graphics.Rect;
import android.view.*;
import android.widget.FrameLayout;
/** Reserves the physical screen edge for the expanded collapse action. */
final class PanelEdgeLayout extends FrameLayout {
 static int arrow(boolean expanded,boolean left){return expanded?(left?PanelActionButton.COLLAPSE_LEFT:PanelActionButton.COLLAPSE_RIGHT):PanelActionButton.EXPAND;}
 private final View body,action,track;private final boolean left;private final int actionWidth;private final Rect bounds=new Rect();
 PanelEdgeLayout(Context c,View body,View action,View track,boolean left){super(c);this.body=body;this.action=action;this.track=track;this.left=left;actionWidth=Ui.dp(c,Ui.style(c)==9?56:48);addView(body);addView(action);}
 @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);body.measure(MeasureSpec.makeMeasureSpec(Math.max(1,width-actionWidth),MeasureSpec.EXACTLY),h);action.measure(MeasureSpec.makeMeasureSpec(actionWidth,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Ui.dp(getContext(),48),MeasureSpec.EXACTLY));setMeasuredDimension(resolveSize(width,w),resolveSize(Math.max(body.getMeasuredHeight(),action.getMeasuredHeight()),h));}
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){int bx=left?actionWidth:0;body.layout(bx,0,bx+body.getMeasuredWidth(),body.getMeasuredHeight());track.getDrawingRect(bounds);offsetDescendantRectToMyCoords(track,bounds);int x=actionLeft(left,getWidth(),actionWidth),y=actionTop(bounds.centerY(),action.getMeasuredHeight(),getHeight());action.layout(x,y,x+actionWidth,y+action.getMeasuredHeight());}
 static int actionLeft(boolean left,int width,int actionWidth){return left?0:Math.max(0,width-actionWidth);}
 static int actionTop(int center,int actionHeight,int height){return Math.max(0,Math.min(Math.max(0,height-actionHeight),center-actionHeight/2));}
}
