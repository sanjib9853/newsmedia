package com.example.mynews.headlines;

import java.util.Objects;

public class topheadlines {
    private String title;
//    private String description;
    private String source;
    private String imageUrl;
    private String content;
    private String publishAt;
    private String url;
    private boolean isDownloaded;
    private String localFilePath;

    public topheadlines(String title, String description, String source, String imageUrl, String content, String publishAt, String url) {
        this.title = title;
//        this.description = description;
        this.source = source;
        this.imageUrl = imageUrl;
        this.content = content;
        this.publishAt = publishAt;
        this.url = url;
        this.isDownloaded = false;
        this.localFilePath = null;

    }

    // Getters
    public String getTitle() {
        return title;
    }

//    public String getDescription() {
//        return description;
//    }

    public String getSource() {
        return source;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getContent() {
        return content;
    }

    public String getPublishat() {
        return publishAt;
    }

    public String getUrl() {
        return url;
    }
    public boolean isDownloaded() {
        return isDownloaded;
    }

    public void setDownloaded(boolean downloaded) {
        isDownloaded = downloaded;
    }
    public String getLocalFilePath() {
        return localFilePath;
    }

    public void setLocalFilePath(String localFilePath) {
        this.localFilePath = localFilePath;
    }
}
