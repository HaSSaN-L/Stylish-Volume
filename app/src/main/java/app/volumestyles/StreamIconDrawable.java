package app.volumestyles;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
/** Keeps stream identity visible beside the label while the slider carries its value. */
final class StreamIconDrawable extends Drawable {
 private final Context context;private final int stream;private final SoundGlyph glyph=new SoundGlyph();private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private int alpha=255;
 StreamIconDrawable(Context context,int stream){this.context=context;this.stream=stream;}
 @Override public void draw(Canvas canvas){Rect b=getBounds();paint.setAlpha(alpha);glyph.draw(canvas,paint,b.exactCenterX(),b.exactCenterY(),Math.min(b.width(),b.height())/24f,Ui.text(context),stream,false,context);}
 @Override public void setAlpha(int value){alpha=value;invalidateSelf();}
 @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
