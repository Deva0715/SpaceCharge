package com.example.spacecharge;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.text.format.DateFormat;
import android.view.View;

import java.util.Date;

/** Clock, battery level and time to full. Redraws only once a second. */
final class HudView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int level;
    private String status = "";

    private final BroadcastReceiver battery = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            update(intent);
            invalidate();
        }
    };

    HudView(Context context) {
        super(context);
    }

    private void update(Intent i) {
        int raw = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        level = scale > 0 ? raw * 100 / scale : 0;
        int state = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;

        if (state == BatteryManager.BATTERY_STATUS_FULL || level >= 100) {
            status = "FULLY CHARGED";
        } else if (state == BatteryManager.BATTERY_STATUS_CHARGING) {
            BatteryManager manager = getContext().getSystemService(BatteryManager.class);
            long ms = manager.computeChargeTimeRemaining(); // -1 when unknown
            status = ms > 0 ? "CHARGING  ·  " + duration(ms) + " TO FULL" : "CHARGING";
        } else {
            status = plugged ? "PLUGGED IN" : "ON BATTERY";
        }
    }

    private static String duration(long ms) {
        long minutes = Math.max(1, ms / 60000);
        return minutes < 60 ? minutes + " MIN" : (minutes / 60) + " H " + (minutes % 60) + " MIN";
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Intent sticky = getContext().registerReceiver(battery,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (sticky != null) update(sticky);
    }

    @Override
    protected void onDetachedFromWindow() {
        getContext().unregisterReceiver(battery);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        float size = Math.min(w, h);
        boolean sideways = w > h;

        // Creep a few pixels over several minutes to protect OLED screens.
        double t = System.currentTimeMillis() / 60000.0;
        float x = (sideways ? w * 0.14f : w * 0.5f) + (float) Math.sin(t) * size * 0.012f;
        float y = (float) Math.cos(t * 0.7) * size * 0.012f;

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setShader(null);
        paint.setTypeface(Typeface.create("sans-serif-thin", Typeface.NORMAL));
        paint.setColor(0xE6FFFFFF);
        paint.setTextSize(size * 0.15f);
        String clock = DateFormat.getTimeFormat(getContext()).format(new Date());
        c.drawText(clock, x, h * (sideways ? 0.2f : 0.13f) + y, paint);

        paint.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        paint.setTextSize(size * 0.12f);
        c.drawText(level + "%", x, h * (sideways ? 0.74f : 0.835f) + y, paint);

        // Thin battery line.
        float half = size * 0.14f;
        float line = h * (sideways ? 0.77f : 0.85f) + y;
        float thick = Math.max(2f, size * 0.004f);
        paint.setColor(0x33FFFFFF);
        c.drawRect(x - half, line, x + half, line + thick, paint);
        paint.setColor(0xFFE8B36A);
        c.drawRect(x - half, line, x - half + 2 * half * level / 100f, line + thick, paint);

        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(size * (sideways ? 0.03f : 0.032f));
        paint.setLetterSpacing(0.15f);
        c.drawText(status, x, line + size * 0.06f, paint);
        paint.setLetterSpacing(0f);

        postInvalidateDelayed(1000);
    }
}
