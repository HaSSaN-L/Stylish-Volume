package app.volumestyles;
/** Source-referenced profiles shared by rendering and preview geometry checks. */
final class SliderGeometry {
 final int thickness,radius;final boolean capsule,leadingIcon,line,dots,stick;
 private SliderGeometry(int width,int corner,boolean capsule,boolean leading,boolean line,boolean dots){this(width,corner,capsule,leading,line,dots,false);}
 private SliderGeometry(int width,int corner,boolean capsule,boolean leading,boolean line,boolean dots,boolean stick){this.thickness=width;this.radius=corner;this.capsule=capsule;leadingIcon=leading;this.line=line;this.dots=dots;this.stick=stick;}
 static SliderGeometry of(int style){
  switch(style){
   case 3:return new SliderGeometry(22,11,false,false,false,false); // One UI: slim rail
   case 4:return new SliderGeometry(40,20,true,true,false,false); // AOSP 15 full track
   case 5:return new SliderGeometry(3,0,false,false,true,false); // AOSP 11 thumb
   case 6:return new SliderGeometry(40,20,true,true,false,false,true); // AOSP 12 center stick
   case 7:return new SliderGeometry(38,14,false,false,false,false); // OxygenOS flat fill
   case 8:return new SliderGeometry(8,4,false,false,false,true);
   default:return new SliderGeometry(52,18,false,false,false,false); // HyperOS broad glass rail
  }
 }
 float fill(float length,float progress){return fill(length,progress,thickness);}
 float fill(float length,float progress,float actualThickness){float f=Math.max(0,Math.min(1,progress));return capsule?Math.min(length,actualThickness+Math.max(0,length-actualThickness)*f):length*f;}
}
