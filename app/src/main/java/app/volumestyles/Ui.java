package app.volumestyles;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.widget.*;
final class Ui {
 static final String[] STYLES={"Midnight","Paper","Aurora","One UI inspired","Android 15 (OSS)","Android 11 (OSS)","Android 12 / Monet","OxygenOS inspired","Nothing dots","HyperOS glass"};
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static int style(Context c){return Math.max(0,Math.min(9,MixerService.prefs(c).getInt("style",6)));}
 static boolean monet(Context c){return Build.VERSION.SDK_INT>=31&&MixerService.prefs(c).getBoolean("monet",true);}
 static boolean light(Context c){if(style(c)==8||style(c)==9)return false;if(monet(c)||style(c)==6)return(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_YES;return style(c)==1||style(c)==3||style(c)==4;}
 static int sys(Context c,int l,int d){return c.getColor(light(c)?l:d);}
 static int bg(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral1_50,android.R.color.system_neutral1_900);return Color.parseColor(light(c)?"#F1F3ED":style(c)==2?"#171329":"#101416");}
 static int card(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral1_10,android.R.color.system_neutral2_800);return Color.parseColor(light(c)?"#FFFFFF":style(c)==2?"#29213F":"#202729");}
 static int text(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral1_900,android.R.color.system_neutral1_50);return Color.parseColor(light(c)?"#17251F":"#F4FAF7");}
 static int muted(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral2_600,android.R.color.system_neutral2_200);return Color.parseColor(light(c)?"#54665E":"#ADBCB6");}
 static int accent(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_accent1_600,android.R.color.system_accent1_200);String[] a={"#99F6D0","#17634E","#D7B9FF","#3779F5","#426947","#FF6168","#AAD59E","#E7E7E7","#F5F5F5","#FBFBFB"};return Color.parseColor(a[style(c)]);}
 static int track(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_accent1_100,android.R.color.system_neutral2_700);return light(c)?Color.rgb(225,232,230):Color.rgb(61,70,73);}
 static int onAccent(Context c){return Color.luminance(accent(c))>.45?Color.rgb(20,35,28):Color.WHITE;}
 static int accentFor(Context c,int style){
  if(monet(c))return accent(c);
  String[] colors={"#99F6D0","#17634E","#D7B9FF","#3779F5","#485D92","#009688","#00668B","#E7E7E7","#F5F5F5","#FBFBFB"};
  return Color.parseColor(colors[Math.max(0,Math.min(9,style))]);
 }
 static GradientDrawable panelBackground(Context c){
  if(style(c)==9){
   GradientDrawable glass=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xE6505155,0xE62F3033});
   glass.setCornerRadius(dp(c,26));glass.setStroke(dp(c,1),0x66FFFFFF);return glass;
  }
  return shape(c,style(c)==8?Color.rgb(29,29,29):card(c),panelRadius(c));
 }
 static int panelRadius(Context c){return style(c)==5?16:style(c)==3?24:26;}
 static boolean vertical(Context c){return MixerService.prefs(c).getBoolean("vertical_sliders",false);}
 static int palette(Context c){return bg(c)^accent(c)^card(c);}
 static GradientDrawable shape(Context c,int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,r));return d;}
 static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 static TextView text(Context c,String s,int size,int color){TextView v=new TextView(c);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setTypeface(Typeface.create(style(c)==8?"monospace":"sans-serif",Typeface.NORMAL));v.setIncludeFontPadding(false);return v;}
 static TextView caption(Context c,String s){TextView v=text(c,s,11,muted(c));v.setLetterSpacing(.12f);return v;}
 static void gap(LinearLayout l,int h){l.addView(new View(l.getContext()),new LinearLayout.LayoutParams(1,dp(l.getContext(),h)));}
 static LinearLayout cardView(Context c){LinearLayout l=column(c);int p=dp(c,20);l.setPadding(p,p,p,p);l.setBackground(shape(c,card(c),28));return l;}
 static Button button(Context c,String s,Runnable action){Button b=new Button(c);b.setText(s);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(text(c));b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(track(c)),shape(c,card(c),24),null));b.setMinHeight(dp(c,48));b.setOnClickListener(v->action.run());return b;}
}