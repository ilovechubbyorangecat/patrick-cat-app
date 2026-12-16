package com.tandw1.patrickcat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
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
    private boolean videoReady;
    private boolean splashFinished;
    private boolean videoFailed;
    private ValueAnimator loadingAnimation;
    private AnimatorSet attentionAnimation;
    private TextView countView;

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
        home.setPadding(dp(20), dp(16), dp(20), dp(16));
        home.setBackgroundColor(Color.rgb(255, 235, 76));
        root.addView(home, new FrameLayout.LayoutParams(-1, -1));
        playScreen = home;
        home.setVisibility(View.GONE);

        TextView title = new TextView(this);
        title.setText("★ WAIT FOR IT... ★\nCLICK THIS BUTTON!");
        title.setTextColor(Color.rgb(27, 27, 27));
        title.setTextSize(30);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        home.addView(title);

        TextView button = new TextView(this);
        button.setText("▶");
        button.setTextColor(Color.WHITE);
        button.setTextSize(48);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription("Play the surprise video");
        button.setClickable(true);
        button.setFocusable(true);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(227, 38, 38));
        circle.setStroke(dp(5), Color.BLACK);
        button.setBackground(circle);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(dp(170), dp(170));
        buttonParams.topMargin = dp(20);
        home.addView(button, buttonParams);
        button.setOnClickListener(v -> {
            long count = getPreferences(MODE_PRIVATE).getLong("play_count", 0) + 1;
            getPreferences(MODE_PRIVATE).edit().putLong("play_count", count).apply();
            updateCount(count);
            playing = true;
            playScreen.setVisibility(View.GONE);
            video.setAlpha(1f);
            video.start();
        });

        TextView hint = new TextView(this);
        hint.setText("▼  YOUR SURPRISE AWAITS  ▼");
        hint.setTextSize(17);
        hint.setTypeface(null, Typeface.BOLD);
        hint.setTextColor(Color.DKGRAY);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-2, -2);
        hintParams.topMargin = dp(18);
        home.addView(hint, hintParams);

        countView = new TextView(this);
        countView.setTextColor(Color.BLACK);
        countView.setTextSize(18);
        countView.setTypeface(null, Typeface.BOLD);
        countView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(-2, -2);
        countParams.topMargin = dp(16);
        home.addView(countView, countParams);
        updateCount(getPreferences(MODE_PRIVATE).getLong("play_count", 0));

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(button, View.SCALE_X, 1f, 1.12f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(button, View.SCALE_Y, 1f, 1.12f);
        ObjectAnimator wiggle = ObjectAnimator.ofFloat(button, View.ROTATION, -4f, 4f);
        for (ObjectAnimator anim : new ObjectAnimator[]{scaleX, scaleY, wiggle}) {
            anim.setDuration(450);
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setRepeatMode(ValueAnimator.REVERSE);
        }
        attentionAnimation = new AnimatorSet();
        attentionAnimation.playTogether(scaleX, scaleY, wiggle);
        attentionAnimation.start();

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
        progress.setIndeterminate(false);
        progress.setMax(100);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(dp(220), dp(8));
        progressParams.topMargin = dp(28);
        splash.addView(progress, progressParams);

        // The progress bar is intentionally theatrical; wait for both five seconds
        // and actual video readiness before allowing the user to play.
        loadingAnimation = ValueAnimator.ofInt(0, 100);
        loadingAnimation.setDuration(5000);
        loadingAnimation.setInterpolator(new android.view.animation.LinearInterpolator());
        loadingAnimation.addUpdateListener(animation -> progress.setProgress((int) animation.getAnimatedValue()));
        loadingAnimation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                splashFinished = true;
                showHomeWhenReady();
            }
        });
        loadingAnimation.start();

        video.setOnPreparedListener(player -> {
            videoReady = true;
            showHomeWhenReady();
        });
        video.setOnCompletionListener(player -> showHome());
        video.setOnErrorListener((player, what, extra) -> {
            videoFailed = true;
            loadingAnimation.cancel();
            loading.setVisibility(View.GONE);
            new AlertDialog.Builder(this).setTitle("Can't play video")
                    .setMessage("Sorry, this device couldn't load the bundled video.")
                    .setPositiveButton("OK", (dialog, which) -> finish()).show();
            return true;
        });
        video.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.catdancepatrick));
    }

    private void updateCount(long count) {
        countView.setText("Surprises played: " + count);
    }

    private void showHomeWhenReady() {
        if (!videoFailed && splashFinished && videoReady && !isFinishing()) {
            loading.setVisibility(View.GONE);
            playScreen.setVisibility(View.VISIBLE);
        }
    }

    @Override protected void onDestroy() {
        videoFailed = true;
        if (loadingAnimation != null) loadingAnimation.cancel();
        if (attentionAnimation != null) attentionAnimation.cancel();
        super.onDestroy();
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
