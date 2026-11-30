package app.volumestyles;
import android.content.*;
import android.content.res.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class AppThemeTest {
 private Context context(int theme,boolean dark){
  Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);Resources r=mock(Resources.class);Configuration config=new Configuration();
  config.uiMode=dark?Configuration.UI_MODE_NIGHT_YES:Configuration.UI_MODE_NIGHT_NO;
  when(c.getSharedPreferences("volume_styles",0)).thenReturn(p);when(p.getInt("app_theme",0)).thenReturn(theme);when(c.getResources()).thenReturn(r);when(r.getConfiguration()).thenReturn(config);return c;
 }
 @Test public void systemFollowsPhoneTheme(){assertTrue(Ui.light(context(0,false)));assertFalse(Ui.light(context(0,true)));}
 @Test public void explicitThemesOverrideSystem(){assertTrue(Ui.light(context(1,true)));for(int i=2;i<=4;i++)assertFalse(Ui.light(context(i,false)));}
 @Test public void blackAndNothingHaveAnActualBlackCanvas(){assertEquals(0xFF000000,Ui.bg(context(3,false)));assertEquals(0xFF000000,Ui.bg(context(4,false)));}
 @Test public void panelStyleDoesNotChangeAppTheme(){
  Context c=context(3,false);SharedPreferences p=c.getSharedPreferences("volume_styles",0);
  for(int style=0;style<Ui.STYLES.length;style++){when(p.getInt("style",6)).thenReturn(style);assertFalse(Ui.light(c));assertEquals(0xFF000000,Ui.bg(c));assertEquals(3,Ui.appTheme(c));}
  verify(p,never()).getInt("style",6);
 }
 @Test public void themeNameIsNothing(){assertEquals("Nothing",Ui.APP_THEMES[4]);}
}
