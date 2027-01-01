package com.example.lab_04;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class VideoHistory {

    private static final String PREF_NAME = "VideoPlayerPrefs";
    private static final String HISTORY_KEY = "video_history";
    private static final String DUMMY_POSITION_KEY = "dummy_position";

    private final SharedPreferences preferences;

    public VideoHistory(Context context) {
        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Retrieve all history entries
    public List<VideoItem> getHistory() {

        List<VideoItem> history = new ArrayList<>();

        String json = preferences.getString(HISTORY_KEY, "[]");

        try {
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                VideoItem item = new VideoItem(
                        object.getString("uri"),
                        object.getString("name"),
                        object.getLong("position")
                );

                history.add(item);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return history;
    }

    // Add a video or move an existing one to the top
//    public void addVideo(String uri, String name) {
//
//        List<VideoItem> history = getHistory();
//
//        history.removeIf(item -> item.getUri().equals(uri));
//
//        history.add(0, new VideoItem(uri, name, 0));
//
//        // Maximum of three videos
//        while (history.size() > 3) {
//            history.remove(history.size() - 1);
//        }
//
//        saveHistory(history);
//    }

    public void addVideo(String uri, String name) {

        List<VideoItem> history = getHistory();

        long savedPosition = 0;

        // Preserve the previous position if this video already exists
        for (VideoItem item : history) {

            if (item.getUri().equals(uri)) {
                savedPosition = item.getPosition();
                break;
            }
        }

        history.removeIf(item -> item.getUri().equals(uri));

        history.add(0, new VideoItem(
                uri,
                name,
                savedPosition
        ));

        // Keep only the three most recent videos
        while (history.size() > 3) {
            history.remove(history.size() - 1);
        }

        saveHistory(history);
    }

    // Update playback position
    public void updatePosition(String uri, long position) {

        List<VideoItem> history = getHistory();

        for (VideoItem item : history) {

            if (item.getUri().equals(uri)) {
                item.setPosition(position);
                break;
            }
        }

        saveHistory(history);
    }

    // Save history to SharedPreferences
    private void saveHistory(List<VideoItem> history) {

        JSONArray array = new JSONArray();

        try {

            for (VideoItem item : history) {

                JSONObject object = new JSONObject();

                object.put("uri", item.getUri());
                object.put("name", item.getName());
                object.put("position", item.getPosition());

                array.put(object);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        preferences.edit()
                .putString(HISTORY_KEY, array.toString())
                .apply();
    }

    // Dummy video position is stored separately
    public void saveDummyPosition(long position) {

        preferences.edit()
                .putLong(DUMMY_POSITION_KEY, position)
                .apply();
    }

    public long getDummyPosition() {

        return preferences.getLong(DUMMY_POSITION_KEY, 0);
    }
}
