package app.volumestyles;
import android.content.Context;
import android.media.AudioManager;
import android.graphics.Rect;
import android.view.*;
import android.widget.*;
import java.util.*;
final class PanelView extends LinearLayout {
 private final Context c;
 private final boolean floating,vertical;
 private boolean expanded,dragging;
 private LinearLayout apps;
 private TextView state;
 private PanelActionButton compactMode;
 private final List<PanelActionButton> modeButtons=new ArrayList<>();
 private final Map<Integer,StyleSlider> streamSliders=new HashMap<>();
 private final Map<Integer,TextView> streamValues=new HashMap<>();
 private final Map<Integer,VolumePositions.Range> streamRanges=new HashMap<>();
 private final Map<Integer,StyleSlider> appSliders=new HashMap<>();
 private final Map<Integer,TextView> appValues=new HashMap<>();
 private String signature="";
 private int displayedMain=-1,renderedPalette;
 public PanelView(Context c){this(c,false);}
 PanelView(Context c,boolean floating){this(Ui.panel(c),floating,true);}
 private PanelView(Context c,boolean floating,boolean scoped){
  super(c);this.c=c;this.floating=floating;this.vertical=Ui.vertical(c);expanded=!floating;
  setOrientation(VERTICAL);setElevation(0);render();
 }
 boolean expanded(){return expanded;}
 Rect blurBounds(){Rect out=new Rect(getWidth(),0,0,getHeight());collectBlurBounds(this,out);if(out.left>=out.right)out.set(0,0,getWidth(),getHeight());else{int border=Ui.dp(c,2);out.left=Math.max(0,out.left-border);out.right=Math.min(getWidth(),out.right+border);}if(getParent() instanceof ViewGroup)((ViewGroup)getParent()).offsetDescendantRectToMyCoords(this,out);return out;}
 private void collectBlurBounds(View view,Rect out){
  if(view.getVisibility()!=VISIBLE)return;
  if(view instanceof StyleSlider||view instanceof PanelActionButton||view instanceof ImageView){Rect visible=new Rect();if(view.getLocalVisibleRect(visible)){int inset=view instanceof StyleSlider?((StyleSlider)view).blurInset():view instanceof PanelActionButton?((PanelActionButton)view).blurInset():0;visible.left=Math.max(visible.left,inset);visible.right=Math.min(visible.right,view.getWidth()-inset);if(visible.left<visible.right){offsetDescendantRectToMyCoords(view,visible);out.left=Math.min(out.left,visible.left);out.right=Math.max(out.right,visible.right);}}}
  if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)collectBlurBounds(group.getChildAt(i),out);}
 }
 void reload(){if(!dragging)render();}
 private void extend(){if(MixerService.instance!=null)MixerService.instance.extend();}
 void previewExpanded(boolean value){if(expanded!=value){expanded=value;render();}}
 void refreshSurface(){boolean localBlur=floating&&Ui.blurRequested(c,expanded)&&Ui.blurRadius(c,expanded)>0;setBackground(!localBlur&&(!floating||(expanded&&MixerService.prefs(c).getBoolean("expanded_background",true)))?Ui.panelBackground(c):null);}
 private void render(){
  renderedPalette=Ui.panelPalette(c);
  removeAllViews();streamSliders.clear();streamValues.clear();streamRanges.clear();appSliders.clear();appValues.clear();modeButtons.clear();compactMode=null;signature="";
  int p=Ui.dp(c,expanded?10:4);setPadding(p,p,p,p);refreshSurface();
  int main=PanelOptions.effectiveMain(c);displayedMain=main;
  if(expanded){
   LinearLayout top=new LinearLayout(c);top.setGravity(Gravity.CENTER_VERTICAL);
   top.addView(Ui.text(c,floating?"Volume":"Sound mixer",20,Ui.text(c)),new LayoutParams(0,-2,1));
   if(!floating)addView(top);
   LinearLayout modes=new LinearLayout(c);
   String[] names={"Sound","Vibrate","Silent"};
   int[] values={AudioManager.RINGER_MODE_NORMAL,AudioManager.RINGER_MODE_VIBRATE,AudioManager.RINGER_MODE_SILENT};
   for(int i=0;i<3;i++){final int selected=values[i];PanelActionButton b=new PanelActionButton(c,i,names[i],()->{SystemSound.mode(c,selected);update();extend();});b.setContentDescription("Set "+names[i]+" mode");modeButtons.add(b);LayoutParams mp=new LayoutParams(vertical?Ui.dp(c,PanelOptions.columnWidth(true)):0,Ui.dp(c,65),vertical?0:1);if(vertical)mp.setMarginEnd(Ui.dp(c,6));modes.addView(b,mp);}
   addView(modes);Ui.gap(this,8);
  }else if(!vertical){
   LinearLayout top=new LinearLayout(c);top.setGravity(Gravity.CENTER_VERTICAL);
   top.addView(Ui.text(c,PanelOptions.label(main),14,Ui.text(c)),new LayoutParams(0,-2,1));
   PanelActionButton sound=new PanelActionButton(c,currentMode(),"",()->{SystemSound.cycle(c);update();extend();});
   compactMode=sound;
   sound.setContentDescription("Sound mode: "+SystemSound.mode(c)+". Tap to cycle Sound, Vibrate and Silent.");
   top.addView(sound,new LayoutParams(Ui.dp(c,Ui.style(c)==9?56:48),Ui.dp(c,48)));
   addView(top);
  }else{
   PanelActionButton sound=new PanelActionButton(c,currentMode(),"",()->{SystemSound.cycle(c);update();extend();});
   compactMode=sound;
   sound.setContentDescription("Sound mode: "+SystemSound.mode(c)+". Tap to cycle.");
   addView(sound,new LayoutParams(Ui.dp(c,PanelOptions.columnWidth(c,false)),Ui.dp(c,48)));
  }
  apps=Ui.column(c);apps.setOrientation(vertical?HORIZONTAL:VERTICAL);
  LinearLayout body=Ui.column(c);
  if(vertical){
   LinearLayout rail=new LinearLayout(c);rail.setGravity(Gravity.TOP);rail.addView(system(main));if(expanded){

    rail.addView(apps);
   }
   HorizontalScrollView scroll=new HorizontalScrollView(c);scroll.setHorizontalScrollBarEnabled(false);scroll.addView(rail,new HorizontalScrollView.LayoutParams(-2,-2));body.addView(scroll,new LayoutParams(-1,-2));
   
  }else{
   body.addView(system(main));
   if(expanded){
    LinearLayout contents=Ui.column(c);

    contents.addView(apps);
    if(floating){
     ScrollView scroll=new ScrollView(c);scroll.addView(contents);
     int maxHeight=PanelViewport.read(c).height()-Ui.dp(c,254);
     body.addView(scroll,new LayoutParams(-1,Math.min(Ui.dp(c,176),Math.max(Ui.dp(c,48),maxHeight))));
    }else body.addView(contents);
   }
  }
  addView(body);
  state=Ui.text(c,"",12,Ui.muted(c));if(expanded){Ui.gap(this,6);if(floating)addView(new PanelFooter(c,state,toggle(),PanelOptions.left(c)),new LayoutParams(-1,-2));else addView(state);}
  if(floating&&!expanded){
   int width=vertical?PanelOptions.columnWidth(c,expanded):Ui.style(c)==9?56:48;
   addView(new SliderFooter(c,toggle(),streamSliders.get(main),width),new LayoutParams(-1,Ui.dp(c,48)));
  }
  update();
 }
 private int currentMode(){String value=SystemSound.mode(c);return value.equals("Vibrate")?1:value.equals("Silent")?2:0;}
 private PanelActionButton toggle(){
  PanelActionButton b=new PanelActionButton(c,PanelActionButton.arrow(true,expanded,PanelOptions.left(c)),"",()->{if(dragging)return;expanded=!expanded;render();if(MixerService.instance!=null)MixerService.instance.resizePanel();Motion.enter(this);});
  b.setContentDescription(expanded?"Collapse volume panel":"Expand volume panel");return b;
 }
 private LinearLayout system(int stream){
  AudioManager audio=c.getSystemService(AudioManager.class);
  VolumePositions.Range range=new VolumePositions.Range(SystemSound.minimum(audio,stream),audio.getStreamMaxVolume(stream),VolumePositions.selected(c));streamRanges.put(stream,range);
  StyleSlider slider=new StyleSlider(c,vertical);slider.stream(stream);slider.zeroMutes(range.min==0);slider.max(Math.max(1,range.count-1));slider.setEnabled(!audio.isVolumeFixed()&&range.count>1);
  String name="Media";for(int i=0;i<PanelOptions.STREAMS.length;i++)if(PanelOptions.STREAMS[i]==stream)name=PanelOptions.LABELS[i];
  slider.setContentDescription(name+" volume");TextView value=Ui.text(c,"",12,Ui.accent(c));
  streamSliders.put(stream,slider);streamValues.put(stream,value);
  slider.listener(new StyleSlider.Listener(){
   public void changed(int n,boolean user){int level=range.level(n);value.setText(level+" / "+range.max);if(user){SystemSound.set(c,stream,level);extend();}}
   public void tracking(boolean active){dragging=active;extend();}
  });
  return control(name,slider,value,null);
 }
 private LinearLayout control(String name,StyleSlider slider,TextView value,View icon){
  LinearLayout item=Ui.column(c);
  if(vertical){
   item.setGravity(Gravity.CENTER_HORIZONTAL);
   int column=PanelOptions.columnWidth(c,expanded);
   LayoutParams lp=new LayoutParams(Ui.dp(c,column),-2);if(expanded)lp.setMarginEnd(Ui.dp(c,6));item.setLayoutParams(lp);
   TextView title=Ui.text(c,name,12,Ui.text(c));title.setGravity(Gravity.CENTER);title.setMaxLines(2);
   item.addView(title,new LayoutParams(-1,Ui.dp(c,26)));
   int height=floating?PanelOptions.adaptiveLength(c,expanded):PanelOptions.length(c);
   item.addView(slider,new LayoutParams(Ui.dp(c,Math.min(64,column)),Ui.dp(c,height)));
   FrameLayout iconSlot=new FrameLayout(c);if(icon!=null){FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(Ui.dp(c,20),Ui.dp(c,20),Gravity.CENTER);iconSlot.addView(icon,ip);}
   item.addView(iconSlot,new LayoutParams(-1,Ui.dp(c,24)));
   value.setGravity(Gravity.CENTER);item.addView(value);
  }else{
   LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);
   if(icon!=null){LayoutParams ip=new LayoutParams(Ui.dp(c,24),Ui.dp(c,24));ip.setMarginEnd(Ui.dp(c,10));row.addView(icon,ip);}
   TextView title=Ui.text(c,name,14,Ui.text(c));title.setMaxLines(2);row.addView(title,new LayoutParams(0,-2,1));row.addView(value);item.addView(row);
   item.addView(slider,new LayoutParams(-1,Ui.dp(c,Ui.style(c)==9?66:56)));if(expanded)Ui.gap(item,6);
  }
  return item;
 }
 @Override public boolean dispatchTouchEvent(MotionEvent e){if(floating){if(e.getAction()==MotionEvent.ACTION_OUTSIDE){if(MixerService.instance!=null)MixerService.instance.hide();return true;}extend();}return super.dispatchTouchEvent(e);}
 void update(){
  if(apps==null)return;
  if(!dragging&&(displayedMain!=PanelOptions.effectiveMain(c)||renderedPalette!=Ui.panelPalette(c))){render();if(floating&&MixerService.instance!=null)MixerService.instance.resizePanel();return;}
  if(!dragging)for(Map.Entry<Integer,StyleSlider> e:streamSliders.entrySet()){
   int n=SystemSound.level(c,e.getKey());VolumePositions.Range range=streamRanges.get(e.getKey());e.getValue().progress(range.position(n));streamValues.get(e.getKey()).setText(n+" / "+range.max);
  }
  if(compactMode!=null)compactMode.icon(currentMode(),"Sound mode: "+SystemSound.mode(c)+". Tap to cycle.");
  for(int i=0;i<modeButtons.size();i++)modeButtons.get(i).selected(i==currentMode());
  if(!expanded)return;
  MixerService service=MixerService.instance;
  List<MixerService.AppRow> rows=!PerAppVolume.enabled(c)||service==null||!service.ready?Collections.emptyList():service.rows;
  state.setText(!PerAppVolume.enabled(c)?"Per-app volume is off.":service==null?"Enable the mixer to detect audio apps.":!service.ready?service.status:rows.isEmpty()?"Play media to detect apps.":"All playing apps and one recent app.");
  int main=displayedMain;
  List<String> candidates=new ArrayList<>();Map<String,MixerService.AppRow> appRows=new HashMap<>();
  for(int stream:PanelOptions.STREAMS)if(stream!=main&&PanelOptions.visible(c,stream))candidates.add("s:"+stream);
  for(MixerService.AppRow r:rows){String token="a:"+r.packageName;candidates.add(token);appRows.put(token,r);}
  List<String> order=PanelOrder.resolve(MixerService.prefs(c).getString("panel_order",""),candidates,service==null?Collections.emptyList():service.activeTokens);
  order=PanelOrder.recentFirst(order,service==null?Collections.emptyList():service.activeTokens,MixerService.prefs(c).getBoolean("recent_first",false));
  StringBuilder key=new StringBuilder(String.join(",",order));
  for(MixerService.AppRow r:rows)key.append(r.uid).append(':').append(r.controllable).append(':').append(r.errors).append(':').append(r.retained).append(';');
  if(!signature.equals(key.toString())&&!dragging){
   signature=key.toString();apps.removeAllViews();appSliders.clear();appValues.clear();
   streamSliders.keySet().removeIf(stream->stream!=main);streamValues.keySet().removeIf(stream->stream!=main);
   streamRanges.keySet().removeIf(stream->stream!=main);
   for(String token:order){
    if(token.startsWith("s:"))apps.addView(system(Integer.parseInt(token.substring(2))));
    else if(appRows.containsKey(token))addApp(appRows.get(token));
   }
   for(Map.Entry<Integer,StyleSlider> e:streamSliders.entrySet()){
    int n=SystemSound.level(c,e.getKey());VolumePositions.Range range=streamRanges.get(e.getKey());e.getValue().progress(range.position(n));streamValues.get(e.getKey()).setText(n+" / "+range.max);
   }
  }
  if(service!=null&&!dragging)for(MixerService.AppRow r:rows){StyleSlider s=appSliders.get(r.uid);if(s!=null){int n=service.level(r);VolumePositions.Range range=new VolumePositions.Range(0,100,VolumePositions.selected(c));s.progress(range.position(n));appValues.get(r.uid).setText(n==0?"Muted":n+"%");}}
 }
 private void addApp(MixerService.AppRow row){
  VolumePositions.Range range=new VolumePositions.Range(0,100,VolumePositions.selected(c));
  StyleSlider s=new StyleSlider(c,vertical);s.max(range.count-1);s.setEnabled(row.retained||row.controllable>0&&row.errors==0);s.setContentDescription(row.label+" app volume");
  TextView value=Ui.text(c,"",12,Ui.accent(c));appSliders.put(row.uid,s);appValues.put(row.uid,value);
  s.listener(new StyleSlider.Listener(){
   public void changed(int n,boolean user){int level=range.level(n);value.setText(level==0?"Muted":level+"%");if(user&&MixerService.instance!=null){MixerService.instance.setLevel(row,level);extend();}}
   public void tracking(boolean active){dragging=active;extend();}
  });
  ImageView icon=new ImageView(c);icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  try{icon.setImageDrawable(c.getPackageManager().getApplicationIcon(row.packageName));}catch(Exception e){icon.setImageResource(R.drawable.ic_volume);}
  LinearLayout item=control(row.label,s,value,icon);
  if(!row.playing)item.addView(Ui.text(c,vertical?"Recent":"Recent - saved volume",11,Ui.muted(c)));
  else if(row.errors>0)item.addView(Ui.text(c,"Unavailable",11,Ui.muted(c)));
  apps.addView(item);
 }
}
