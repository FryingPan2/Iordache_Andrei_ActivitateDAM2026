package com.example.lab_04;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public class AudioPlayer extends AppCompatActivity {

    // UI components
    private TextView txtNowPlaying;
    private TextView txtCurrentTime;
    private TextView txtTotalDuration;

    private Button btnPlayPause;
    private Button btnChooseAudio;

    private Spinner audioSpinner;
    private SeekBar seekBar;

    // Audio player
    private ExoPlayer player;

    // Playlist
    private final ArrayList<AudioTrack> tracks =
            new ArrayList<>();

    private ArrayAdapter<String> adapter;

    // Preferences
    private SharedPreferences preferences;

    // Playback progress handler
    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private boolean isUserSeeking = false;

    // Default internet audio
    private static final String SAMPLE_AUDIO =
            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3";

    // Audio file picker
    private ActivityResultLauncher<String[]> audioPicker;

    // Audio track class
    public static class AudioTrack {

        String name;
        String uri;

        public AudioTrack(String name, String uri) {
            this.name = name;
            this.uri = uri;
        }

    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_audio_player);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI
        initializeViews();

        // Initialize preferences
        preferences = getSharedPreferences(
                "AudioPlayerPreferences",
                MODE_PRIVATE
        );

        // Initialize ExoPlayer
        player = new ExoPlayer.Builder(this).build();

        // Register audio picker
        setupAudioPicker();

        // Load default and previously selected tracks
        initializePlaylist();

        // Setup dropdown
        setupSpinner();

        // Setup buttons
        setupButtons();

        // Setup playback listener
        setupPlayerListener();

        // Setup seeking
        setupSeekBar();

        // Start progress updates
        handler.post(updateProgress);
    }

    // ------------------------------------------------
    // INITIALIZE VIEWS
    // ------------------------------------------------

    private void initializeViews() {

        txtNowPlaying = findViewById(R.id.txtNowPlaying);

        txtCurrentTime = findViewById(R.id.txtCurrentTime);

        txtTotalDuration = findViewById(R.id.txtTotalDuration);

        btnPlayPause = findViewById(R.id.btnPlayPause);

        btnChooseAudio = findViewById(R.id.btnChooseAudio);

        audioSpinner = findViewById(R.id.audioSpinner);

        seekBar = findViewById(R.id.seekBar);

    }

    // ------------------------------------------------
    // AUDIO PICKER
    // ------------------------------------------------

    private void setupAudioPicker() {

        audioPicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),

                uri -> {

                    if (uri != null) {

                        addAudioTrack(uri);

                    }

                }
        );

    }

    private void openAudioPicker() {

        audioPicker.launch(
                new String[]{"audio/*"}
        );

    }

    // ------------------------------------------------
    // ADD AUDIO TRACK
    // ------------------------------------------------

    private void addAudioTrack(Uri uri) {

        try {

            // Keep permission to access the selected file
            getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );

        } catch (SecurityException e) {

            Toast.makeText(
                    this,
                    "Could not save file permission.",
                    Toast.LENGTH_SHORT
            ).show();

        }

        // Get audio filename
        String fileName = getFileName(uri);

        // Check for duplicates
        for (int i = 0; i < tracks.size(); i++) {

            if (tracks.get(i).uri.equals(uri.toString())) {

                audioSpinner.setSelection(i);

                return;
            }

        }

        // Add new track
        AudioTrack track = new AudioTrack(
                fileName,
                uri.toString()
        );

        tracks.add(track);

        // Update dropdown
        adapter.add(track.name);

        adapter.notifyDataSetChanged();

        // Save playlist
        savePlaylist();

        // Automatically select and play new track
        audioSpinner.setSelection(tracks.size() - 1);

        Toast.makeText(
                this,
                "Audio added successfully",
                Toast.LENGTH_SHORT
        ).show();

    }

    // ------------------------------------------------
    // GET FILE NAME
    // ------------------------------------------------

    private String getFileName(Uri uri) {

        String result = "Unknown Audio";

        try {

            android.database.Cursor cursor =
                    getContentResolver().query(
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

        } catch (Exception e) {

            e.printStackTrace();

        }

        return result;

    }

    // ------------------------------------------------
    // INITIALIZE PLAYLIST
    // ------------------------------------------------

    private void initializePlaylist() {

        // Add default internet audio
        tracks.add(
                new AudioTrack(
                        "Sample Audio (Internet)",
                        SAMPLE_AUDIO
                )
        );

        // Restore previously selected audio
        loadPlaylist();

    }

    // ------------------------------------------------
    // SPINNER
    // ------------------------------------------------

    private void setupSpinner() {

        ArrayList<String> trackNames = new ArrayList<>();

        for (AudioTrack track : tracks) {

            trackNames.add(track.name);

        }

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                trackNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        audioSpinner.setAdapter(adapter);

        audioSpinner.setOnItemSelectedListener(

                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        playTrack(position);

                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {

                    }

                }

        );

    }

    // ------------------------------------------------
    // PLAY SELECTED TRACK
    // ------------------------------------------------

    private void playTrack(int position) {

        if (position < 0 || position >= tracks.size()) {
            return;
        }

        AudioTrack track = tracks.get(position);

        txtNowPlaying.setText(
                "Now Playing: " + track.name
        );

        // Reset progress
        seekBar.setProgress(0);

        txtCurrentTime.setText("00:00");

        txtTotalDuration.setText("00:00");

        // Create media item
        MediaItem mediaItem = MediaItem.fromUri(
                Uri.parse(track.uri)
        );

        // Load audio
        player.setMediaItem(mediaItem);

        player.prepare();

        // Automatically start playback
        player.play();

        updatePlayButton();

    }

    // ------------------------------------------------
    // BUTTONS
    // ------------------------------------------------

    private void setupButtons() {

        // Play / Pause
        btnPlayPause.setOnClickListener(v -> {

            if (player.isPlaying()) {

                player.pause();

            } else {

                player.play();

            }

            updatePlayButton();

        });

        // Choose audio
        btnChooseAudio.setOnClickListener(v -> {

            openAudioPicker();

        });

    }

    private void updatePlayButton() {

        if (player.isPlaying()) {

            btnPlayPause.setText("Pause");

        } else {

            btnPlayPause.setText("Play");

        }

    }

    // ------------------------------------------------
    // PLAYER LISTENER
    // ------------------------------------------------

    private void setupPlayerListener() {

        player.addListener(

                new Player.Listener() {

                    @Override
                    public void onIsPlayingChanged(
                            boolean isPlaying
                    ) {

                        updatePlayButton();

                    }

                    @Override
                    public void onPlaybackStateChanged(
                            int playbackState
                    ) {

                        if (playbackState ==
                                Player.STATE_READY) {

                            long duration =
                                    player.getDuration();

                            if (duration > 0) {

                                seekBar.setMax(
                                        (int) duration
                                );

                                txtTotalDuration.setText(
                                        formatTime(duration)
                                );

                            }

                        }

                        if (playbackState ==
                                Player.STATE_ENDED) {

                            updatePlayButton();

                        }

                    }

                    @Override
                    public void onPlayerError(
                            androidx.media3.common.PlaybackException error
                    ) {

                        Toast.makeText(
                                AudioPlayer.this,
                                "Playback error: " +
                                        error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        updatePlayButton();

                    }

                }

        );

    }

    // ------------------------------------------------
    // SEEK BAR
    // ------------------------------------------------

    private void setupSeekBar() {

        seekBar.setOnSeekBarChangeListener(

                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {

                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar
                    ) {

                        isUserSeeking = true;

                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar
                    ) {

                        player.seekTo(
                                seekBar.getProgress()
                        );

                        isUserSeeking = false;

                    }

                }

        );

    }

    // ------------------------------------------------
    // UPDATE PLAYBACK PROGRESS
    // ------------------------------------------------

    private final Runnable updateProgress = new Runnable() {

        @Override
        public void run() {

            if (player != null && player.isPlaying()) {

                long currentPosition =
                        player.getCurrentPosition();

                long duration =
                        player.getDuration();

                if (!isUserSeeking) {

                    seekBar.setProgress(
                            (int) currentPosition
                    );

                }

                txtCurrentTime.setText(
                        formatTime(currentPosition)
                );

                if (duration > 0) {

                    txtTotalDuration.setText(
                            formatTime(duration)
                    );

                }

            }

            handler.postDelayed(this, 500);

        }

    };

    // ------------------------------------------------
    // FORMAT TIME
    // ------------------------------------------------

    private String formatTime(long milliseconds) {

        long totalSeconds = milliseconds / 1000;

        long minutes = totalSeconds / 60;

        long seconds = totalSeconds % 60;

        return String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutes,
                seconds
        );

    }

    // ------------------------------------------------
    // SAVE PLAYLIST
    // ------------------------------------------------

    private void savePlaylist() {

        JSONArray jsonArray = new JSONArray();

        // Skip default internet audio
        for (int i = 1; i < tracks.size(); i++) {

            AudioTrack track = tracks.get(i);

            JSONObject object = new JSONObject();

            try {

                object.put("name", track.name);

                object.put("uri", track.uri);

                jsonArray.put(object);

            } catch (Exception e) {

                e.printStackTrace();

            }

        }

        preferences.edit()
                .putString(
                        "saved_tracks",
                        jsonArray.toString()
                )
                .apply();

    }

    // ------------------------------------------------
    // LOAD PLAYLIST
    // ------------------------------------------------

    private void loadPlaylist() {

        String savedData = preferences.getString(
                "saved_tracks",
                "[]"
        );

        try {

            JSONArray jsonArray = new JSONArray(savedData);

            for (int i = 0; i < jsonArray.length(); i++) {

                JSONObject object =
                        jsonArray.getJSONObject(i);

                String name = object.getString("name");

                String uri = object.getString("uri");

                tracks.add(
                        new AudioTrack(name, uri)
                );

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

    }

    // ------------------------------------------------
    // DESTROY
    // ------------------------------------------------

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(updateProgress);

        if (player != null) {

            player.release();

            player = null;

        }

        super.onDestroy();

    }

}