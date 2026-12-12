package com.example.spacecharge;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

/** Live preview plus a shortcut to the screen saver setting. */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.addView(new SpaceScene(this));

        Button button = new Button(this);
        button.setText(R.string.set_screen_saver);
        button.setOnClickListener(v -> openScreenSaverSettings());
        // Bottom centre when upright, bottom corner when sideways so it hides no text.
        boolean sideways = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | (sideways ? Gravity.END : Gravity.CENTER_HORIZONTAL));
        root.addView(button, params);

        // Keep the button clear of the navigation bar.
        int gap = (int) (16 * getResources().getDisplayMetrics().density);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            params.bottomMargin = insets.getSystemWindowInsetBottom() + gap;
            button.setLayoutParams(params);
            return insets;
        });
        setContentView(root);
    }

    private void openScreenSaverSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Open Settings and search for \"Screen saver\"",
                    Toast.LENGTH_LONG).show();
        }
    }
}
