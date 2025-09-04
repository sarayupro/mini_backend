package com.example.todo.Service;

import com.example.todo.entity.Task;
import com.example.todo.repository.TaskRepository;
import com.example.todo.service.TaskService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TaskServiceTest {

	@Autowired
    private TaskRepository taskRepository;
	
	@Autowired
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        taskService = new TaskService(taskRepository);
    }

    @Test
    void testCreateTask() {
        Task task = new Task();
        task.setTitle("Test Task");
        task.setDescription("Test Description");
        task.setStatus("PENDING");
        task.setCreatedAt(LocalDateTime.now());

        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.createTask(task);
        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void testGetAllTasks() {
        Task task1 = new Task();
        task1.setTitle("Task 1");
        task1.setDescription("Desc 1");

        Task task2 = new Task();
        task2.setTitle("Task 2");
        task2.setDescription("Desc 2");

        List<Task> tasks = Arrays.asList(task1, task2);
        when(taskRepository.findAll()).thenReturn(tasks);

        List<Task> result = taskService.getAllTasks();
        assertEquals(2, result.size());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void testGetTaskById_Found() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Task");
        task.setDescription("Desc");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);
        assertNotNull(result);
        assertEquals("Task", result.getTitle());
    }

    @Test
    void testGetTaskById_NotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        Task result = taskService.getTaskById(1L);
        assertNull(result);
    }

    @Test
    void testUpdateTask_Found() {
        Task existing = new Task();
        existing.setId(1L);
        existing.setTitle("Old Title");
        existing.setDescription("Old Desc");
        existing.setStatus("PENDING");

        Task updated = new Task();
        updated.setTitle("New Title");
        updated.setDescription("New Desc");
        updated.setStatus("COMPLETED");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenReturn(existing);

        Task result = taskService.updateTask(1L, updated);
        assertEquals("New Title", result.getTitle());
        assertEquals("New Desc", result.getDescription());
        assertEquals("COMPLETED", result.getStatus());
    }

    @Test
    void testUpdateTask_NotFound() {
        Task updated = new Task();
        updated.setTitle("New Title");
        updated.setDescription("New Desc");
        updated.setStatus("COMPLETED");

        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        Task result = taskService.updateTask(1L, updated);
        assertNull(result);
    }

    @Test
    void testDeleteTask() {
        doNothing().when(taskRepository).deleteById(1L);

        taskService.deleteTask(1L);
        verify(taskRepository, times(1)).deleteById(1L);
    }
}
