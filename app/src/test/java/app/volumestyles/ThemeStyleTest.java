package app.volumestyles;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class ThemeStyleTest {
 @Test public void everySelectableStyleHasFallbackColors(){
  Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);
  when(c.getSharedPreferences("volume_styles",Context.MODE_PRIVATE)).thenReturn(p);
  for(int i=0;i<Ui.STYLES.length;i++){
   when(p.getInt("style",6)).thenReturn(i);
   assertEquals(i,Ui.style(c));
   Ui.accent(c);Ui.accentFor(c,i);
  }
 }
 @Test public void corruptStylePreferenceIsClamped(){
  Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);
  when(c.getSharedPreferences("volume_styles",Context.MODE_PRIVATE)).thenReturn(p);
  when(p.getInt("style",6)).thenReturn(999);
  assertEquals(Ui.STYLES.length-1,Ui.style(c));Ui.accent(c);
 }
 @Test public void negativeStylePreferenceUsesFirstStyle(){
  Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);
  when(c.getSharedPreferences("volume_styles",Context.MODE_PRIVATE)).thenReturn(p);
  when(p.getInt("style",6)).thenReturn(-9);assertEquals(0,Ui.style(c));Ui.accentFor(c,-9);
 }
}