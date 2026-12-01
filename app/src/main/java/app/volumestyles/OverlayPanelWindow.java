package app.volumestyles;
import android.animation.*;
import android.app.Dialog;
import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import java.util.function.Consumer;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Separate visual and control windows let blur shrink without clipping any controls. */
final class OverlayPanelWindow {
 private final Context c;private final Dialog dialog;private final Window window;private final View content;
 private final Dialog backdrop;private final Window backdropWindow;
 private final GradientDrawable surface=new GradientDrawable();
 private ValueAnimator animation;private float radius,alpha;private int targetRadius=-1,targetAlpha=-1;
 private boolean dismissing;private int surfaceTint;
 private final BooleanSupplier expanded;
 private final Supplier<Rect> blurBounds;private int visualX=Integer.MIN_VALUE,visualY,visualWidth,visualHeight;
 private final ViewTreeObserver.OnPreDrawListener followBounds=this::followBackdrop;
 private boolean followBackdrop(){if(dialog.isShowing()&&!dismissing)placeBackdrop(window.getAttributes());return true;}
 OverlayPanelWindow(Context c,View content,BooleanSupplier expanded,Supplier<Rect> blurBounds,Runnable outside,Consumer<OverlayPanelWindow> dismissed){
  this.c=Ui.panel(c);this.content=content;this.expanded=expanded;this.blurBounds=blurBounds;
  backdrop=new Dialog(c,R.style.VolumeOverlay);backdrop.setCancelable(false);
  backdropWindow=backdrop.getWindow();backdropWindow.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);backdropWindow.setFormat(PixelFormat.TRANSLUCENT);
  View blank=new View(c);blank.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);backdrop.setContentView(blank);
  backdropWindow.setBackgroundDrawable(surface);backdropWindow.getDecorView().setPadding(0,0,0,0);
  dialog=new Dialog(c,R.style.VolumeOverlay){
   @Override public boolean dispatchTouchEvent(MotionEvent e){View decor=getWindow().getDecorView();if(PanelInteraction.outside(e.getActionMasked(),e.getX(),e.getY(),decor.getWidth(),decor.getHeight())){outside.run();return true;}return super.dispatchTouchEvent(e);}
   @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_OUTSIDE){outside.run();return true;}return super.onTouchEvent(e);}
  };
  dialog.setCancelable(true);dialog.setCanceledOnTouchOutside(true);
  dialog.setOnDismissListener(d->{cancelAnimation();if(content.getViewTreeObserver().isAlive())content.getViewTreeObserver().removeOnPreDrawListener(followBounds);backdrop.dismiss();dismissed.accept(this);});
  window=dialog.getWindow();window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);window.setFormat(PixelFormat.TRANSLUCENT);
  window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH|WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
  window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND|WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
  surface.setCornerRadius(Ui.dp(c,Ui.panelRadius(this.c)));surface.setColor(0x00000000);window.setBackgroundDrawable(new ColorDrawable(0x00000000));
  dialog.setContentView(content);window.getDecorView().setPadding(0,0,0,0);
 }
 WindowManager.LayoutParams attributes(){return window.getAttributes();}
 private void placeBackdrop(WindowManager.LayoutParams layout){
  WindowManager.LayoutParams visual=new WindowManager.LayoutParams();visual.copyFrom(layout);
  Rect borders=blurBounds.get();if(content.isLaidOut()&&content.getWidth()==layout.width&&borders.left<borders.right){int extra=content.getPaddingLeft();int left=BlurWidthGeometry.left(borders.left,extra,layout.width),right=BlurWidthGeometry.right(borders.right,extra,left,layout.width);boolean leftEdge=(layout.gravity&Gravity.HORIZONTAL_GRAVITY_MASK)==Gravity.LEFT;visual.x+=BlurWidthGeometry.edgeOffset(left,right,layout.width,leftEdge);visual.width=right-left;}
  visual.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
  visual.flags&=~(WindowManager.LayoutParams.FLAG_DIM_BEHIND|WindowManager.LayoutParams.FLAG_BLUR_BEHIND|WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH);visual.dimAmount=0;
  if(visual.x!=visualX||visual.y!=visualY||visual.width!=visualWidth||visual.height!=visualHeight){visualX=visual.x;visualY=visual.y;visualWidth=visual.width;visualHeight=visual.height;backdropWindow.setAttributes(visual);}
 }
 void show(WindowManager.LayoutParams layout){placeBackdrop(layout);backdrop.show();visualX=Integer.MIN_VALUE;placeBackdrop(layout);window.setAttributes(layout);dialog.show();window.setAttributes(layout);content.getViewTreeObserver().addOnPreDrawListener(followBounds);effect();}
 void update(WindowManager.LayoutParams layout){
  layout.flags&=~(WindowManager.LayoutParams.FLAG_DIM_BEHIND|WindowManager.LayoutParams.FLAG_BLUR_BEHIND);layout.dimAmount=0;
  placeBackdrop(layout);window.setAttributes(layout);effect();
 }
 void effect(){
  if(dismissing)return;
  boolean extended=expanded.getAsBoolean();boolean requested=Ui.blurRequested(c,extended);
  surface.setCornerRadius(Ui.dp(c,Ui.panelRadius(c)));
  boolean available=Build.VERSION.SDK_INT>=31&&c.getSystemService(WindowManager.class).isCrossWindowBlurEnabled();
  int level=Ui.blurRadius(c,extended);
  int nextRadius=BlurOptions.targetRadius(requested,available,level,c.getResources().getDisplayMetrics().density);
  int nextAlpha=BlurOptions.surfaceAlpha(requested,available,level);
  if(nextRadius==targetRadius&&nextAlpha==targetAlpha){if(Ui.adjustingBlur(c)){cancelAnimation();apply(nextRadius,nextAlpha);}else if(surfaceTint!=Ui.card(c))apply(radius,alpha);return;}
  targetRadius=nextRadius;targetAlpha=nextAlpha;
  transition(nextRadius,nextAlpha,canAnimate(),null);
 }
 private boolean canAnimate(){return !Ui.adjustingBlur(c)&&Motion.enabled(c)&&MixerService.prefs(c).getBoolean("blur_animation",true);}
 private void apply(float value,float opacity){
  radius=value;alpha=opacity;
  surfaceTint=Ui.card(c);surface.setColor((Math.round(opacity)<<24)|(surfaceTint&0x00FFFFFF));
  if(Build.VERSION.SDK_INT>=31)backdropWindow.setBackgroundBlurRadius(Math.round(value));
  backdropWindow.getDecorView().invalidate();
 }
 private void cancelAnimation(){if(animation!=null){animation.removeAllListeners();animation.cancel();animation=null;}}
 private void transition(float toRadius,float toAlpha,boolean animate,Runnable finished){
  cancelAnimation();
  if(!animate){apply(toRadius,toAlpha);if(finished!=null)finished.run();return;}
  float fromRadius=radius,fromAlpha=alpha;
  animation=ValueAnimator.ofFloat(0,1);animation.setDuration(dismissing?120:180);animation.setInterpolator(new DecelerateInterpolator());
  animation.addUpdateListener(a->{float f=(Float)a.getAnimatedValue();apply(BlurOptions.interpolate(fromRadius,toRadius,f),BlurOptions.interpolate(fromAlpha,toAlpha,f));});
  animation.addListener(new AnimatorListenerAdapter(){@Override public void onAnimationEnd(Animator a){animation=null;if(finished!=null)finished.run();}});animation.start();
 }
 void dismiss(boolean animate){
  if(dismissing&&!animate){cancelAnimation();apply(0,0);finishDismiss();return;}
  dismissing=true;window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
  boolean smooth=animate&&canAnimate();if(smooth)content.animate().alpha(0).setDuration(120).start();
  transition(0,0,smooth,this::finishDismiss);
 }
 private void finishDismiss(){backdrop.dismiss();dialog.dismiss();}
}
