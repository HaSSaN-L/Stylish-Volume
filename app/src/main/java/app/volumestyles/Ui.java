package app.volumestyles;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.widget.*;
final class Ui {
 static final String[] STYLES={"One UI inspired","Android 15","Android 11","Android 12","OxygenOS inspired","Nothing dots","HyperOS glass"};
 static final int[] STYLE_IDS={3,4,5,6,7,8,9};
 static final String[] APP_THEMES={"System","Light","Dark","Pure Black","Nothing"};
 static final class PanelContext extends ContextWrapper {
  final int previewStyle;
  final BlurPreview blurPreview=new BlurPreview();
  PanelContext(Context base){this(base,-1);}
  PanelContext(Context base,int style){super(base);previewStyle=style;}
 }
 static Context panel(Context c){return c instanceof PanelContext?c:new PanelContext(c);}
 static Context preview(Context c,int style){return new PanelContext(c,style);}
 static int appTheme(Context c){return Math.max(0,Math.min(4,MixerService.prefs(c).getInt("app_theme",0)));}
 static boolean light(Context c){
  if(c instanceof PanelContext)return panelLight(c);
  int mode=appTheme(c);return mode==1||(mode==0&&(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_YES);
 }
 static boolean appMonet(Context c){return Build.VERSION.SDK_INT>=31&&MixerService.prefs(c).getBoolean("app_monet",true);}
 static int appSys(Context c,int l,int d){return c.getColor(light(c)?l:d);}
 static int bg(Context c){if(c instanceof PanelContext)return panelbg(c);if(appTheme(c)>=3)return Color.BLACK;return appMonet(c)?appSys(c,android.R.color.system_neutral1_50,android.R.color.system_neutral1_900):Color.parseColor(light(c)?"#F3F4F7":"#101416");}
 static int card(Context c){if(c instanceof PanelContext)return panelcard(c);if(appTheme(c)>=3)return Color.rgb(12,12,12);return appMonet(c)?appSys(c,android.R.color.system_neutral1_10,android.R.color.system_neutral2_800):Color.parseColor(light(c)?"#FFFFFF":"#202729");}
 static int text(Context c){if(c instanceof PanelContext)return paneltext(c);return light(c)?Color.rgb(25,28,29):Color.rgb(245,245,245);}
 static int muted(Context c){if(c instanceof PanelContext)return panelmuted(c);return light(c)?Color.rgb(87,96,99):Color.rgb(174,180,182);}
 static int accent(Context c){if(c instanceof PanelContext)return panelaccent(c);if(appMonet(c))return appSys(c,android.R.color.system_accent1_600,android.R.color.system_accent1_200);return appTheme(c)==4?Color.rgb(233,58,48):Color.rgb(87,167,146);}
 static int track(Context c){if(c instanceof PanelContext)return paneltrack(c);return light(c)?Color.rgb(220,226,226):Color.rgb(44,47,49);}
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static int style(Context c){if(c instanceof PanelContext&&((PanelContext)c).previewStyle>=3)return ((PanelContext)c).previewStyle;int saved=MixerService.prefs(c).getInt("style",6);return saved>=3&&saved<=9?saved:6;}
 static boolean monet(Context c){return Build.VERSION.SDK_INT>=31&&MixerService.prefs(c).getBoolean("monet",true);}
 static boolean panelBlur(Context c){SharedPreferences p=MixerService.prefs(c);return p.getBoolean("blur_panel",p.getBoolean("background_blur",false)&&!p.getBoolean("blur_expanded_only",false));}
 static boolean extendedBlur(Context c){SharedPreferences p=MixerService.prefs(c);return p.getBoolean("blur_extended_panel",p.getBoolean("background_blur",false));}
 static boolean blurRequested(Context c,boolean expanded){return c instanceof PanelContext&&((PanelContext)c).blurPreview.requests(expanded)||BlurOptions.enabled(panelBlur(c),extendedBlur(c),expanded);}
 static void previewBlur(Context c,boolean expanded,boolean dragging){if(c instanceof PanelContext)((PanelContext)c).blurPreview.start(expanded,dragging);}
 static void clearBlurPreview(Context c){if(c instanceof PanelContext)((PanelContext)c).blurPreview.clear();}
 static boolean adjustingBlur(Context c){return c instanceof PanelContext&&((PanelContext)c).blurPreview.adjusting;}
 static int blurRadius(Context c,boolean expanded){SharedPreferences p=MixerService.prefs(c);return BlurOptions.radius(p.getInt(expanded?"blur_extended_radius":"blur_panel_radius",p.getInt("blur_radius",16)));}
 static int savedBlurWidth(Context c,boolean expanded){SharedPreferences p=MixerService.prefs(c);return BlurWidthGeometry.width(p.getInt(expanded?"blur_extended_width":"blur_panel_width",p.getInt(expanded?"blur_extended_area":"blur_panel_area",0)));}
 static int blurWidth(Context c,boolean expanded){return blurRequested(c,expanded)&&blurRadius(c,expanded)>0?savedBlurWidth(c,expanded):0;}
 static int blurPadding(Context c,boolean expanded){PanelViewport v=PanelViewport.read(c);int gap=PanelViewport.horizontalInset(dp(c,PanelOptions.inset(c)),v.width(),dp(c,48));int width=PanelOptions.fitWidth(dp(c,PanelOptions.width(c,expanded)),v.width(),gap);return BlurWidthGeometry.padding(dp(c,blurWidth(c,expanded)),v.width()-2*gap,width);}
 static boolean panelLight(Context c){if(style(c)==8||style(c)==9)return false;if(monet(c)||PanelColors.neutralStyle(style(c)))return(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_YES;return style(c)==1||style(c)==3||style(c)==4;}
 static int sys(Context c,int l,int d){return c.getColor(panelLight(c)?l:d);}
 static int panelbg(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral1_50,android.R.color.system_neutral1_900);if(PanelColors.neutralStyle(style(c)))return panelLight(c)?0xFFF4F4F4:0xFF141414;return Color.parseColor(panelLight(c)?"#F1F3ED":style(c)==2?"#171329":"#101416");}
 static int panelcard(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral1_10,android.R.color.system_neutral2_800);if(PanelColors.neutralStyle(style(c)))return panelLight(c)?0xFFFFFFFF:0xFF242424;return Color.parseColor(panelLight(c)?"#FFFFFF":style(c)==2?"#29213F":"#202729");}
 static int paneltext(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral1_900,android.R.color.system_neutral1_50);if(PanelColors.neutralStyle(style(c)))return panelLight(c)?0xFF202020:0xFFF4F4F4;return Color.parseColor(panelLight(c)?"#17251F":"#F4FAF7");}
 static int panelmuted(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_neutral2_600,android.R.color.system_neutral2_200);if(PanelColors.neutralStyle(style(c)))return panelLight(c)?0xFF606060:0xFFBDBDBD;return Color.parseColor(panelLight(c)?"#54665E":"#ADBCB6");}
 static int panelaccent(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_accent1_600,android.R.color.system_accent1_200);if(PanelColors.neutralStyle(style(c)))return PanelColors.fallbackAccent(style(c),panelLight(c));String[] a={"#99F6D0","#17634E","#D7B9FF","#3779F5","#426947","#FF6168","#AAD59E","#E7E7E7","#F5F5F5","#FBFBFB"};return Color.parseColor(a[style(c)]);}
 static int paneltrack(Context c){if(Build.VERSION.SDK_INT>=31 && monet(c))return sys(c,android.R.color.system_accent1_100,android.R.color.system_neutral2_700);if(PanelColors.neutralStyle(style(c)))return PanelColors.fallbackTrack(style(c),panelLight(c));return panelLight(c)?Color.rgb(225,232,230):Color.rgb(61,70,73);}
 static int onAccent(Context c){return PanelColors.contrast(accent(c));}
 static int accentFor(Context c,int style){
  if(monet(c))return panelaccent(panel(c));
  if(PanelColors.neutralStyle(style))return PanelColors.fallbackAccent(style,panelLight(c));
  String[] colors={"#99F6D0","#17634E","#D7B9FF","#3779F5","#485D92","#009688","#00668B","#E7E7E7","#F5F5F5","#FBFBFB"};
  return Color.parseColor(colors[Math.max(0,Math.min(9,style))]);
 }
 static GradientDrawable panelBackground(Context c){
  if(style(c)==9){
   boolean blur=Build.VERSION.SDK_INT>=31&&blurRequested(c,true)&&blurRadius(c,true)>0&&c.getSystemService(android.view.WindowManager.class).isCrossWindowBlurEnabled();
   PanelColors colors=panelColors(c,9);GradientDrawable glass=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,monet(c)?new int[]{PanelColors.alpha(colors.glassTop,blur?160:239),PanelColors.alpha(colors.glassBottom,blur?144:239)}:blur?new int[]{0xA0828790,0x90717680}:new int[]{0xEF555A63,0xEF41464E});
   glass.setCornerRadius(dp(c,18));glass.setStroke(dp(c,1),0x55FFFFFF);return glass;
  }
  return shape(c,style(c)==8&&!monet(c)?Color.rgb(29,29,29):card(c),panelRadius(c));
 }
 static PanelColors panelColors(Context c,int style){return new PanelColors(style,monet(c),panelLight(c),accentFor(c,style),paneltrack(c),panelcard(c));}
 static int panelPalette(Context c){int hash=31*style(c)+(monet(c)?1:0);hash=31*hash+panelaccent(c);hash=31*hash+paneltrack(c);hash=31*hash+paneltext(c);return 31*hash+panelcard(c);}
 static int panelRadius(Context c){return style(c)==9?18:style(c)==5?16:style(c)==3?24:26;}
 static boolean vertical(Context c){return MixerService.prefs(c).getBoolean("vertical_sliders",false);}
 static int palette(Context c){return bg(c)^accent(c)^card(c);}
 static GradientDrawable shape(Context c,int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,r));return d;}
 static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 static TextView text(Context c,String s,int size,int color){TextView v=new TextView(c);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setTypeface(Typeface.create((c instanceof PanelContext?style(c)==8:appTheme(c)==4)?"monospace":"sans-serif",Typeface.NORMAL));v.setIncludeFontPadding(false);return v;}
 static TextView caption(Context c,String s){TextView v=text(c,s,11,muted(c));v.setLetterSpacing(.12f);return v;}
 static void gap(LinearLayout l,int h){l.addView(new View(l.getContext()),new LinearLayout.LayoutParams(1,dp(l.getContext(),h)));}
 static LinearLayout cardView(Context c){LinearLayout l=column(c);int p=dp(c,20);l.setPadding(p,p,p,p);l.setBackground(shape(c,card(c),28));return l;}
 static Button button(Context c,String s,Runnable action){Button b=new Button(c);b.setText(s);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(text(c));b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(track(c)),shape(c,card(c),24),null));b.setMinHeight(dp(c,48));b.setOnClickListener(v->action.run());return b;}
}
