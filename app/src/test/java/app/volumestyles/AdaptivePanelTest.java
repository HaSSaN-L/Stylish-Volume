package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class AdaptivePanelTest {
 @Test public void portraitAndLandscapeWindowsStayWithinSafeArea(){
  int[][] viewports={{0,24,360,760},{48,0,800,336},{84,24,700,310}};
  for(int[] b:viewports){PanelViewport v=new PanelViewport(b[0],b[1],b[2],b[3]);for(int percent=0;percent<=100;percent++){
   int gap=PanelViewport.horizontalInset(64,v.width(),48),w=PanelOptions.fitWidth(344,v.width(),gap),h=Math.min(400,v.height()-12);
   for(boolean left:new boolean[]{false,true}){int x=PanelViewport.edgeX(v.left,v.right,w,gap,left);assertTrue(x>=v.left);assertTrue(x+w<=v.right);}
   int y=PanelViewport.position(v.top,v.height(),h,percent,6);assertTrue(y>=v.top);assertTrue(y+h<=v.bottom);
  }}
 }
 @Test public void landscapeShortensTrackWithoutChangingPreferredLength(){int preferred=320;assertEquals(320,Math.min(preferred,PanelViewport.maxTrackDp(760,false)));assertTrue(Math.min(preferred,PanelViewport.maxTrackDp(300,false))<preferred);}
 @Test public void expandedTrackReservesModeHeaderLabelsAndStatusRow(){assertTrue(PanelViewport.maxTrackDp(300,true)<PanelViewport.maxTrackDp(300,false));assertTrue(PanelViewport.maxTrackDp(300,true)+238<=300);}
 @Test public void smallViewportKeepsAUsableWidthDespiteLargeSavedMargin(){int margin=PanelViewport.horizontalInset(64,100,48);assertEquals(26,margin);assertEquals(48,PanelOptions.fitWidth(344,100,margin));}
 @Test public void offsetClampsAtBothEndsAfterRotation(){assertEquals(24,PanelViewport.position(24,280,280,-10,6));assertEquals(24,PanelViewport.position(24,280,280,150,6));}
 @Test public void insetScreenOriginIsIncludedOnce(){assertEquals(84,PanelViewport.edgeX(84,700,296,0,true));assertEquals(404,PanelViewport.edgeX(84,700,296,0,false));assertEquals(30,PanelViewport.position(24,300,180,0,6));}
 @Test public void pathologicalViewportIsStillPositive(){PanelViewport v=new PanelViewport(10,20,5,10);assertEquals(1,v.width());assertEquals(1,v.height());assertEquals(32,PanelViewport.maxTrackDp(1,true));}
}
