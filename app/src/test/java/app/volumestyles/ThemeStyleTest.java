package app.volumestyles;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.content.res.Configuration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class ThemeStyleTest {
 @Test public void everySelectableStyleHasFallbackColors(){
  Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);
  Resources resources=mock(Resources.class);Configuration config=new Configuration();when(c.getResources()).thenReturn(resources);when(resources.getConfiguration()).thenReturn(config);
  when(c.getSharedPreferences("volume_styles",Context.MODE_PRIVATE)).thenReturn(p);
  for(int i:Ui.STYLE_IDS){
   when(p.getInt("style",6)).thenReturn(i);
   assertEquals(i,Ui.style(c));
   for(boolean dark:new boolean[]{true,false}){config.uiMode=dark?Configuration.UI_MODE_NIGHT_YES:Configuration.UI_MODE_NIGHT_NO;Ui.accent(c);Ui.accentFor(c,i);if(PanelColors.neutralStyle(i)){assertEquals(!dark,Ui.panelLight(c));assertEquals(PanelColors.fallbackAccent(i,!dark),Ui.panelaccent(c));assertEquals(PanelColors.fallbackAccent(i,!dark),Ui.accentFor(c,i));}}
  }
 }
 @Test public void corruptStylePreferenceIsClamped(){
  Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);
  when(c.getSharedPreferences("volume_styles",Context.MODE_PRIVATE)).thenReturn(p);
  when(p.getInt("style",6)).thenReturn(999);
  assertEquals(6,Ui.style(c));Ui.accent(c);
 }
 @Test public void negativeStylePreferenceUsesFirstStyle(){
  Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);
  when(c.getSharedPreferences("volume_styles",Context.MODE_PRIVATE)).thenReturn(p);
  when(p.getInt("style",6)).thenReturn(-9);assertEquals(6,Ui.style(c));Ui.accentFor(c,-9);
 }
}
