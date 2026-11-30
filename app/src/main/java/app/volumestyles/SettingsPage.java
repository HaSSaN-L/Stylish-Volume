package app.volumestyles;
import android.content.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import java.util.function.IntConsumer;

/** Focused settings pages; app appearance never writes the panel style preference. */
final class SettingsPage extends LinearLayout {
 private final Context c;private final Runnable changed;
 private TextView blurStatus;
 private final java.util.function.Consumer<Boolean> blurListener=enabled->post(this::refreshBlurStatus);
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(Build.VERSION.SDK_INT>=31&&blurStatus!=null)c.getSystemService(WindowManager.class).addCrossWindowBlurEnabledListener(blurListener);}
 @Override protected void onDetachedFromWindow(){if(Build.VERSION.SDK_INT>=31&&blurStatus!=null)c.getSystemService(WindowManager.class).removeCrossWindowBlurEnabledListener(blurListener);super.onDetachedFromWindow();}
 private void refreshBlurStatus(){if(blurStatus!=null)blurStatus.setText(BlurOptions.status(Build.VERSION.SDK_INT>=31&&c.getSystemService(WindowManager.class).isCrossWindowBlurEnabled(),(Ui.panelBlur(c)&&Ui.blurRadius(c,false)>0)||(Ui.extendedBlur(c)&&Ui.blurRadius(c,true)>0)));}
 private void previewEffects(){if(MixerService.instance!=null)MixerService.instance.previewEffects();refreshBlurStatus();}
 private void previewEffects(boolean expanded){if(MixerService.instance!=null)MixerService.instance.previewEffects(expanded);refreshBlurStatus();}
 private void previewBlur(boolean expanded,boolean dragging){if(MixerService.instance==null){if(!dragging)Toast.makeText(c,"Enable Stylish Volume to preview blur.",Toast.LENGTH_SHORT).show();return;}MixerService.instance.previewBlur(expanded,dragging);if(blurStatus!=null)blurStatus.setText(BlurOptions.status(Build.VERSION.SDK_INT>=31&&c.getSystemService(WindowManager.class).isCrossWindowBlurEnabled(),Ui.blurRadius(c,expanded)>0)+" Preview is temporary; saved blur switches stay unchanged.");}
 private void blurAction(String title,Runnable action){Button button=Ui.button(c,title,action);button.setGravity(Gravity.CENTER);button.setPadding(Ui.dp(c,12),0,Ui.dp(c,12),0);LayoutParams lp=new LayoutParams(-1,Ui.dp(c,56));lp.bottomMargin=Ui.dp(c,8);addView(button,lp);}
 SettingsPage(Context c,String page,Runnable changed){
  super(c);this.c=c;this.changed=changed;setOrientation(VERTICAL);
  switch(page){
   case "App appearance":appAppearance();break;
   case "Panel style":panelStyle();break;
   case "Size and position":layout();break;
   case "Volume controls":controls();break;
   case "Feedback and motion":feedback();break;
  }
 }
 private void section(String title,String description){Ui.gap(this,18);addView(Ui.caption(c,title.toUpperCase(java.util.Locale.ROOT)));Ui.gap(this,8);if(!description.isEmpty()){addView(Ui.text(c,description,14,Ui.muted(c)));Ui.gap(this,12);}}
 private void appAppearance(){
  section("App theme","Changes these settings screens independently from the floating volume panel.");
  choice("Theme",Ui.APP_THEMES,Ui.appTheme(c),i->{MixerService.prefs(c).edit().putInt("app_theme",i).apply();changed.run();});
  addView(Ui.text(c,"Pure Black and Nothing keep a black AMOLED canvas. Nothing adds monospace details and red accents when wallpaper colors are off.",13,Ui.muted(c)));
  Switch monet=toggle("Wallpaper colors for the app","app_monet",true);monet.setEnabled(Build.VERSION.SDK_INT>=31);
  addView(Ui.text(c,"Uses the palette selected in Android Wallpaper & style on Android 12+. The panel has its own wallpaper-color switch.",12,Ui.muted(c)));
 }
 private void panelStyle(){
  section("Volume panel","Select a style below. The settings app keeps its own theme.");
  addView(new StylePicker(c,changed));
  Switch monet=toggle("Wallpaper colors for the panel","monet",true);monet.setEnabled(Build.VERSION.SDK_INT>=31);
  addView(Ui.text(c,"Uses your Android Wallpaper & style palette for slider fills, icons and surfaces. Available on Android 12+.",12,Ui.muted(c)));
  section("Panel surface","The collapsed panel has no outer card. Give expanded controls a soft background for readability.");
  toggle("Soft background when expanded","expanded_background",true);
  section("Blur around the panel","Optional blur inside the rounded slider panel only. The rest of the screen stays clear. Android 12+ and device support are required.");
  Switch blur=toggle("Blur panel","blur_panel",Ui.panelBlur(c));blur.setEnabled(Build.VERSION.SDK_INT>=31);
  Switch expandedBlur=toggle("Blur extended panel","blur_extended_panel",Ui.extendedBlur(c));expandedBlur.setEnabled(Build.VERSION.SDK_INT>=31);
  addView(Ui.text(c,"Blur width changes only the left and right edges. Minimum width follows the visible sliders and icon faces, without the empty layout gutters; extra width adds space on each side. Height and controls stay the same. Strength controls softness.",12,Ui.muted(c)));
  range("Panel blur width","blur_panel_width",Ui.savedBlurWidth(c,false),0,16," dp extra");
  range("Panel blur strength","blur_panel_radius",Ui.blurRadius(c,false),0,80," dp");
  range("Extended panel blur width","blur_extended_width",Ui.savedBlurWidth(c,true),0,16," dp extra");
  range("Extended panel blur strength","blur_extended_radius",Ui.blurRadius(c,true),0,80," dp");
  toggle("Animate blur","blur_animation",true);
  section("Preview and reset","Preview either panel without changing the saved blur switches.");
  blurAction("Preview compact panel",()->previewBlur(false,false));
  blurAction("Preview extended panel",()->previewBlur(true,false));
  blurAction("Reset all blur settings",()->{BlurSettings.reset(MixerService.prefs(c));if(MixerService.instance!=null)MixerService.instance.hide();changed.run();});
  blurStatus=Ui.text(c,"",12,Ui.muted(c));addView(blurStatus);refreshBlurStatus();
 }
 private void layout(){
  section("Direction","Use horizontal sliders or a compact vertical rail.");
  choice("Slider direction",new String[]{"Horizontal","Vertical"},Ui.vertical(c)?1:0,i->{MixerService.prefs(c).edit().putBoolean("vertical_sliders",i==1).apply();changed.run();});
  section("Size","Width and vertical slider height can be adjusted separately.");
  choice("Panel width",new String[]{"Compact","Balanced","Large"},PanelOptions.size(c),i->{MixerService.prefs(c).edit().putInt("panel_size",i).apply();changed.run();});
  range("Vertical slider height","vertical_length_dp",PanelOptions.length(c),96,320," dp");
  section("Position","");
  choice("Screen edge",new String[]{"Right","Left"},PanelOptions.left(c)?1:0,i->{MixerService.prefs(c).edit().putBoolean("panel_left",i==1).apply();changed.run();});
  range("Height on screen","panel_y",PanelOptions.percent(c),0,100,"%");
  range("Distance from edge","panel_inset",PanelOptions.inset(c),0,64," dp");
 }
 private void controls(){
  section("Main volume control","This single slider appears before expanding and responds to your volume buttons. It stays first.");
  choice("Main control",PanelOptions.LABELS,PanelOptions.index(c),i->{MixerService.prefs(c).edit().putInt("main_stream",i).apply();changed.run();});
  addView(Ui.text(c,"During a cellular or VoIP call, Call appears automatically as the main slider. Your selected main control returns after the call.",13,Ui.muted(c)));
  toggle("Custom slider positions","custom_slider_positions",false);
  if(MixerService.prefs(c).getBoolean("custom_slider_positions",false))range("Total slider positions","slider_positions",VolumePositions.selected(c),2,101," positions");
  addView(Ui.text(c,"The count includes the minimum and maximum. App sliders use the chosen count. System sliders use up to the phone's real levels, and volume buttons follow that grid. Turn this off for normal Android levels.",12,Ui.muted(c)));
  section("Extra system controls","Choose what appears when expanded. Some phones link ring and notification volume.");
  for(int i=0;i<PanelOptions.STREAMS.length;i++){
   final int stream=PanelOptions.STREAMS[i];boolean main=stream==PanelOptions.main(c);
   CheckBox check=new CheckBox(c);check.setText(PanelOptions.LABELS[i]+(main?" (main)":""));check.setTextColor(Ui.text(c));check.setChecked(PanelOptions.visible(c,stream));check.setEnabled(!main);
   check.setButtonTintList(android.content.res.ColorStateList.valueOf(Ui.accent(c)));
   check.setOnCheckedChangeListener((b,value)->{MixerService.prefs(c).edit().putBoolean("stream_visible_"+stream,value).apply();Haptics.tap(c);changed.run();});addView(check);
  }
  section("Automatic app control","One playing app uses your Active audio app position. When several apps play, they all appear immediately after the main slider. Only the most recent paused app is kept; no app-by-app setup is needed.");
  toggle("Per-app volume","per_app_volume",true);
  addView(Ui.text(c,"Optional. Requires Shizuku or Sui when enabled. Turn it off to restore app volume and use only the system sliders. Saved app levels are kept for next time.",13,Ui.muted(c)));
  addView(new PanelOrderEditor(c,changed));
  choice("Recent app position",new String[]{"Default","First (after main)"},MixerService.prefs(c).getBoolean("recent_first",false)?1:0,i->{MixerService.prefs(c).edit().putBoolean("recent_first",i==1).apply();changed.run();});
 }
 private void feedback(){
  section("Haptic feedback","Follows your phone's touch-vibration setting.");
  toggle("Haptic feedback","haptics_enabled",MixerService.prefs(c).getInt("haptics",1)>0);
  choice("Haptic intensity",new String[]{"Light","Medium","Strong"},Haptics.choice(MixerService.prefs(c).getInt("haptics",1)),i->{MixerService.prefs(c).edit().putInt("haptics",Haptics.strength(i)).apply();Haptics.tap(c);});
  section("Motion","Subtle opening and expansion animation. Android's Remove animations setting is always respected.");
  toggle("Light animations","animations",true);
 }
 private Switch toggle(String name,String key,boolean fallback){
  Switch s=new Switch(c);s.setText(name);s.setTextColor(Ui.text(c));s.setTextSize(16);s.setMinHeight(Ui.dp(c,56));s.setChecked(MixerService.prefs(c).getBoolean(key,fallback));
  s.setThumbTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{Ui.accent(c),Ui.muted(c)}));
  s.setOnCheckedChangeListener((b,value)->{SharedPreferences.Editor edit=MixerService.prefs(c).edit().putBoolean(key,value);if(key.equals("haptics_enabled")&&value&&MixerService.prefs(c).getInt("haptics",1)==0)edit.putInt("haptics",1);edit.apply();if(value)Haptics.tap(c);if(key.equals("blur_panel")||key.equals("blur_extended_panel")||key.equals("blur_animation")||key.equals("expanded_background")){if(key.equals("blur_panel")||key.equals("blur_extended_panel"))previewEffects(key.equals("blur_extended_panel"));else previewEffects();if(MixerService.instance!=null)MixerService.instance.rebuildPanel();}else changed.run();});addView(s);return s;
 }
 private void choice(String label,String[] names,int selected,IntConsumer consumer){
  addView(Ui.text(c,label,14,Ui.text(c)));Spinner s=new Spinner(c);
  ArrayAdapter<String> adapter=new ArrayAdapter<String>(c,android.R.layout.simple_spinner_item,names){
   @Override public View getView(int p,View v,ViewGroup parent){TextView t=(TextView)super.getView(p,v,parent);t.setTextColor(Ui.text(c));return t;}
   @Override public View getDropDownView(int p,View v,ViewGroup parent){TextView t=(TextView)super.getDropDownView(p,v,parent);t.setTextColor(Ui.text(c));t.setBackgroundColor(Ui.card(c));t.setPadding(Ui.dp(c,20),Ui.dp(c,16),Ui.dp(c,20),Ui.dp(c,16));return t;}
  };
  adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(adapter);int safe=Math.max(0,Math.min(names.length-1,selected));s.setSelection(safe);s.setContentDescription(label);
  s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){int last=safe;public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int n,long id){if(n==last)return;last=n;consumer.accept(n);}});
  addView(s,new LayoutParams(-1,Ui.dp(c,52)));Ui.gap(this,8);
 }
 private void range(String name,String key,int selected,int min,int max,String unit){
  TextView label=Ui.text(c,name+": "+selected+unit,14,Ui.text(c));addView(label);SeekBar slider=new SeekBar(c);slider.setMax(max-min);slider.setProgress(Math.max(0,Math.min(max-min,selected-min)));slider.setContentDescription(name);
  slider.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.accent(c)));slider.setThumbTintList(android.content.res.ColorStateList.valueOf(Ui.accent(c)));
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar b,int n,boolean user){label.setText(name+": "+(n+min)+unit);if(user){MixerService.prefs(c).edit().putInt(key,n+min).apply();if(BlurOptions.control(key)){previewBlur(BlurOptions.extendedControl(key),true);}else if(MixerService.instance!=null)MixerService.instance.keepPreview();}}
   public void onStartTrackingTouch(SeekBar b){if(BlurOptions.control(key))previewBlur(BlurOptions.extendedControl(key),true);}
   public void onStopTrackingTouch(SeekBar b){Haptics.tap(c);if(BlurOptions.control(key)){previewBlur(BlurOptions.extendedControl(key),false);return;}changed.run();}
  });addView(slider,new LayoutParams(-1,Ui.dp(c,48)));Ui.gap(this,12);
 }
}
