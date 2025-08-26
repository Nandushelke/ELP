package com.elp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing an engineering course
 */
public class Course {
    private int id;
    private String title;
    private String description;
    private String instructor;
    private String videoId;
    private String thumbnail;
    private String duration;
    private int views;
    private String branch;
    private String playlistId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isActive;
    private String difficulty;
    private String language;
    private List<String> tags;

    // Default constructor
    public Course() {
        this.tags = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isActive = true;
    }

    // Constructor with basic parameters
    public Course(String title, String description, String instructor, String videoId, String branch) {
        this();
        this.title = title;
        this.description = description;
        this.instructor = instructor;
        this.videoId = videoId;
        this.branch = branch;
    }

    // Full constructor
    public Course(int id, String title, String description, String instructor, String videoId,
                  String thumbnail, String duration, int views, String branch, String playlistId,
                  LocalDateTime createdAt, LocalDateTime updatedAt, boolean isActive,
                  String difficulty, String language, List<String> tags) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.instructor = instructor;
        this.videoId = videoId;
        this.thumbnail = thumbnail;
        this.duration = duration;
        this.views = views;
        this.branch = branch;
        this.playlistId = playlistId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.isActive = isActive;
        this.difficulty = difficulty;
        this.language = language;
        this.tags = tags != null ? tags : new ArrayList<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public String getVideoId() { return videoId; }
    public void setVideoId(String videoId) { this.videoId = videoId; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public int getViews() { return views; }
    public void setViews(int views) { this.views = views; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getPlaylistId() { return playlistId; }
    public void setPlaylistId(String playlistId) { this.playlistId = playlistId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags != null ? tags : new ArrayList<>(); }

    // Helper methods
    public String getYouTubeUrl() {
        return "https://www.youtube.com/watch?v=" + videoId;
    }

    public String getEmbedUrl() {
        return "https://www.youtube.com/embed/" + videoId;
    }

    public String getThumbnailUrl() {
        if (thumbnail != null && !thumbnail.isEmpty()) {
            return thumbnail;
        }
        return "https://img.youtube.com/vi/" + videoId + "/maxresdefault.jpg";
    }

    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty()) {
            this.tags.add(tag.trim());
        }
    }

    public void removeTag(String tag) {
        this.tags.remove(tag);
    }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", instructor='" + instructor + '\'' +
                ", branch='" + branch + '\'' +
                ", videoId='" + videoId + '\'' +
                '}';
    }
}
