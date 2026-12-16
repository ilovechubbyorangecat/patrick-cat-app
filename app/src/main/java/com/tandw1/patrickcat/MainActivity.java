package com.tandw1.patrickcat;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.VideoView;

public class MainActivity extends Activity {
    private VideoView video;
    private View loading;
    private View playScreen;
    private boolean playing;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(255, 248, 241));
        setContentView(root);

        video = new VideoView(this);
        root.addView(video, new FrameLayout.LayoutParams(-1, -1));
        // Keep the video surface present while it prepares, but hide it until tapped.
        video.setAlpha(0f);

        LinearLayout home = new LinearLayout(this);
        home.setOrientation(LinearLayout.VERTICAL);
        home.setGravity(Gravity.CENTER);
        home.setBackgroundColor(Color.rgb(255, 248, 241));
        root.addView(home, new FrameLayout.LayoutParams(-1, -1));
        playScreen = home;
        home.setVisibility(View.GONE);

        TextView title = new TextView(this);
        title.setText("CAT DANCE PATRICK");
        title.setTextColor(Color.rgb(27, 27, 27));
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        home.addView(title);

        TextView button = new TextView(this);
        button.setText("▶");
        button.setTextColor(Color.WHITE);
        button.setTextSize(48);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription("Play cat dance video");
        button.setClickable(true);
        button.setFocusable(true);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(227, 38, 38));
        circle.setStroke(dp(5), Color.BLACK);
        button.setBackground(circle);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(dp(170), dp(170));
        buttonParams.topMargin = dp(32);
        home.addView(button, buttonParams);
        button.setOnClickListener(v -> {
            playing = true;
            playScreen.setVisibility(View.GONE);
            video.setAlpha(1f);
            video.start();
        });

        TextView hint = new TextView(this);
        hint.setText("TAP TO PLAY");
        hint.setTextSize(14);
        hint.setTextColor(Color.DKGRAY);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-2, -2);
        hintParams.topMargin = dp(24);
        home.addView(hint, hintParams);

        LinearLayout splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setPadding(dp(32), 0, dp(32), 0);
        splash.setBackgroundColor(Color.rgb(255, 248, 241));
        root.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        loading = splash;
        TextView brand = new TextView(this);
        brand.setText("tandw1 productions");
        brand.setTextColor(Color.BLACK);
        brand.setTypeface(null, Typeface.BOLD);
        brand.setTextSize(32);
        brand.setGravity(Gravity.CENTER);
        splash.addView(brand);
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(dp(220), dp(8));
        progressParams.topMargin = dp(28);
        splash.addView(progress, progressParams);

        video.setOnPreparedListener(player -> {
            loading.setVisibility(View.GONE);
            playScreen.setVisibility(View.VISIBLE);
        });
        video.setOnCompletionListener(player -> showHome());
        video.setOnErrorListener((player, what, extra) -> {
            loading.setVisibility(View.GONE);
            new AlertDialog.Builder(this).setTitle("Can't play video")
                    .setMessage("Sorry, this device couldn't load the bundled video.")
                    .setPositiveButton("OK", (dialog, which) -> finish()).show();
            return true;
        });
        video.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.catdancepatrick));
    }

    private void showHome() {
        playing = false;
        video.setAlpha(0f);
        playScreen.setVisibility(View.VISIBLE);
    }

    @Override protected void onPause() {
        super.onPause();
        if (playing) video.pause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (playing) video.start();
    }

    @Override public void onBackPressed() {
        if (playing) {
            video.pause();
            video.seekTo(0);
            showHome();
        } else {
            super.onBackPressed();
        }
    }
}
