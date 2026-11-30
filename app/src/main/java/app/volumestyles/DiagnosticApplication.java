package app.volumestyles;
import android.app.Application;
public final class DiagnosticApplication extends Application {
 @Override public void onCreate(){super.onCreate();Diagnostics.install(this);}
}
