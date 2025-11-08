package co.com.tenpo.controller;

import co.com.tenpo.model.entities.CallHistory;
import co.com.tenpo.model.useCase.IHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HistoryControllerTest {

    @Mock
    private IHistoryService historyService;

    @InjectMocks
    private HistoryController historyController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getHistory_ShouldReturnPagedResults() {
        // Arrange
        CallHistory history = new CallHistory();
        history.setId(1L);
        history.setEndpoint("/api/calculate");
        history.setParameters("{\"num1\":10,\"num2\":5}");
        history.setResponse("{\"result\":15}");
        history.setTimestamp(OffsetDateTime.now());

        Page<CallHistory> mockPage = new PageImpl<>(List.of(history));
        when(historyService.getHistory(PageRequest.of(0, 10))).thenReturn(mockPage);

        // Act
        Page<CallHistory> result = historyController.getHistory(0, 10);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("/api/calculate", result.getContent().getFirst().getEndpoint());

        verify(historyService, times(1)).getHistory(PageRequest.of(0, 10));
    }

    @Test
    void getHistory_ShouldReturnEmptyPage_WhenNoRecords() {
        // Arrange
        Page<CallHistory> emptyPage = new PageImpl<>(List.of());
        when(historyService.getHistory(PageRequest.of(1, 5))).thenReturn(emptyPage);

        // Act
        Page<CallHistory> result = historyController.getHistory(1, 5);

        // Assert
        assertTrue(result.isEmpty());
        verify(historyService, times(1)).getHistory(PageRequest.of(1, 5));
    }
}
