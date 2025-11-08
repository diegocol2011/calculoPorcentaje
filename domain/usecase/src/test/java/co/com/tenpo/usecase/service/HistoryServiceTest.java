package co.com.tenpo.usecase.service;

import co.com.tenpo.model.entities.CallHistory;
import co.com.tenpo.model.gateways.CallHistoryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HistoryServiceTest {

    private CallHistoryRepository repository;
    private ObjectMapper objectMapper;
    private HistoryService historyService;

    @BeforeEach
    void setUp() {
        repository = mock(CallHistoryRepository.class);
        objectMapper = spy(new ObjectMapper());
        historyService = new HistoryService(repository, objectMapper);
    }

    @Test
    void saveInTransaction_ShouldSerializeObjectsAndSave() {

        // Clases dummy para pruebas
        record TestParam(String name, int value) {}
        record TestResponse(String status) {}

        // Arrange
        String endpoint = "/api/test";
        Object params = new TestParam("foo", 42);
        Object response = new TestResponse("ok");
        String error = null;

        // Act
        historyService.saveInTransaction(endpoint, params, response, error);

        // Assert
        ArgumentCaptor<CallHistory> captor = ArgumentCaptor.forClass(CallHistory.class);
        verify(repository).save(captor.capture());

        CallHistory saved = captor.getValue();
        assertEquals(endpoint, saved.getEndpoint());
        assertTrue(saved.getParameters().contains("foo"));
        assertTrue(saved.getResponse().contains("ok"));
        assertNull(saved.getError());
        assertNotNull(saved.getTimestamp());
    }

    @Test
    void saveInTransaction_ShouldHandleJsonProcessingExceptionGracefully() throws JsonProcessingException {
        // Arrange
        ObjectMapper brokenMapper = mock(ObjectMapper.class);
        when(brokenMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("boom") {});
        HistoryService service = new HistoryService(repository, brokenMapper);

        // Act
        service.saveInTransaction("/api/error", new Object(), new Object(), "err");

        // Assert
        ArgumentCaptor<CallHistory> captor = ArgumentCaptor.forClass(CallHistory.class);
        verify(repository).save(captor.capture());

        CallHistory saved = captor.getValue();
        assertEquals("<unserializable>", saved.getParameters());
        assertEquals("<unserializable>", saved.getResponse());
        assertEquals("err", saved.getError());
    }

    @Test
    void getHistory_ShouldDelegateToRepository() {
        // Arrange
        PageRequest pageable = PageRequest.of(0, 5);
        Page<CallHistory> page = new PageImpl<>(List.of(new CallHistory()));
        when(repository.findAll(pageable)).thenReturn(page);

        // Act
        Page<CallHistory> result = historyService.getHistory(pageable);

        // Assert
        assertEquals(1, result.getContent().size());
        verify(repository, times(1)).findAll(pageable);
    }
}
