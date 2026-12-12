package com.example.spacecharge;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;

import java.io.IOException;

/** The looping 4K film with the clock and battery drawn on top. */
final class SpaceScene extends FrameLayout implements TextureView.SurfaceTextureListener {
    private static final float VIDEO_W = 2160f, VIDEO_H = 3840f;

    private final TextureView video;
    private MediaPlayer player;
    private Surface surface;
    private boolean ready;

    SpaceScene(Context context) {
        super(context);
        setBackgroundColor(0xFF000000);
        video = new TextureView(context);
        video.setSurfaceTextureListener(this);
        addView(video);
        addView(new HudView(context));
    }

    /** Fills an upright screen. Sideways, frames the black hole and ship on black. */
    private void fit(int w, int h) {
        if (w == 0 || h == 0) return;
        float scale = Math.max(w / VIDEO_W, h / VIDEO_H);
        float shift = 0;
        if (w > h) {
            scale = Math.min(w / VIDEO_W, h / (VIDEO_H * 0.6f));
            shift = -0.02f * VIDEO_H * scale;
        }
        Matrix m = new Matrix();
        m.setScale(VIDEO_W * scale / w, VIDEO_H * scale / h, w / 2f, h / 2f);
        m.postTranslate(0, shift);
        video.setTransform(m);
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture texture, int w, int h) {
        fit(w, h);
        surface = new Surface(texture);
        player = new MediaPlayer();
        try (AssetFileDescriptor file = getResources().openRawResourceFd(R.raw.loop)) {
            player.setDataSource(file.getFileDescriptor(), file.getStartOffset(), file.getLength());
            player.setSurface(surface);
            player.setLooping(true);
            player.setOnPreparedListener(p -> {
                ready = true;
                if (getWindowVisibility() == View.VISIBLE) p.start();
            });
            player.setOnErrorListener((p, what, extra) -> {
                Log.e("SpaceCharge", "Video error " + what + " / " + extra);
                return true;
            });
            player.prepareAsync();
        } catch (IOException e) {
            Log.e("SpaceCharge", "Could not open the video", e);
        }
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int w, int h) {
        fit(w, h);
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
        ready = false;
        if (player != null) player.release();
        if (surface != null) surface.release();
        player = null;
        surface = null;
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture texture) {
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (!ready || player == null) return;
        if (visibility == View.VISIBLE) player.start();
        else player.pause();
    }
}
