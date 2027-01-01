package com.example.lab_04;

public class VideoItem {
    private String uri;
    private String name;
    private long position;

    public VideoItem(String uri, String name, long position) {
        this.uri = uri;
        this.name = name;
        this.position = position;
    }

    public String getUri() {
        return uri;
    }

    public String getName() {
        return name;
    }

    public long getPosition() {
        return position;
    }

    public void setPosition(long position) {
        this.position = position;
    }
}
