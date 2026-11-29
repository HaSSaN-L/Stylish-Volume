package app.volumestyles;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;

final class Ui {
    static int dp(Context c, float value) { return Math.round(value * c.getResources().getDisplayMetrics().density); }
    static int style(Context c) { return MixerService.prefs(c).getInt("style", 0); }
    static int bg(Context c) { return Color.parseColor(style(c) == 1 ? "#F1F1E9" : style(c) == 2 ? "#171329" : "#0D1315"); }
    static int card(Context c) { return Color.parseColor(style(c) == 1 ? "#FFFFFF" : style(c) == 2 ? "#29213F" : "#1B2528"); }
    static int text(Context c) { return Color.parseColor(style(c) == 1 ? "#142E28" : "#F4FAF7"); }
    static int muted(Context c) { return Color.parseColor(style(c) == 1 ? "#526A62" : "#AABDB6"); }
    static int accent(Context c) { return Color.parseColor(style(c) == 1 ? "#17634E" : style(c) == 2 ? "#D7B9FF" : "#99F6D0"); }
    static GradientDrawable shape(Context c, int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(c, radius)); return d;
    }
    static LinearLayout column(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); return l; }
    static TextView text(Context c, String value, int size, int color) {
        TextView v = new TextView(c); v.setText(value); v.setTextSize(size); v.setTextColor(color);
        v.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL)); v.setIncludeFontPadding(false); return v;
    }
    static TextView caption(Context c, String value) {
        TextView v = text(c, value, 11, muted(c)); v.setLetterSpacing(.15f); v.setTypeface(Typeface.MONOSPACE); return v;
    }
    static void gap(LinearLayout parent, int height) {
        View view = new View(parent.getContext()); parent.addView(view, new LinearLayout.LayoutParams(1, dp(parent.getContext(), height)));
    }
    static LinearLayout cardView(Context c) {
        LinearLayout v = column(c); int p = dp(c, 20); v.setPadding(p,p,p,p); v.setBackground(shape(c, card(c), 24)); return v;
    }
    static Button button(Context c, String label, Runnable action) {
        Button b = new Button(c); b.setText(label); b.setAllCaps(false); b.setTextSize(14);
        b.setTextColor(text(c)); b.setBackgroundTintList(ColorStateList.valueOf(card(c)));
        b.setOnClickListener(v -> action.run()); return b;
    }
}