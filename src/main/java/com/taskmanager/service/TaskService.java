package com.taskmanager.service;

import com.taskmanager.model.Task;
import com.taskmanager.model.TaskStatus;
import com.taskmanager.model.User;
import com.taskmanager.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    
    @Autowired
    private TaskRepository taskRepository;
    
    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
    
    // CREATE
    public Task createTask(Task task) {
        task.setUser(getCurrentUser());
        return taskRepository.save(task);
    }
    
    // READ - All tasks for current user
    public List<Task> getAllTasks() {
        return taskRepository.findByUser(getCurrentUser());
    }
    
    // READ - Task by ID for current user
    public Optional<Task> getTaskById(Long id) {
        Optional<Task> task = taskRepository.findById(id);
        if (task.isPresent() && task.get().getUser().getId().equals(getCurrentUser().getId())) {
            return task;
        }
        return Optional.empty();
    }
    
    // READ - Tasks by status for current user
    public List<Task> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByUserAndStatus(getCurrentUser(), status);
    }
    
    // READ - Tasks by title containing for current user
    public List<Task> getTasksByTitle(String title) {
        return taskRepository.findByUserAndTitleContainingIgnoreCase(getCurrentUser(), title);
    }
    
    // UPDATE
    public Task updateTask(Long id, Task taskDetails) {
        Optional<Task> optionalTask = getTaskById(id);
        
        if (optionalTask.isPresent()) {
            Task existingTask = optionalTask.get();
            existingTask.setTitle(taskDetails.getTitle());
            existingTask.setDescription(taskDetails.getDescription());
            existingTask.setStatus(taskDetails.getStatus());
            return taskRepository.save(existingTask);
        }
        return null;
    }
    
    // UPDATE - Partial update (status only)
    public Task updateTaskStatus(Long id, TaskStatus status) {
        Optional<Task> optionalTask = getTaskById(id);
        
        if (optionalTask.isPresent()) {
            Task existingTask = optionalTask.get();
            existingTask.setStatus(status);
            return taskRepository.save(existingTask);
        }
        return null;
    }
    
    // DELETE
    public boolean deleteTask(Long id) {
        Optional<Task> optionalTask = getTaskById(id);
        
        if (optionalTask.isPresent()) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
