package app.volumestyles;
import android.content.Context;
import android.media.AudioManager;
final class PanelOptions {
 static final int[] STREAMS={AudioManager.STREAM_MUSIC,AudioManager.STREAM_RING,AudioManager.STREAM_NOTIFICATION,AudioManager.STREAM_ALARM,AudioManager.STREAM_SYSTEM,AudioManager.STREAM_VOICE_CALL};
 static final String[] LABELS={"Media","Ring","Notifications","Alarm","System","Call"};
 static int streamAt(int index){return STREAMS[index>=0&&index<STREAMS.length?index:0];}
 static int index(Context c){int i=MixerService.prefs(c).getInt("main_stream",0);return i>=0&&i<STREAMS.length?i:0;}
 static int main(Context c){return streamAt(index(c));}
 static int width(boolean vertical,boolean expanded){return expanded?320:vertical?96:280;}
}