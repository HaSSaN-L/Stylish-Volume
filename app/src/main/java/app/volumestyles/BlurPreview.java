package app.volumestyles;
/** Temporary preview state never writes either saved blur switch. */
final class BlurPreview {
 private int state=-1;boolean adjusting;
 void start(boolean expanded,boolean dragging){state=expanded?1:0;adjusting=dragging;}
 void clear(){state=-1;adjusting=false;}
 boolean requests(boolean expanded){return state==(expanded?1:0);}
}
