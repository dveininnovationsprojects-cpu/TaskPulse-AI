package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.WorkLogRequestDTO;
import com.nexora.taskpulseai.model.Task;
import com.nexora.taskpulseai.model.User;
import com.nexora.taskpulseai.model.WorkLog;
import com.nexora.taskpulseai.repository.TaskRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import com.nexora.taskpulseai.repository.WorkLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WorkLogServiceTest {

    @Mock
    private WorkLogRepository workLogRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WorkLogService workLogService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void logWork_Success() {
        WorkLogRequestDTO dto = new WorkLogRequestDTO();
        dto.setTaskId(1L);
        dto.setUserId(2L);
        dto.setLoggedHours(4.5);
        dto.setLogDate(LocalDate.now());
        dto.setDescription("Implemented Unit Tests");

        Task task = new Task();
        task.setId(1L);
        task.setActualHours(5.0); // Existing actual hours

        User user = new User();
        user.setId(2L);

        WorkLog workLog = new WorkLog();
        workLog.setId(10L);
        workLog.setTask(task);
        workLog.setUser(user);
        workLog.setLoggedHours(4.5);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(workLogRepository.save(any(WorkLog.class))).thenReturn(workLog);

        WorkLog created = workLogService.logWork(dto);

        assertNotNull(created);
        assertEquals(4.5, created.getLoggedHours());
        assertEquals(9.5, task.getActualHours()); // Verify actual hours is accumulated (5.0 + 4.5)
        verify(taskRepository, times(1)).save(task);
        verify(workLogRepository, times(1)).save(any(WorkLog.class));
    }
}
