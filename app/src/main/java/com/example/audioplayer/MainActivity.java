package com.example.audioplayer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    private TextView artist_name;
    private ImageView album_image;
    private TextView song_name;
    private TextView time_elapsed;
    private TextView time_total;
    private SeekBar timeline;
    private Button play;
    private Button left;
    private Button right;
    private MediaPlayer song;
    private ImageView header;

    private final int[] id_songs = {
            R.raw.jimmy_cooks,
            R.raw.make_them_know,
            R.raw.pearls,
            R.raw.my_destiny
    };

    private final int[] id_images_albums = {
            R.drawable.jimmy_cooks,
            R.drawable.make_them_know,
            R.drawable.pearls,
            R.drawable.my_destiny,
    };

    private final int[] colors = {
            R.color.song1,
            R.color.song2,
            R.color.song3,
            R.color.song4,
    };

    private final String[][] albums = {
            {"Drake ft. 21 Savage", "Jimmy Cooks"},
            {"Drake", "Make Them Know"},
            {"Sade", "Pearls"},
            {"BLMD", "My Destiny (Slowed)"},
    };

    private final int FIRST_POSITION = 0;
    private final int LATEST_POSITION = id_songs.length - 1;
    private int CURRENT_POSITION;

    private final Handler mHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setAllVariables();

        Button logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    public void play(View view) {
        if (!song.isPlaying()) {
            song.start();
            play.setBackgroundResource(R.drawable.ic_pause_btn);
        } else {
            song.pause();
            play.setBackgroundResource(R.drawable.ic_play_btn);
        }
        TimelineSong();
    }

    private void TimelineSong() {
        MainActivity.this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (song != null) {
                    int mCurrentPosition = song.getCurrentPosition() / 1000;
                    timeline.setProgress(mCurrentPosition);
                    time_elapsed.setText(formatTime(mCurrentPosition));

                    if (!song.isPlaying()) {
                        play.setBackgroundResource(R.drawable.ic_play_btn);
                        if (timeline.getProgress() >= timeline.getMax() - 1) {
                            next();
                        }
                    }
                }
                mHandler.postDelayed(this, 1000);
            }
        });
    }

    private String formatTime(int seconds) {
        int m = seconds / 60;
        int s = seconds % 60;
        return m + ":" + (s < 10 ? "0" + s : s);
    }

    public void left(View view) { back(); }
    public void right(View view) { next(); }

    private void setSong() {
        song = MediaPlayer.create(getApplicationContext(), id_songs[CURRENT_POSITION]);
        album_image.setImageResource(id_images_albums[CURRENT_POSITION]);
        artist_name.setText(albums[CURRENT_POSITION][0]);
        song_name.setText(albums[CURRENT_POSITION][1]);

        int totalSec = song.getDuration() / 1000;
        time_total.setText(formatTime(totalSec));
        time_elapsed.setText(R.string.default_time);

        // Tint the seekbar with song accent color
        int accentColor = ContextCompat.getColor(getApplicationContext(), colors[CURRENT_POSITION]);
        timeline.getProgressDrawable().setColorFilter(accentColor, PorterDuff.Mode.SRC_ATOP);
        timeline.getThumb().setColorFilter(accentColor, PorterDuff.Mode.SRC_ATOP);

        // Update play button color
        play.setBackgroundResource(R.drawable.ic_play_btn);
        play.getBackground().setColorFilter(accentColor, PorterDuff.Mode.SRC_IN);

        setTopColor();
        changeOpacityDirectionButton(left, FIRST_POSITION);
        changeOpacityDirectionButton(right, LATEST_POSITION);
        timeline.setMax(song.getDuration() / 1000);

        // Colorize header (kept for compatibility even though it's hidden)
        if (header != null) {
            header.setColorFilter(accentColor, PorterDuff.Mode.SRC_IN);
        }
    }

    private void setTopColor() {
        Window window = this.getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.background));
    }

    private void changeOpacityDirectionButton(Button direction, int position) {
        if (CURRENT_POSITION == position) {
            direction.getBackground().setAlpha(76);
        } else {
            direction.getBackground().setAlpha(255);
        }
    }

    private void setAllVariables() {
        album_image = findViewById(R.id.album_image);
        artist_name = findViewById(R.id.album_name);
        song_name = findViewById(R.id.song_name);
        time_elapsed = findViewById(R.id.time_elapsed);
        time_total = findViewById(R.id.time_total);
        timeline = findViewById(R.id.timeline);
        play = findViewById(R.id.play);
        left = findViewById(R.id.left);
        right = findViewById(R.id.right);
        header = findViewById(R.id.imageView);
        CURRENT_POSITION = FIRST_POSITION;

        setSong();
        timeline.setMax(song.getDuration() / 1000);
        timeline.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (song != null && fromUser) {
                    song.seekTo(progress * 1000);
                    time_elapsed.setText(formatTime(progress));
                }
            }
        });
    }

    private void next() {
        CURRENT_POSITION++;
        if (CURRENT_POSITION <= LATEST_POSITION) {
            if (song != null) { song.stop(); song.release(); }
            setSong();
            song.start();
            play.setBackgroundResource(R.drawable.ic_pause_btn);
            int accentColor = ContextCompat.getColor(getApplicationContext(), colors[CURRENT_POSITION]);
            play.getBackground().setColorFilter(accentColor, PorterDuff.Mode.SRC_IN);
            TimelineSong();
        } else {
            CURRENT_POSITION = LATEST_POSITION;
        }
    }

    private void back() {
        CURRENT_POSITION--;
        if (CURRENT_POSITION >= FIRST_POSITION) {
            if (song != null) { song.stop(); song.release(); }
            setSong();
            song.start();
            play.setBackgroundResource(R.drawable.ic_pause_btn);
            int accentColor = ContextCompat.getColor(getApplicationContext(), colors[CURRENT_POSITION]);
            play.getBackground().setColorFilter(accentColor, PorterDuff.Mode.SRC_IN);
            TimelineSong();
        } else {
            CURRENT_POSITION = 0;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (song != null) {
            song.release();
            song = null;
        }
        mHandler.removeCallbacksAndMessages(null);
    }
}
