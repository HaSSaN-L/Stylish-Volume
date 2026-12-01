package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;

public class RotationAnchoringTest {
 @Test public void rightEdgeSurvivesPortraitMetricsDuringLandscapeTransition(){
  PanelViewport portrait=new PanelViewport(0,24,360,776,0,0);
  int width=64,gap=4,landscapeWidth=800;
  int oldX=PanelViewport.edgeX(portrait.left,portrait.right,width,gap,false);
  assertTrue(oldX<landscapeWidth/2);
  int anchoredX=landscapeWidth-portrait.edgeDistance(gap,false)-width;
  assertEquals(732,anchoredX);assertEquals(gap,landscapeWidth-anchoredX-width);
 }
 @Test public void bothSidesRespectCutoutsAndNavigationInEitherLandscapeRotation(){
  for(int[] insets:new int[][]{{48,0},{0,48},{32,24}}){
   PanelViewport v=new PanelViewport(insets[0],0,800-insets[1],336,insets[0],insets[1]);
   for(int width:new int[]{64,296})for(int gap:new int[]{0,4,24}){
    int leftX=v.edgeDistance(gap,true),rightX=800-v.edgeDistance(gap,false)-width;
    assertEquals(v.left+gap,leftX);assertEquals(v.right-gap,rightX+width);
   }
  }
 }
 @Test public void expandedAndCompactWidthsKeepTheSameEdgeDistance(){
  PanelViewport v=new PanelViewport(0,0,776,336,0,24);
  for(int width:new int[]{64,296,344})assertEquals(28,800-(800-v.edgeDistance(4,false)-width)-width);
 }
 @Test public void rightAnchoredBlurMatchesAsymmetricVisibleBorders(){
  int screenWidth=800,windowWidth=100,windowOffset=4,left=11,right=83;
  int contentX=screenWidth-windowOffset-windowWidth;
  int blurOffset=windowOffset+BlurWidthGeometry.edgeOffset(left,right,windowWidth,false);
  int blurX=screenWidth-blurOffset-(right-left);
  assertEquals(contentX+left,blurX);assertEquals(contentX+right,blurX+right-left);
 }
 @Test public void leftAnchoredBlurMatchesAsymmetricVisibleBorders(){
  int windowOffset=28,windowWidth=100,left=11,right=83;
  int blurX=windowOffset+BlurWidthGeometry.edgeOffset(left,right,windowWidth,true);
  assertEquals(windowOffset+left,blurX);assertEquals(windowOffset+right,blurX+right-left);
 }
 @Test public void blurAlignmentSurvivesWidthChangeAfterRotation(){
  for(int screen:new int[]{360,800,336})for(boolean leftEdge:new boolean[]{true,false}){
   int width=100,left=7,right=82,offset=4;
   int controlX=leftEdge?offset:screen-offset-width;
   int visualOffset=offset+BlurWidthGeometry.edgeOffset(left,right,width,leftEdge);
   int visualX=leftEdge?visualOffset:screen-visualOffset-(right-left);
   assertEquals(controlX+left,visualX);
  }
 }
}
