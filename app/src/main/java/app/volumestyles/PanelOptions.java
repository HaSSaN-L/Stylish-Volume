package app.volumestyles;
import android.content.Context;
import android.media.AudioManager;
final class PanelOptions {
 static final int[] STREAMS={AudioManager.STREAM_MUSIC,AudioManager.STREAM_RING,AudioManager.STREAM_NOTIFICATION,AudioManager.STREAM_ALARM,AudioManager.STREAM_SYSTEM,AudioManager.STREAM_VOICE_CALL};
 static final String[] LABELS={"Media","Ring","Notifications","Alarm","System","Call"};
 static int streamAt(int i){return STREAMS[i>=0&&i<STREAMS.length?i:0];}
 static int index(Context c){int i=MixerService.prefs(c).getInt("main_stream",0);return i>=0&&i<STREAMS.length?i:0;}
 static int main(Context c){return streamAt(index(c));}
 static int effectiveMain(Context c){return CallState.main(main(c),c.getSystemService(AudioManager.class).getMode());}
 static String label(int stream){for(int i=0;i<STREAMS.length;i++)if(STREAMS[i]==stream)return LABELS[i];return "Media";}
 static int size(Context c){return MixerService.prefs(c).getInt("panel_size",0);}
 static int width(boolean vertical,boolean expanded){return width(vertical,expanded,0);}
 static int width(boolean vertical,boolean expanded,int size){
  int i=size>=0&&size<=2?size:0;
  return expanded?new int[]{296,320,344}[i]:vertical?new int[]{64,72,80}[i]:new int[]{248,272,304}[i];
 }
 static int width(Context c,boolean expanded){return width(Ui.vertical(c),expanded,size(c));}
 static int length(Context c){int fallback=new int[]{112,144,176}[Math.max(0,Math.min(2,size(c)))];return clampLength(MixerService.prefs(c).getInt("vertical_length_dp",fallback));}
 static int adaptiveLength(Context c,boolean expanded){int height=PanelViewport.read(c).height()-Ui.dp(c,12)-2*Ui.blurPadding(c,expanded);int dp=(int)(height/c.getResources().getDisplayMetrics().density);return Math.min(length(c),PanelViewport.maxTrackDp(dp,expanded));}
 static int clampLength(int value){return Math.max(96,Math.min(320,value));}
 static int fitWidth(int wanted,int screen,int margin){return Math.max(1,Math.min(wanted,screen-2*Math.max(0,margin)));}
 static int offset(int screen,int height,int percent,int margin){int room=Math.max(0,screen-height-2*margin);return margin+room*Math.max(0,Math.min(100,percent))/100;}
 static boolean include(boolean enabled,int stream,int main){return stream==main||enabled;}
 static boolean visible(Context c,int stream){return include(MixerService.prefs(c).getBoolean("stream_visible_"+stream,true),stream,main(c));}
 static int percent(Context c){return Math.max(0,Math.min(100,MixerService.prefs(c).getInt("panel_y",20)));}
 static int clampInset(int n){return Math.max(0,Math.min(64,n));}
 static int inset(Context c){return clampInset(MixerService.prefs(c).getInt("panel_inset",2));}
 static int columnWidth(boolean expanded){return expanded?72:80;}
 static int columnWidth(Context c,boolean expanded){return expanded?columnWidth(true):width(c,false)-8;}
 static boolean left(Context c){return MixerService.prefs(c).getBoolean("panel_left",false);}
}
