package app.volumestyles;
import android.content.*;
import android.view.*;
import android.widget.*;
final class CustomizationView extends LinearLayout {
 private final Context c;
 CustomizationView(Context c,Runnable redraw){
  super(c);this.c=c;setOrientation(VERTICAL);int p=Ui.dp(c,18);setPadding(p,p,p,p);setBackground(Ui.shape(c,Ui.card(c),24));
  addView(Ui.text(c,"Panel size and position",19,Ui.text(c)));Ui.gap(this,12);
  choice("Panel width",new String[]{"Compact","Balanced","Large"},PanelOptions.size(c),i->{MixerService.prefs(c).edit().putInt("panel_size",i).apply();redraw.run();});
  addView(Ui.caption(c,"VERTICAL SLIDER HEIGHT"));
  TextView heightValue=Ui.text(c,PanelOptions.length(c)+" dp",13,Ui.text(c));addView(heightValue);
  SeekBar height=new SeekBar(c);height.setMax(224);height.setProgress(PanelOptions.length(c)-96);height.setContentDescription("Vertical slider height");
  height.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar bar,int value,boolean user){
    int dp=value+96;heightValue.setText(dp+" dp");
    if(user)MixerService.prefs(c).edit().putInt("vertical_length_dp",dp).apply();
   }
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){Haptics.tap(c);redraw.run();}
  });
  addView(height,new LayoutParams(-1,Ui.dp(c,48)));
  addView(Ui.text(c,"96-320 dp. Applies to vertical sliders independently from panel width.",12,Ui.muted(c)));Ui.gap(this,12);
  choice("Screen edge",new String[]{"Right","Left"},PanelOptions.left(c)?1:0,i->{MixerService.prefs(c).edit().putBoolean("panel_left",i==1).apply();resize();});
  range("Height on screen",PanelOptions.percent(c),100,value->{MixerService.prefs(c).edit().putInt("panel_y",value).apply();resize();},true);
  range("Distance from edge",PanelOptions.inset(c)-8,56,value->{MixerService.prefs(c).edit().putInt("panel_inset",value+8).apply();resize();},false);
  boolean enabled=MixerService.prefs(c).getBoolean("haptics_enabled",MixerService.prefs(c).getInt("haptics",1)>0);
  Switch haptics=new Switch(c);haptics.setText("Haptic feedback");haptics.setTextColor(Ui.text(c));haptics.setChecked(enabled);addView(haptics);
  Button strength=Ui.button(c,MixerService.prefs(c).getInt("haptics",1)==2?"Intensity: Strong":"Intensity: Light",()->{});
  strength.setEnabled(enabled);
  strength.setOnClickListener(v->{
   int level=MixerService.prefs(c).getInt("haptics",1)==2?1:2;
   MixerService.prefs(c).edit().putInt("haptics",level).apply();strength.setText(level==2?"Intensity: Strong":"Intensity: Light");Haptics.tap(c);
  });
  haptics.setOnCheckedChangeListener((button,value)->{
   android.content.SharedPreferences.Editor edit=MixerService.prefs(c).edit().putBoolean("haptics_enabled",value);
   if(value&&MixerService.prefs(c).getInt("haptics",1)==0)edit.putInt("haptics",1);
   edit.apply();strength.setEnabled(value);if(value)Haptics.tap(c);
  });
  addView(strength);
  addView(Ui.text(c,"Haptics follow your phone's touch-vibration setting.",12,Ui.muted(c)));Ui.gap(this,16);
  addView(Ui.text(c,"Expanded system sliders",17,Ui.text(c)));Ui.gap(this,8);
  addView(Ui.text(c,"Choose extra controls. The selected main slider always stays visible.",12,Ui.muted(c)));
  for(int i=0;i<PanelOptions.STREAMS.length;i++){
   final int stream=PanelOptions.STREAMS[i];boolean main=stream==PanelOptions.main(c);
   CheckBox check=new CheckBox(c);check.setText(PanelOptions.LABELS[i]+(main?" (main)":""));check.setTextColor(Ui.text(c));
   check.setChecked(PanelOptions.visible(c,stream));check.setEnabled(!main);
   check.setOnCheckedChangeListener((button,value)->{MixerService.prefs(c).edit().putBoolean("stream_visible_"+stream,value).apply();Haptics.tap(c);redraw.run();});
   addView(check);
  }
  Ui.gap(this,16);addView(new PanelOrderEditor(c,redraw));Ui.gap(this,12);
  addView(Ui.button(c,"Preview floating panel",()->{if(MixerService.instance!=null)MixerService.instance.show();else Toast.makeText(c,"Enable the mixer first",Toast.LENGTH_SHORT).show();}));
 }
 private void resize(){if(MixerService.instance!=null)MixerService.instance.resizePanel();}
 private void choice(String label,String[] names,int selected,java.util.function.IntConsumer consumer){
  addView(Ui.caption(c,label.toUpperCase(java.util.Locale.ROOT)));Spinner s=new Spinner(c);
  ArrayAdapter<String> adapter=new ArrayAdapter<String>(c,android.R.layout.simple_spinner_item,names){
   @Override public View getView(int p,View v,ViewGroup parent){TextView t=(TextView)super.getView(p,v,parent);t.setTextColor(Ui.text(c));return t;}
   @Override public View getDropDownView(int p,View v,ViewGroup parent){TextView t=(TextView)super.getDropDownView(p,v,parent);t.setTextColor(Ui.text(c));t.setBackgroundColor(Ui.card(c));t.setPadding(20,20,20,20);return t;}
  };
  adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(adapter);int safe=Math.max(0,Math.min(names.length-1,selected));s.setSelection(safe);s.setContentDescription(label);
  s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){int last=safe;public void onNothingSelected(AdapterView<?> parent){}public void onItemSelected(AdapterView<?> parent,View v,int p,long id){if(p==last)return;last=p;consumer.accept(p);}});
  addView(s,new LayoutParams(-1,Ui.dp(c,48)));Ui.gap(this,8);
 }
 private void range(String name,int selected,int max,java.util.function.IntConsumer consumer,boolean percent){
  TextView label=Ui.text(c,"",13,Ui.text(c));addView(label);SeekBar b=new SeekBar(c);b.setMax(max);b.setContentDescription(name);
  b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar bar,int value,boolean user){label.setText(name+": "+(percent?value+"%":(value+8)+" dp"));if(user)consumer.accept(value);}
   public void onStartTrackingTouch(SeekBar bar){}public void onStopTrackingTouch(SeekBar bar){Haptics.tap(c);}
  });
  b.setProgress(selected);label.setText(name+": "+(percent?selected+"%":(selected+8)+" dp"));addView(b,new LayoutParams(-1,Ui.dp(c,48)));
 }
}