package com.example.spacecharge;

import android.service.dreams.DreamService;

/** The screen saver Android shows while the phone charges. Tap to exit. */
public class SpaceDream extends DreamService {
    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(true);
        setContentView(new SpaceScene(this));
    }
}
