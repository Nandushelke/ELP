package com.elp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing an engineering branch/discipline
 */
public class Branch {
    private int id;
    private String name;
    private String code;
    private String description;
    private String icon;
    private String color;
    private String image;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Course> courses;
    private int courseCount;
    private String difficulty;
    private String duration;
    private List<String> prerequisites;

    // Default constructor
    public Branch() {
        this.courses = new ArrayList<>();
        this.prerequisites = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isActive = true;
        this.courseCount = 0;
    }

    // Constructor with basic parameters
    public Branch(String name, String code, String description) {
        this();
        this.name = name;
        this.code = code;
        this.description = description;
    }

    // Full constructor
    public Branch(int id, String name, String code, String description, String icon,
                  String color, String image, boolean isActive, LocalDateTime createdAt,
                  LocalDateTime updatedAt, List<Course> courses, int courseCount,
                  String difficulty, String duration, List<String> prerequisites) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.icon = icon;
        this.color = color;
        this.image = image;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.courses = courses != null ? courses : new ArrayList<>();
        this.courseCount = courseCount;
        this.difficulty = difficulty;
        this.duration = duration;
        this.prerequisites = prerequisites != null ? prerequisites : new ArrayList<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Course> getCourses() { return courses; }
    public void setCourses(List<Course> courses) { this.courses = courses != null ? courses : new ArrayList<>(); }

    public int getCourseCount() { return courseCount; }
    public void setCourseCount(int courseCount) { this.courseCount = courseCount; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public List<String> getPrerequisites() { return prerequisites; }
    public void setPrerequisites(List<String> prerequisites) { this.prerequisites = prerequisites != null ? prerequisites : new ArrayList<>(); }

    // Helper methods
    public String getDisplayName() {
        return name != null ? name : code;
    }

    public String getSlug() {
        return code != null ? code.toLowerCase().replace(" ", "-") :
               name != null ? name.toLowerCase().replace(" ", "-") : "";
    }

    public void addCourse(Course course) {
        if (course != null) {
            this.courses.add(course);
            this.courseCount = this.courses.size();
        }
    }

    public void removeCourse(Course course) {
        if (this.courses.remove(course)) {
            this.courseCount = this.courses.size();
        }
    }

    public void addPrerequisite(String prerequisite) {
        if (prerequisite != null && !prerequisite.trim().isEmpty()) {
            this.prerequisites.add(prerequisite.trim());
        }
    }

    public void removePrerequisite(String prerequisite) {
        this.prerequisites.remove(prerequisite);
    }

    public boolean hasCourses() {
        return !this.courses.isEmpty();
    }

    public String getFormattedCourseCount() {
        if (courseCount == 0) {
			return "No courses";
		}
        if (courseCount == 1) {
			return "1 course";
		}
        return courseCount + " courses";
    }

    @Override
    public String toString() {
        return "Branch{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", code='" + code + '\'' +
                ", courseCount=" + courseCount +
                '}';
    }
}
