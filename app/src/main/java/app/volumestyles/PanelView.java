package app.volumestyles;

import android.content.Context;
import android.content.res.ColorStateList;
import android.media.AudioManager;
import android.view.*;
import android.widget.*;
import java.util.*;

final class PanelView extends LinearLayout {
    private final Context context;
    private final boolean floating;
    private final LinearLayout apps;
    private final TextView state, masterValue;
    private final SeekBar master;
    private final Map<Integer, SeekBar> sliders = new HashMap<>();
    private final Map<Integer, TextView> values = new HashMap<>();
    private String signature = "";
    private boolean dragging;
    private final AudioManager audio;

    public PanelView(Context c) { this(c, false); }

    PanelView(Context c, boolean floating) {
        super(c); this.context = c; this.floating = floating;
        audio = c.getSystemService(AudioManager.class);
        setOrientation(VERTICAL);
        int p = Ui.dp(c, 22); setPadding(p,p,p,p); setBackground(Ui.shape(c, Ui.card(c), 28));
        setElevation(Ui.dp(c, floating ? 14 : 0));
        LinearLayout heading = new LinearLayout(c); heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = Ui.text(c, floating ? "Volume" : "Sound mixer", 23, Ui.text(c));
        heading.addView(title, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        if (floating) {
            TextView close = Ui.text(c, "Close", 13, Ui.accent(c)); close.setPadding(12,12,12,12);
            close.setContentDescription("Close volume panel");
            close.setOnClickListener(v -> { if (MixerService.instance != null) MixerService.instance.hide(); }); heading.addView(close);
        } else heading.addView(Ui.caption(c, "LIVE"));
        addView(heading); Ui.gap(this, 23);
        LinearLayout label = new LinearLayout(c);
        label.addView(Ui.text(c, "Media", 14, Ui.text(c)), new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        masterValue = Ui.text(c, "", 13, Ui.muted(c)); label.addView(masterValue); addView(label);
        master = slider(); master.setContentDescription("System media volume");
        master.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)); addView(master);
        master.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int value, boolean user) {
                masterValue.setText(value + " / " + b.getMax());
                if (user) { audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0); extend(); }
            }
            public void onStartTrackingTouch(SeekBar b) { dragging = true; extend(); }
            public void onStopTrackingTouch(SeekBar b) { dragging = false; extend(); }
        });
        Ui.gap(this, 18); addView(Ui.caption(c, "APPS PLAYING AUDIO")); Ui.gap(this, 14);
        state = Ui.text(c, "", 13, Ui.muted(c)); addView(state); Ui.gap(this, 10);
        apps = Ui.column(c);
        if (floating) {
            ScrollView scroll = new ScrollView(c); scroll.setFillViewport(false); scroll.addView(apps);
            addView(scroll, new LayoutParams(LayoutParams.MATCH_PARENT, Ui.dp(c, 270)));
        } else addView(apps);
        update();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (floating) {
            if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
                if (MixerService.instance != null) MixerService.instance.hide();
                return true;
            }
            extend();
        }
        return super.dispatchTouchEvent(event);
    }

    private void extend() { if (MixerService.instance != null) MixerService.instance.extend(); }
    private SeekBar slider() {
        SeekBar b = new SeekBar(context); b.setProgressTintList(ColorStateList.valueOf(Ui.accent(context)));
        b.setThumbTintList(ColorStateList.valueOf(Ui.accent(context)));
        b.setMinimumHeight(Ui.dp(context, 48)); b.setPadding(Ui.dp(context, 8), 0, Ui.dp(context, 8), 0); return b;
    }

    void update() {
        if (!dragging) master.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        MixerService service = MixerService.instance;
        List<MixerService.AppRow> rows = service == null || !service.ready ? Collections.emptyList() : service.rows;
        state.setText(service == null ? "Enable automatic mixer to detect audio apps." : !service.ready ? service.status : rows.isEmpty()
            ? "Play music, a video, or a game.\nIt will appear here automatically." : rows.size() + " app" + (rows.size() == 1 ? "" : "s") + " detected automatically");
        StringBuilder current = new StringBuilder();
        for (MixerService.AppRow row : rows) current.append(row.uid).append(':').append(row.controllable).append(':').append(row.players).append(':').append(row.errors).append(';');
        if (!signature.equals(current.toString())) {
            if (dragging) return;
            signature = current.toString(); apps.removeAllViews(); sliders.clear(); values.clear();
            for (MixerService.AppRow row : rows) addApp(row);
        }
        if (service != null && !dragging) for (MixerService.AppRow row : rows) {
            SeekBar b = sliders.get(row.uid);
            if (b != null) b.setProgress(service.level(row));
        }
    }

    private void addApp(MixerService.AppRow row) {
        LinearLayout item = Ui.column(context);
        LinearLayout heading = new LinearLayout(context); heading.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(context);
        try { icon.setImageDrawable(context.getPackageManager().getApplicationIcon(row.packageName)); }
        catch (Exception ignored) { icon.setImageResource(R.drawable.ic_volume); }
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LayoutParams iconLayout = new LayoutParams(Ui.dp(context, 30), Ui.dp(context, 30)); iconLayout.setMarginEnd(Ui.dp(context, 12)); heading.addView(icon, iconLayout);
        TextView name = Ui.text(context, row.label, 15, Ui.text(context)); name.setMaxLines(2);
        heading.addView(name, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        TextView value = Ui.text(context, "100%", 13, Ui.accent(context)); heading.addView(value);
        item.addView(heading);
        SeekBar b = slider(); b.setMax(100); b.setContentDescription(row.label + " relative volume");
        b.setEnabled(row.controllable > 0 && row.errors == 0);
        values.put(row.uid, value); sliders.put(row.uid, b);
        b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int level, boolean user) {
                value.setText(level + "%");
                if (user && MixerService.instance != null) { MixerService.instance.setLevel(row, level); extend(); }
            }
            public void onStartTrackingTouch(SeekBar bar) { dragging = true; extend(); }
            public void onStopTrackingTouch(SeekBar bar) { dragging = false; extend(); }
        });
        if (MixerService.instance != null) b.setProgress(MixerService.instance.level(row));
        item.addView(b);
        if (row.controllable < row.players || row.errors > 0) {
            item.addView(Ui.text(context, row.errors > 0 ? "Audio control failed on this device" : "Some audio players cannot be controlled", 12, Ui.muted(context)));
        }
        Ui.gap(item, 15); apps.addView(item);
    }
}