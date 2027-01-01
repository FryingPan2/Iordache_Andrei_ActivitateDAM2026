package com.example.lab_04;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class VideoHistoryAdapter extends RecyclerView.Adapter<VideoHistoryAdapter.ViewHolder> {

    public interface OnVideoClickListener {
        void onVideoClick(VideoItem item);
    }

    private final List<VideoItem> videoList;
    private final OnVideoClickListener listener;

    public VideoHistoryAdapter(
            List<VideoItem> videoList,
            OnVideoClickListener listener) {

        this.videoList = videoList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video_history, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        VideoItem item = videoList.get(position);

        holder.videoName.setText(item.getName());

        holder.videoPosition.setText(
                "Resume from: " + formatTime(item.getPosition())
        );

        holder.itemView.setOnClickListener(v -> {
            listener.onVideoClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    private String formatTime(long milliseconds) {

        long seconds = milliseconds / 1000;

        long minutes = seconds / 60;

        long hours = minutes / 60;

        seconds %= 60;
        minutes %= 60;

        if (hours > 0) {
            return String.format(
                    Locale.getDefault(),
                    "%02d:%02d:%02d",
                    hours, minutes, seconds
            );
        }

        return String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutes, seconds
        );
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView videoName;
        TextView videoPosition;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            videoName = itemView.findViewById(R.id.txtVideoName);
            videoPosition = itemView.findViewById(R.id.txtVideoPosition);
        }
    }
}
