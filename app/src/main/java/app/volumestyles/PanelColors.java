package app.volumestyles;
/** Palette roles shared by all styles; renderer geometry never overrides Monet. */
final class PanelColors {
 final int fill,track,icon,glassTop,glassBottom;
 static boolean neutralStyle(int style){return style>=3&&style<=6;}
 static int fallbackAccent(int style,boolean light){return style==3?(light?0xFF55575C:0xFFE9EAED):(light?0xFF404040:0xFFE5E5E5);}
 static int fallbackTrack(int style,boolean light){return style==3?(light?0xFFD9DADD:0xFF44464B):(light?0xFFDADADA:0xFF454545);}
 PanelColors(int style,boolean dynamic,boolean light,int accent,int rail,int surface){
  fill=dynamic?accent:style==9?0xEAF8FCFF:neutralStyle(style)?fallbackAccent(style,light):accent;
  track=dynamic?rail:neutralStyle(style)?fallbackTrack(style,light):style==9?0x886A707A:style==8?0xFF4C4C4C:rail;
  icon=style==9&&!dynamic?0xFF376CC6:contrast(fill);
  glassTop=dynamic?alpha(blend(surface,accent,.30f),160):0xA0828790;
  glassBottom=dynamic?alpha(blend(surface,accent,.12f),144):0x90717680;
 }
 static int alpha(int color,int value){return (color&0x00FFFFFF)|(Math.max(0,Math.min(255,value))<<24);}
 static int blend(int a,int b,float amount){float t=Math.max(0,Math.min(1,amount));int r=Math.round(((a>>16)&255)*(1-t)+((b>>16)&255)*t),g=Math.round(((a>>8)&255)*(1-t)+((b>>8)&255)*t),bl=Math.round((a&255)*(1-t)+(b&255)*t);return 0xFF000000|(r<<16)|(g<<8)|bl;}
 static int contrast(int color){double y=.2126*linear((color>>16)&255)+.7152*linear((color>>8)&255)+.0722*linear(color&255);return y>.179?0xFF141C24:0xFFFFFFFF;}
 private static double linear(int value){double v=value/255.0;return v<=.04045?v/12.92:Math.pow((v+.055)/1.055,2.4);}
}
