package app.volumestyles;
import android.content.Context;
import android.media.AudioManager;
import android.view.*;
import android.widget.*;
import java.util.*;
final class PanelView extends LinearLayout {
 private final Context c; private final boolean floating,vertical;
 private final LinearLayout apps;private final TextView state,masterValue;
 private final StyleSlider master;
 private final Map<Integer,StyleSlider> sliders=new HashMap<>();
 private final Map<Integer,TextView> values=new HashMap<>();
 private String signature="";private boolean dragging;private final AudioManager audio;
 public PanelView(Context c){this(c,false);}
 PanelView(Context c,boolean floating){
  super(c);this.c=c;this.floating=floating;vertical=Ui.vertical(c);audio=c.getSystemService(AudioManager.class);
  setOrientation(VERTICAL);int p=Ui.dp(c,20);setPadding(p,p,p,p);setBackground(Ui.shape(c,Ui.card(c),Ui.style(c)==6?32:28));setElevation(Ui.dp(c,floating?14:0));
  LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);
  header.addView(Ui.text(c,floating?"Volume":"Sound mixer",23,Ui.text(c)),new LayoutParams(0,-2,1));
  TextView end=Ui.text(c,floating?"Close":"LIVE",12,Ui.accent(c));
  if(floating){end.setPadding(12,16,12,16);end.setOnClickListener(v->{if(MixerService.instance!=null)MixerService.instance.hide();});}
  header.addView(end);addView(header);Ui.gap(this,8);addView(Ui.caption(c,Ui.STYLES[Ui.style(c)].toUpperCase(Locale.ROOT)));Ui.gap(this,18);
  state=Ui.text(c,"",13,Ui.muted(c));addView(state);Ui.gap(this,14);
  masterValue=Ui.text(c,"",13,Ui.accent(c));master=new StyleSlider(c,vertical);master.max(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));master.setContentDescription("System media volume");
  master.listener(new StyleSlider.Listener(){
   public void changed(int n,boolean user){masterValue.setText(n+" / "+master.max());if(user){audio.setStreamVolume(AudioManager.STREAM_MUSIC,n,0);extend();}}
   public void tracking(boolean active){dragging=active;extend();}
  });
  apps=new LinearLayout(c);apps.setOrientation(vertical?HORIZONTAL:VERTICAL);
  if(vertical){HorizontalScrollView scroll=new HorizontalScrollView(c);scroll.setHorizontalScrollBarEnabled(false);scroll.addView(apps,new HorizontalScrollView.LayoutParams(-2,-2));addView(scroll,new LayoutParams(-1,-2));}
  else{
   LinearLayout label=new LinearLayout(c);label.addView(Ui.text(c,"Media",15,Ui.text(c)),new LayoutParams(0,-2,1));label.addView(masterValue);addView(label);
   addView(master,new LayoutParams(-1,Ui.dp(c,60)));Ui.gap(this,12);addView(Ui.caption(c,"AUDIO APPS"));Ui.gap(this,12);
   if(floating){ScrollView scroll=new ScrollView(c);scroll.addView(apps);int available=c.getResources().getDisplayMetrics().heightPixels-Ui.dp(c,370);addView(scroll,new LayoutParams(-1,Math.min(Ui.dp(c,270),Math.max(Ui.dp(c,80),available))));}else addView(apps);
  }update();
 }
 private LinearLayout column(String name,TextView value,View icon,StyleSlider slider){
  LinearLayout col=Ui.column(c);col.setGravity(Gravity.CENTER_HORIZONTAL);
  LayoutParams lp=new LayoutParams(Ui.dp(c,82),-2);lp.setMarginEnd(Ui.dp(c,8));col.setLayoutParams(lp);
  TextView title=Ui.text(c,name,12,Ui.text(c));title.setGravity(Gravity.CENTER);title.setMaxLines(2);col.addView(title,new LayoutParams(-1,Ui.dp(c,36)));
  col.addView(slider,new LayoutParams(Ui.dp(c,64),Ui.dp(c,190)));
  if(icon!=null){col.addView(icon,new LayoutParams(Ui.dp(c,26),Ui.dp(c,26)));Ui.gap(col,6);}
  value.setGravity(Gravity.CENTER);col.addView(value);return col;
 }
 @Override public boolean dispatchTouchEvent(MotionEvent e){if(floating){if(e.getAction()==MotionEvent.ACTION_OUTSIDE){if(MixerService.instance!=null)MixerService.instance.hide();return true;}extend();}return super.dispatchTouchEvent(e);}
 private void extend(){if(MixerService.instance!=null)MixerService.instance.extend();}
 void update(){
  if(!dragging){int n=audio.getStreamVolume(AudioManager.STREAM_MUSIC);master.progress(n);masterValue.setText(n+" / "+master.max());}
  MixerService service=MixerService.instance;
  List<MixerService.AppRow> rows=service==null||!service.ready?Collections.emptyList():service.rows;
  boolean muted=audio.getStreamVolume(AudioManager.STREAM_MUSIC)==0;
  state.setText(service==null?"Enable the mixer to detect audio apps.":!service.ready?service.status:muted?"Media muted. Your app sliders stay available.":rows.isEmpty()?"Play media in any app. It appears automatically.":rows.size()+" audio app"+(rows.size()==1?"":"s")+" Â· muted apps stay visible");
  StringBuilder key=new StringBuilder("rows:");
  for(MixerService.AppRow r:rows)key.append(r.uid).append(':').append(r.controllable).append(':').append(r.errors).append(':').append(r.retained).append(';');
  if(!key.toString().equals(signature)){
   if(dragging)return;signature=key.toString();apps.removeAllViews();sliders.clear();values.clear();
   if(vertical){if(master.getParent() instanceof ViewGroup)((ViewGroup)master.getParent()).removeView(master);if(masterValue.getParent() instanceof ViewGroup)((ViewGroup)masterValue.getParent()).removeView(masterValue);apps.addView(column("Media",masterValue,null,master));}
   for(MixerService.AppRow r:rows)addApp(r);
  }
  if(service!=null&&!dragging)for(MixerService.AppRow r:rows){StyleSlider slider=sliders.get(r.uid);if(slider!=null){int n=service.level(r);slider.progress(n);values.get(r.uid).setText(n==0?"Muted":n+"%");}}
 }
 private void addApp(MixerService.AppRow row){
  TextView value=Ui.text(c,"",13,Ui.accent(c));ImageView icon=new ImageView(c);
  try{icon.setImageDrawable(c.getPackageManager().getApplicationIcon(row.packageName));}catch(Exception e){icon.setImageResource(R.drawable.ic_volume);}
  icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  StyleSlider slider=new StyleSlider(c,vertical);slider.max(100);slider.setContentDescription(row.label+" volume");slider.setEnabled(row.retained||(row.controllable>0&&row.errors==0));
  values.put(row.uid,value);sliders.put(row.uid,slider);
  slider.listener(new StyleSlider.Listener(){
   public void changed(int n,boolean user){value.setText(n==0?"Muted":n+"%");if(user&&MixerService.instance!=null){MixerService.instance.setLevel(row,n);extend();}}
   public void tracking(boolean active){dragging=active;extend();}
  });
  int n=MixerService.instance==null?100:MixerService.instance.level(row);slider.progress(n);value.setText(n==0?"Muted":n+"%");
  if(vertical){LinearLayout col=column(row.label,value,icon,slider);if(row.retained)col.addView(Ui.text(c,"Saved",10,Ui.muted(c)));if(row.errors>0||(!row.retained&&row.controllable==0))col.addView(Ui.text(c,"Unavailable",10,Ui.muted(c)));apps.addView(col);}
  else{
   LinearLayout item=Ui.column(c),head=new LinearLayout(c);head.setGravity(Gravity.CENTER_VERTICAL);
   LayoutParams ip=new LayoutParams(Ui.dp(c,28),Ui.dp(c,28));ip.setMarginEnd(Ui.dp(c,12));head.addView(icon,ip);
   TextView name=Ui.text(c,row.label,15,Ui.text(c));name.setMaxLines(2);head.addView(name,new LayoutParams(0,-2,1));head.addView(value);item.addView(head);item.addView(slider,new LayoutParams(-1,Ui.dp(c,60)));
   if(row.retained)item.addView(Ui.text(c,"Saved level Â· applies when playback is available",12,Ui.muted(c)));
   else if(row.errors>0||row.controllable<row.players)item.addView(Ui.text(c,"Some audio players cannot be controlled",12,Ui.muted(c)));
   Ui.gap(item,14);apps.addView(item);
  }
 }
}