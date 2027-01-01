package com.example.lab_04;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class VideoPlayer extends AppCompatActivity {

    // Dummy video hosted on the internet
    private static final String DUMMY_VIDEO_URL ="https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/360/Big_Buck_Bunny_360_10s_1MB.mp4";

    // Player
    private ExoPlayer player;
    private PlayerView playerView;

    // UI elements
    private LinearLayout playerScreen;
    private LinearLayout historyScreen;

    private TextView txtCurrentVideo;
    private TextView txtEmptyHistory;

    private Button btnSelectVideo;
    private Button btnDummyVideo;
    private Button btnPlayerTab;
    private Button btnHistoryTab;

    // History
    private RecyclerView recyclerHistory;
    private VideoHistory historyManager;
    private VideoHistoryAdapter historyAdapter;

    private final List<VideoItem> historyList = new ArrayList<>();

    // Current playback information
    private String currentUri = "";
    private boolean isDummyVideo = true;

    // File picker
    private ActivityResultLauncher<String[]> videoPickerLauncher;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_video_player);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



        initializeViews();

        historyManager = new VideoHistory(this);

        setupHistory();

        setupFilePicker();

        setupButtons();

        initializePlayer();

        setupBackNavigation();
    }


    // Connect XML elements to Java
    private void initializeViews() {

        playerView = findViewById(R.id.playerView);

        playerScreen = findViewById(R.id.playerScreen);
        historyScreen = findViewById(R.id.historyScreen);

        txtCurrentVideo = findViewById(R.id.txtCurrentVideo);
        txtEmptyHistory = findViewById(R.id.txtEmptyHistory);

        btnSelectVideo = findViewById(R.id.btnSelectVideo);
        btnDummyVideo = findViewById(R.id.btnDummyVideo);

        btnPlayerTab = findViewById(R.id.btnPlayerTab);
        btnHistoryTab = findViewById(R.id.btnHistoryTab);

        recyclerHistory = findViewById(R.id.recyclerHistory);
    }


    // Initialize ExoPlayer
    private void initializePlayer() {

        player = new ExoPlayer.Builder(this).build();

        playerView.setPlayer(player);

        // Handle playback events
        player.addListener(new Player.Listener() {

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                saveCurrentPosition();
            }

            @Override
            public void onPlaybackStateChanged(int playbackState) {

                if (playbackState == Player.STATE_ENDED) {

                    // Restart from beginning next time
                    savePosition(0);
                }
            }

            @Override
            public void onPositionDiscontinuity(
                    Player.PositionInfo oldPosition,
                    Player.PositionInfo newPosition,
                    int reason) {

                saveCurrentPosition();
            }

            @Override
            public void onPlayerError(PlaybackException error) {

                Toast.makeText(
                        VideoPlayer.this,
                        "Unable to play this video.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        // Load dummy video on application startup
        playDummyVideo();
    }


    // Initialize history RecyclerView
    private void setupHistory() {

        recyclerHistory.setLayoutManager(
                new LinearLayoutManager(this)
        );

        historyAdapter = new VideoHistoryAdapter(
                historyList,
                item -> playHistoryVideo(item)
        );

        recyclerHistory.setAdapter(historyAdapter);

        refreshHistory();
    }


    // Initialize Android document picker
    private void setupFilePicker() {

        videoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),

                uri -> {

                    if (uri != null) {

                        try {

                            // Keep permission to access this video
                            getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );

                        } catch (SecurityException e) {

                            // Some providers may not offer persistent access.
                        }

                        playSelectedVideo(uri);
                    }
                }
        );
    }


    // Button listeners
    private void setupButtons() {

        btnSelectVideo.setOnClickListener(v -> {

            videoPickerLauncher.launch(
                    new String[]{"video/*"}
            );

        });

        btnDummyVideo.setOnClickListener(v -> {

            playDummyVideo();

        });

        btnPlayerTab.setOnClickListener(v -> {

            showPlayerScreen();

        });

        btnHistoryTab.setOnClickListener(v -> {

            showHistoryScreen();

        });
    }


    // Play a selected video from storage
    private void playSelectedVideo(Uri uri) {

        String videoName = getFileName(uri);

        historyManager.addVideo(
                uri.toString(),
                videoName
        );

        refreshHistory();

        // New videos start at the beginning
        playMedia(uri, videoName, 0, false);
    }


    // Play an existing history video
    private void playHistoryVideo(VideoItem item) {

        long savedPosition = item.getPosition();

        Uri uri = Uri.parse(item.getUri());

        // Move this video to the top of history
        historyManager.addVideo(
                item.getUri(),
                item.getName()
        );

        refreshHistory();

        playMedia(
                uri,
                item.getName(),
                savedPosition,
                false
        );

        showPlayerScreen();
    }


    // Load and play a video
    private void playMedia(
            Uri uri,
            String videoName,
            long position,
            boolean dummy) {

        // Save the previous video's position
        saveCurrentPosition();

        currentUri = uri.toString();

        isDummyVideo = dummy;

        txtCurrentVideo.setText(videoName);

        MediaItem mediaItem = MediaItem.fromUri(uri);

        player.setMediaItem(mediaItem);

        player.prepare();

        if (position > 0) {
            player.seekTo(position);
        }

        player.play();
    }


    // Play the default internet video
    private void playDummyVideo() {

        long savedPosition = historyManager.getDummyPosition();

        Uri dummyUri = Uri.parse(DUMMY_VIDEO_URL);

        playMedia(
                dummyUri,
                "Dummy Video (Big Buck Bunny)",
                savedPosition,
                true
        );
    }


    // Save current playback position
    private void saveCurrentPosition() {

        if (player == null || currentUri.isEmpty()) {
            return;
        }

        long position = player.getCurrentPosition();

        savePosition(position);
    }


    // Save position depending on video type
    private void savePosition(long position) {

        if (isDummyVideo) {

            historyManager.saveDummyPosition(position);

        } else {

            historyManager.updatePosition(
                    currentUri,
                    position
            );
        }

        refreshHistory();
    }


    // Update history list
    private void refreshHistory() {

        if (historyManager == null) {
            return;
        }

        historyList.clear();

        historyList.addAll(
                historyManager.getHistory()
        );

        if (historyAdapter != null) {
            historyAdapter.notifyDataSetChanged();
        }

        if (txtEmptyHistory != null) {

            if (historyList.isEmpty()) {

                txtEmptyHistory.setVisibility(View.VISIBLE);
                recyclerHistory.setVisibility(View.GONE);

            } else {

                txtEmptyHistory.setVisibility(View.GONE);
                recyclerHistory.setVisibility(View.VISIBLE);
            }
        }
    }


    // Obtain the actual filename from the selected URI
    private String getFileName(Uri uri) {

        String result = "Unknown video";

        Cursor cursor = getContentResolver().query(
                uri,
                null,
                null,
                null,
                null
        );

        if (cursor != null) {

            try {

                if (cursor.moveToFirst()) {

                    int index = cursor.getColumnIndex(
                            OpenableColumns.DISPLAY_NAME
                    );

                    if (index >= 0) {

                        result = cursor.getString(index);
                    }
                }

            } finally {

                cursor.close();
            }
        }

        return result;
    }


    // Display player screen
    private void showPlayerScreen() {

        playerScreen.setVisibility(View.VISIBLE);

        historyScreen.setVisibility(View.GONE);

        btnPlayerTab.setAlpha(1.0f);
        btnHistoryTab.setAlpha(0.6f);
    }


    // Display history screen
    private void showHistoryScreen() {

        saveCurrentPosition();

        refreshHistory();

        playerScreen.setVisibility(View.GONE);

        historyScreen.setVisibility(View.VISIBLE);

        btnPlayerTab.setAlpha(0.6f);
        btnHistoryTab.setAlpha(1.0f);
    }


    @Override
    protected void onPause() {
        super.onPause();

        saveCurrentPosition();
    }


    @Override
    protected void onStop() {
        super.onStop();

        saveCurrentPosition();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();

        saveCurrentPosition();

        if (player != null) {

            playerView.setPlayer(null);

            player.release();

            player = null;
        }
    }


    private void setupBackNavigation() {

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (historyScreen.getVisibility() == View.VISIBLE) {

                            showPlayerScreen();

                        } else {

                            setEnabled(false);

                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
        );
    }

}