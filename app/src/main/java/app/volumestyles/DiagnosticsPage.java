package app.volumestyles;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import java.io.File;
final class DiagnosticsPage extends LinearLayout {
 private final Activity activity;private final TextView state;private boolean busy;
 DiagnosticsPage(Activity activity){super(activity);this.activity=activity;setOrientation(VERTICAL);addView(Ui.text(activity,"Crash and issue logs",23,Ui.text(activity)));Ui.gap(this,12);addView(Ui.text(activity,"Includes app/device details, current settings, saved crash details and recent app errors. Logs stay on this phone until you copy or share them. No account, paid service or storage permission is needed.",14,Ui.muted(activity)));Ui.gap(this,16);action("Copy logs",()->export(false));action("Share logs",()->export(true));action("Clear logs",this::clear);state=Ui.text(activity,Diagnostics.pending(activity)?"Crash details are saved.":"Use these logs when reporting a crash, blur issue or audio problem.",13,Ui.muted(activity));addView(state);}
 private void action(String label,Runnable action){Button button=Ui.button(activity,label,action);LayoutParams lp=new LayoutParams(-1,Ui.dp(activity,56));lp.bottomMargin=Ui.dp(activity,8);addView(button,lp);}
 private void export(boolean share){if(busy)return;busy=true;state.setText("Preparing logs...");new Thread(()->{try{String report=Diagnostics.report(activity);File file=share?Diagnostics.sharedFile(activity,report):null;new Handler(Looper.getMainLooper()).post(()->{busy=false;if(activity.isFinishing()||activity.isDestroyed())return;try{if(share){Uri uri=Diagnostics.uri(activity,file);Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT,"Stylish Volume diagnostic log").putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);send.setClipData(ClipData.newRawUri("Diagnostic log",uri));activity.startActivity(Intent.createChooser(send,"Share diagnostic log"));state.setText("Choose an app to share the text log.");}else{activity.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Stylish Volume logs",report));state.setText("Logs copied.");}}catch(Exception error){Diagnostics.error(activity,"log export",error);state.setText(share?"Could not open sharing. Use Copy logs instead.":"Could not copy logs. Use Share logs instead.");}});}catch(Exception error){Diagnostics.error(activity,"log export",error);post(()->{busy=false;state.setText("Could not prepare logs: "+error.getClass().getSimpleName());});}},"diagnostic-export").start();}
 private void clear(){if(busy)return;try{Diagnostics.clear(activity);state.setText("Saved crash and issue logs cleared.");}catch(Exception error){state.setText("Could not clear logs.");}}
}
