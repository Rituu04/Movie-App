package com.example.movieappclient.Service;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.example.movieappclient.MoviePlayerActivity;
import com.example.movieappclient.R;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.ui.PlayerView;

/** @noinspection ALL*/
public class FloatingWidgetService extends Service {

    public FloatingWidgetService() {
    }

    WindowManager mwindowManager;
    private View mFloatingWedge;
    Uri videoUri;
    ExoPlayer exoPlayer;
    PlayerView playerView;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @SuppressLint("RtlHardcoded")
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent != null) {
            String uriStr = intent.getStringExtra("videoUri");
            videoUri = Uri.parse(uriStr);
            if (mwindowManager != null && mFloatingWedge.isShown() && exoPlayer != null) {
                mwindowManager.removeView(mFloatingWedge);
                mFloatingWedge = null;
                mwindowManager = null;
                exoPlayer.setPlayWhenReady(false);
                exoPlayer.release();
                exoPlayer = null;
            }
            final WindowManager.LayoutParams params;
            mFloatingWedge = LayoutInflater.from(this).inflate(R.layout.custom_pop_up_window, null);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                params = new WindowManager.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );
            } else {
                params = new WindowManager.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_PHONE,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );
            }
            params.gravity = Gravity.TOP | Gravity.LEFT;
            params.x = 200;
            params.y = 200;
            mwindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
            mwindowManager.addView(mFloatingWedge, params);

            exoPlayer = new ExoPlayer.Builder(this).build();
            playerView = mFloatingWedge.findViewById(R.id.playerView);
            ImageView imageViewclose = mFloatingWedge.findViewById(R.id.imageviewdismiss);
            ImageView imageViewMaximize = mFloatingWedge.findViewById(R.id.imageviewmaximize);

            imageViewMaximize.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    if (mwindowManager != null && mFloatingWedge.isShown() && exoPlayer != null) {
                        mwindowManager.removeView(mFloatingWedge);
                        mFloatingWedge = null;
                        mwindowManager = null;
                        exoPlayer.setPlayWhenReady(false);
                        exoPlayer.release();
                        exoPlayer = null;
                        stopSelf();

                        Intent openActivityIntent = new Intent(FloatingWidgetService.this, MoviePlayerActivity.class);
                        openActivityIntent.putExtra("videoUri", videoUri.toString());
                        openActivityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(openActivityIntent);
                    }
                }
            });

            imageViewclose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    if (mwindowManager != null && mFloatingWedge.isShown() && exoPlayer != null) {
                        mwindowManager.removeView(mFloatingWedge);
                        mFloatingWedge = null;
                        mwindowManager = null;
                        exoPlayer.setPlayWhenReady(false);
                        exoPlayer.release();
                        exoPlayer = null;
                        stopSelf();
                    }
                }
            });

            playVideos();

            mFloatingWedge.findViewById(R.id.relativelayoutcustompopup).setOnTouchListener(new View.OnTouchListener() {

                private int initialX, initialY;
                private float initialTouchX, initialTouchY;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {

                        case MotionEvent.ACTION_DOWN:
                            initialX = params.x;
                            initialY = params.y;
                            initialTouchX = motionEvent.getRawX();
                            initialTouchY = motionEvent.getRawY();
                            return true;

                        case MotionEvent.ACTION_UP:
                            return true;

                        case MotionEvent.ACTION_MOVE:
                            params.x = initialX + (int) (motionEvent.getRawX() - initialTouchX);
                            params.y = initialY + (int) (motionEvent.getRawY() - initialTouchY);
                            mwindowManager.updateViewLayout(mFloatingWedge, params);
                            return true;
                    }
                    return false;
                }
            });
        }
        return super.onStartCommand(intent, flags, startId);
    }

    public void playVideos() {

        try {

            if (videoUri != null) {
                MediaItem mediaItem = MediaItem.fromUri(videoUri);
                exoPlayer.setMediaItem(mediaItem);
                playerView.setPlayer(exoPlayer);
                exoPlayer.prepare();
                exoPlayer.setPlayWhenReady(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onDestroy() {
        super.onDestroy();
        if (mFloatingWedge != null) {
            mwindowManager.removeView(mFloatingWedge);
        }
    }
}
