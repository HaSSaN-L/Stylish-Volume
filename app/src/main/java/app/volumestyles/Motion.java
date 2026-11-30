package app.volumestyles;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
final class Motion {
 static boolean enabled(Context c){return MixerService.prefs(c).getBoolean("animations",true)&&ValueAnimator.areAnimatorsEnabled();}
 static void enter(View v){
  if(!enabled(v.getContext()))return;
  v.animate().cancel();v.setAlpha(0);v.setTranslationY(Ui.dp(v.getContext(),5));
  v.animate().alpha(1).translationY(0).setDuration(150).setInterpolator(new DecelerateInterpolator()).start();
 }
}