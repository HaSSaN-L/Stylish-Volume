package app.volumestyles;
import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.*;
final class PanelOrderEditor extends LinearLayout {
 private final Context c;private final Runnable redraw;
 private String lastSnapshot="";
 private final android.os.Handler updater=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){if(getWindowVisibility()==VISIBLE){refresh();updater.postDelayed(this,700);}}};
 PanelOrderEditor(Context c,Runnable redraw){super(c);this.c=c;this.redraw=redraw;setOrientation(VERTICAL);refresh();}
 void refresh(){
  StringBuilder snapshot=new StringBuilder(MixerService.prefs(c).getString("panel_order","")).append(":").append(PanelOptions.main(c));
  for(int stream:PanelOptions.STREAMS)snapshot.append(":").append(PanelOptions.visible(c,stream));
  MixerService service=MixerService.instance;
  if(service!=null)for(MixerService.AppRow row:service.rows)snapshot.append(":").append(row.packageName).append(":").append(row.label);
  String next=snapshot.toString();if(!next.equals(lastSnapshot)){lastSnapshot=next;render();}
 }
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();updater.removeCallbacks(tick);updater.post(tick);}
 @Override protected void onDetachedFromWindow(){updater.removeCallbacks(tick);super.onDetachedFromWindow();}
 @Override protected void onWindowVisibilityChanged(int visibility){
  super.onWindowVisibilityChanged(visibility);if(updater==null||tick==null)return;
  updater.removeCallbacks(tick);if(visibility==VISIBLE)updater.post(tick);
 }
 private void render(){
  removeAllViews();
  addView(Ui.text(c,"Panel order",17,Ui.text(c)));
  addView(Ui.text(c,"The main control is pinned first. Use the arrows to arrange the remaining controls. The Active audio app slot follows whichever app starts playing, including Facebook or YouTube.",12,Ui.muted(c)));Ui.gap(this,10);
  List<String> candidates=new ArrayList<>();Map<String,String> labels=new HashMap<>();candidates.add(PanelOrder.ACTIVE);labels.put(PanelOrder.ACTIVE,"Active audio app");
  for(int i=0;i<PanelOptions.STREAMS.length;i++){
   int stream=PanelOptions.STREAMS[i];
   if(stream==PanelOptions.main(c)||!PanelOptions.visible(c,stream))continue;
   String token="s:"+stream;candidates.add(token);labels.put(token,PanelOptions.LABELS[i]);
  }
  MixerService service=MixerService.instance;
  String saved=PanelOrder.withActiveSlot(MixerService.prefs(c).getString("panel_order",""));
  List<String> order=PanelOrder.ordered(saved,candidates);
  for(int i=0;i<order.size();i++){
   String token=order.get(i),name=labels.get(token);LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);
   TextView title=Ui.text(c,name,14,Ui.text(c));title.setMaxLines(2);row.addView(title,new LayoutParams(0,-2,1));
   row.addView(move(name,token,-1,i>0,candidates),new LayoutParams(Ui.dp(c,48),Ui.dp(c,48)));
   row.addView(move(name,token,1,i<order.size()-1,candidates),new LayoutParams(Ui.dp(c,48),Ui.dp(c,48)));addView(row);
  }
 }
 private Button move(String name,String token,int direction,boolean enabled,List<String> candidates){
  Button b=Ui.button(c,direction<0?"\u2191":"\u2193",()->{
   String old=PanelOrder.withActiveSlot(MixerService.prefs(c).getString("panel_order",""));
   MixerService.prefs(c).edit().putString("panel_order",PanelOrder.moved(old,candidates,token,direction)).apply();
   Haptics.tap(c);refresh();announceForAccessibility(name+(direction<0?" moved up":" moved down"));redraw.run();
  });
  b.setEnabled(enabled);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(0,0,0,0);
  b.setContentDescription("Move "+name+(direction<0?" up":" down"));return b;
 }
}
