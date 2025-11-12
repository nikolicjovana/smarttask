package com.smarttask.service;

import com.smarttask.entity.Task;
import jakarta.enterprise.context.ApplicationScoped;
import org.bson.types.ObjectId;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@ApplicationScoped
public class TaskService {

    private static final Logger LOG = Logger.getLogger(TaskService.class);

    public List<Task> getAllTasks(String userId) {
        return Task.find("userId = ?1", userId).list();
    }

    public Optional<Task> getTaskById(String id, String userId) {
        LOG.info("getTaskById called with id: " + id + ", userId: " + userId);
        
        if (id == null || id.trim().isEmpty()) {
            LOG.warn("Task ID is null or empty");
            return Optional.empty();
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            LOG.warn("User ID is null or empty");
            return Optional.empty();
        }
        
        try {
            // Try to find by ObjectId first
            Task task = null;
            if (ObjectId.isValid(id)) {
                ObjectId objectId = new ObjectId(id);
                task = Task.findById(objectId);
                LOG.info("Searched with ObjectId: " + objectId + ", found: " + (task != null));
            } else {
                // Fallback to string search
                task = Task.findById(id);
                LOG.info("Searched with String: " + id + ", found: " + (task != null));
            }
            
            if (task == null) {
                LOG.warn("Task not found in database with id: " + id);
                return Optional.empty();
            }
            
            LOG.info("Task found - Task userId: " + task.userId + ", Request userId: " + userId);
            
            if (task.userId == null) {
                LOG.warn("Task has null userId");
                return Optional.empty();
            }
            
            if (!task.userId.equals(userId)) {
                LOG.warn("UserId mismatch - Task userId: " + task.userId + ", Request userId: " + userId);
                return Optional.empty();
            }
            
            return Optional.of(task);
        } catch (Exception e) {
            LOG.error("Exception while getting task by id: " + id, e);
            return Optional.empty();
        }
    }

    public Task createTask(Task task, String userId) {
        task.userId = userId;
        task.persist();
        return task;
    }

    public Optional<Task> updateTask(String id, Task updatedTask, String userId) {
        LOG.info("updateTask called with id: " + id + ", userId: " + userId);
        
        if (id == null || id.trim().isEmpty()) {
            LOG.warn("Update task called with null or empty id");
            return Optional.empty();
        }
        
        try {
            Task task = null;
            if (ObjectId.isValid(id)) {
                ObjectId objectId = new ObjectId(id);
                task = Task.findById(objectId);
            } else {
                task = Task.findById(id);
            }
            
            if (task != null && task.userId != null && task.userId.equals(userId)) {
                task.title = updatedTask.title;
                task.description = updatedTask.description;
                task.dueDate = updatedTask.dueDate;
                task.completed = updatedTask.completed;
                task.category = updatedTask.category;
                task.update();
                return Optional.of(task);
            }
            if (task == null) {
                LOG.warn("Task not found with id: " + id);
            } else if (task.userId == null || !task.userId.equals(userId)) {
                LOG.warn("Task found but userId mismatch. Task userId: " + task.userId + ", Request userId: " + userId);
            }
        } catch (Exception e) {
            LOG.error("Exception while updating task with id: " + id, e);
        }
        return Optional.empty();
    }

    public boolean deleteTask(String id, String userId) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        Task task = Task.findById(id);
        if (task != null && task.userId != null && task.userId.equals(userId)) {
            task.delete();
            return true;
        }
        return false;
    }

    public List<Task> getTasksByStatus(String userId, boolean completed) {
        return Task.find("userId = ?1 and completed = ?2", userId, completed).list();
    }

    public List<Task> getTasksByCategory(String userId, String category) {
        return Task.find("userId = ?1 and category = ?2", userId, category).list();
    }

    public List<Task> searchTasks(String userId, String searchQuery) {
        // Search in both title and category using case-insensitive regex
        Pattern pattern = Pattern.compile(".*" + Pattern.quote(searchQuery) + ".*", Pattern.CASE_INSENSITIVE);
        return Task.find("userId = ?1", userId)
            .stream()
            .map(task -> (Task) task)
            .filter(task -> {
                String title = task.title != null ? task.title : "";
                String cat = task.category != null ? task.category : "";
                return pattern.matcher(title).find() || pattern.matcher(cat).find();
            })
            .toList();
    }

    public List<Task> getTasksWithFilters(String userId, Boolean completed, String category, String search) {
        if (search != null && !search.trim().isEmpty()) {
            // If search is provided, search in title and category using regex
            Pattern pattern = Pattern.compile(".*" + Pattern.quote(search.trim()) + ".*", Pattern.CASE_INSENSITIVE);
            if (completed != null) {
                // Filter by status first, then apply search filter
                return Task.find("userId = ?1 and completed = ?2", userId, completed)
                    .stream()
                    .map(task -> (Task) task)
                    .filter(task -> {
                        String title = task.title != null ? task.title : "";
                        String cat = task.category != null ? task.category : "";
                        return pattern.matcher(title).find() || pattern.matcher(cat).find();
                    })
                    .toList();
            } else {
                return Task.find("userId = ?1", userId)
                    .stream()
                    .map(task -> (Task) task)
                    .filter(task -> {
                        String title = task.title != null ? task.title : "";
                        String cat = task.category != null ? task.category : "";
                        return pattern.matcher(title).find() || pattern.matcher(cat).find();
                    })
                    .toList();
            }
        } else if (completed != null) {
            return getTasksByStatus(userId, completed);
        } else if (category != null && !category.isEmpty()) {
            return getTasksByCategory(userId, category);
        } else {
            return getAllTasks(userId);
        }
    }
}

