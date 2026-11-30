package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class LogSharePolicyTest {
 @Test public void onlyGeneratedReportNamesAreAccepted(){assertTrue(DiagnosticStore.shareName("stylish-volume-log-0123456789abcdef0123456789abcdef.txt"));}
 @Test public void pathsAndOtherFilesAreRejected(){for(String name:new String[]{null,"","../events.log","/data/data/app/preferences.xml","stylish-volume-log-../../secret.txt","stylish-volume-log-0123456789abcdef0123456789abcdef.txt/secret","events.log","crash.txt","report.txt"})assertFalse(DiagnosticStore.shareName(name));}
 @Test public void encodedTraversalAndMalformedIdsAreRejected(){for(String name:new String[]{"stylish-volume-log-%2e%2e%2fsecret.txt","stylish-volume-log-0123456789abcdef.txt","stylish-volume-log-0123456789ABCDEF0123456789ABCDEF.txt","stylish-volume-log-0123456789abcdef0123456789abcdef.txt?extra=1"})assertFalse(DiagnosticStore.shareName(name));}
 @Test public void writingAndAppendingAreNeverAllowed(){assertTrue(DiagnosticStore.readOnly("r"));for(String mode:new String[]{null,"","w","rw","rwt","wa","wt"})assertFalse(DiagnosticStore.readOnly(mode));}
}
