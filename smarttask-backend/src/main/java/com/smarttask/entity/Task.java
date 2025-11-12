package com.smarttask.entity;

import io.quarkus.mongodb.panache.PanacheMongoEntity;
import io.quarkus.mongodb.panache.common.MongoEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.bson.types.ObjectId;

import java.time.LocalDate;

@MongoEntity(collection = "tasks")
public class Task extends PanacheMongoEntity {
    
    public String title;
    public String description;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    public LocalDate dueDate;
    
    public boolean completed;
    public String userId;
    public String category;

    // Ensure ID is serialized as string in JSON
    @JsonProperty("id")
    public String getIdAsString() {
        return id != null ? id.toString() : null;
    }

    // Default constructor
    public Task() {
    }

    // Constructor with fields
    public Task(String title, String description, LocalDate dueDate, boolean completed, String userId, String category) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.completed = completed;
        this.userId = userId;
        this.category = category;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

