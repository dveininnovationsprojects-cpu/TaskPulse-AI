package com.nexora.taskpulseai.service;

import com.nexora.taskpulseai.dto.BlockerRequestDTO;
import com.nexora.taskpulseai.model.*;
import com.nexora.taskpulseai.repository.BlockerRepository;
import com.nexora.taskpulseai.repository.TaskRepository;
import com.nexora.taskpulseai.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BlockerServiceTest {

    @Mock
    private BlockerRepository blockerRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ActivityEventService activityEventService;

    @InjectMocks
    private BlockerService blockerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void reportBlocker_Success() {
        BlockerRequestDTO dto = new BlockerRequestDTO();
        dto.setTaskId(1L);
        dto.setReportedById(2L);
        dto.setReason("External API Down");

        Task task = new Task();
        task.setId(1L);
        task.setStatus(TaskStatus.IN_PROGRESS);

        User reporter = new User();
        reporter.setId(2L);

        Blocker blocker = new Blocker();
        blocker.setId(10L);
        blocker.setTask(task);
        blocker.setReportedBy(reporter);
        blocker.setReason("External API Down");
        blocker.setStatus(BlockerStatus.ACTIVE);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(2L)).thenReturn(Optional.of(reporter));
        when(blockerRepository.save(any(Blocker.class))).thenReturn(blocker);

        Blocker reported = blockerService.reportBlocker(dto);

        assertNotNull(reported);
        assertEquals(BlockerStatus.ACTIVE, reported.getStatus());
        assertEquals("External API Down", reported.getReason());
        assertEquals(TaskStatus.BLOCKED, task.getStatus()); // Verify status transition of the task
        verify(taskRepository, times(1)).save(task);
        verify(blockerRepository, times(1)).save(any(Blocker.class));
    }

    @Test
    void resolveBlocker_Success() {
        Task task = new Task();
        task.setId(1L);
        task.setStatus(TaskStatus.BLOCKED);

        Blocker blocker = new Blocker();
        blocker.setId(10L);
        blocker.setTask(task);
        blocker.setStatus(BlockerStatus.ACTIVE);

        when(blockerRepository.findById(10L)).thenReturn(Optional.of(blocker));
        when(blockerRepository.save(any(Blocker.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Blocker resolved = blockerService.resolveBlocker(10L);

        assertNotNull(resolved);
        assertEquals(BlockerStatus.RESOLVED, resolved.getStatus());
        assertNotNull(resolved.getResolvedAt());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus()); // Verify status transition of the task
        verify(taskRepository, times(1)).save(task);
        verify(blockerRepository, times(1)).save(blocker);
    }
}
