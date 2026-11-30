package app.volumestyles;
import android.content.Context;
import android.graphics.Rect;
import android.view.*;
import android.widget.FrameLayout;
/** Reserves a side action and aligns it to the actual laid-out main track center. */
final class SliderSideLayout extends FrameLayout {
 private final View body,action,track;private final boolean left;private final int actionWidth;
 private final Rect trackBounds=new Rect();
 SliderSideLayout(Context c,View body,View action,View track,boolean left){
  super(c);this.body=body;this.action=action;this.track=track;this.left=left;actionWidth=Ui.dp(c,Ui.style(c)==9?56:48);addView(body);addView(action);
 }
 @Override protected void onMeasure(int widthSpec,int heightSpec){
  int width=MeasureSpec.getSize(widthSpec);body.measure(MeasureSpec.makeMeasureSpec(Math.max(1,width-actionWidth),MeasureSpec.EXACTLY),heightSpec);
  action.measure(MeasureSpec.makeMeasureSpec(actionWidth,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Ui.dp(getContext(),48),MeasureSpec.EXACTLY));
  setMeasuredDimension(resolveSize(width,widthSpec),resolveSize(Math.max(body.getMeasuredHeight(),action.getMeasuredHeight()),heightSpec));
 }
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
  int x=left?actionWidth:0;body.layout(x,0,x+body.getMeasuredWidth(),body.getMeasuredHeight());
  track.getDrawingRect(trackBounds);offsetDescendantRectToMyCoords(track,trackBounds);
  int y=sideTop(trackBounds.top,trackBounds.height(),action.getMeasuredHeight(),getHeight());int ax=left?0:getWidth()-actionWidth;
  action.layout(ax,y,ax+actionWidth,y+action.getMeasuredHeight());
 }
 static int sideTop(int trackTop,int trackHeight,int actionHeight,int availableHeight){return Math.max(0,Math.min(Math.max(0,availableHeight-actionHeight),trackTop+(trackHeight-actionHeight)/2));}
}
