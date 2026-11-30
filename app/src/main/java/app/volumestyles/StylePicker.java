package app.volumestyles;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
final class StylePicker extends HorizontalScrollView {
 StylePicker(Context c,Runnable changed){
  super(c);setHorizontalScrollBarEnabled(false);
  LinearLayout row=new LinearLayout(c);row.setPadding(0,Ui.dp(c,4),0,Ui.dp(c,4));addView(row);
  View selected=null;
  for(int i=0;i<Ui.STYLES.length;i++){
   final int style=Ui.STYLE_IDS[i];boolean active=Ui.style(c)==style;
   LinearLayout card=Ui.column(c);card.setGravity(Gravity.CENTER);int p=Ui.dp(c,10);card.setPadding(p,p,p,p);
   GradientDrawable bg=Ui.shape(c,Ui.card(c),20);bg.setStroke(Ui.dp(c,active?2:1),active?Ui.accent(c):Ui.track(c));card.setBackground(bg);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(Ui.dp(c,138),Ui.dp(c,230));lp.setMarginEnd(Ui.dp(c,10));row.addView(card,lp);
   FrameLayout preview=new FrameLayout(c);StyleSlider slider=new StyleSlider(c,Ui.vertical(c),style);slider.max(100);slider.progress(65);
   slider.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   Context pc=Ui.preview(c,style);LinearLayout sample=Ui.column(pc);sample.setGravity(Gravity.CENTER_HORIZONTAL);
   PanelActionButton sound=new PanelActionButton(pc,PanelActionButton.SOUND,"",()->{});sound.setEnabled(false);sound.setScaleX(.75f);sound.setScaleY(.75f);sound.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   PanelActionButton expand=new PanelActionButton(pc,PanelActionButton.arrow(Ui.vertical(c),false,PanelOptions.left(c)),"",()->{});expand.setEnabled(false);expand.setScaleX(.75f);expand.setScaleY(.75f);expand.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   sample.addView(sound,new LinearLayout.LayoutParams(Ui.dp(c,56),Ui.dp(c,40)));
   sample.addView(slider,new LinearLayout.LayoutParams(Ui.vertical(c)?Ui.dp(c,56):-1,Ui.vertical(c)?Ui.dp(c,80):Ui.dp(c,52)));
   sample.addView(expand,new LinearLayout.LayoutParams(Ui.dp(c,56),Ui.dp(c,40)));
   FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-1,-2);sp.gravity=Gravity.CENTER;preview.addView(sample,sp);
   card.addView(preview,new LinearLayout.LayoutParams(-1,0,1));
   TextView name=Ui.text(c,Ui.STYLES[i].replace(" inspired",""),13,Ui.text(c));name.setGravity(Gravity.CENTER);card.addView(name);
   TextView state=Ui.text(c,active?"Selected":"Preview",11,active?Ui.accent(c):Ui.muted(c));state.setGravity(Gravity.CENTER);card.addView(state);
   card.setContentDescription(Ui.STYLES[i]+(active?", selected":", select style"));card.setFocusable(true);card.setOnClickListener(v->{if(style==Ui.style(c))return;Haptics.tap(c);MixerService.prefs(c).edit().putInt("style",style).apply();changed.run();});
   if(active)selected=card;
  }
  final View target=selected;if(target!=null)post(()->scrollTo(Math.max(0,target.getLeft()-Ui.dp(c,12)),0));
 }
}
