package co.com.tenpo.usecase.service;

import co.com.tenpo.model.entities.CallHistory;
import co.com.tenpo.model.gateways.CallHistoryRepository;
import co.com.tenpo.model.useCase.IHistoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class HistoryService implements IHistoryService {

    private final CallHistoryRepository repository;
    private final ObjectMapper objectMapper;

    @Async
    @Override
    public void saveAsync(String endpoint, Object parameters, Object response, String error) {
        saveInTransaction(endpoint, parameters, response, error);
    }

    @Transactional
    public void saveInTransaction(String endpoint, Object parameters, Object response, String error) {
        CallHistory callHistory = new CallHistory();
        callHistory.setTimestamp(OffsetDateTime.now());
        callHistory.setEndpoint(endpoint);
        try {
            callHistory.setParameters(objectMapper.writeValueAsString(parameters));
        } catch (JsonProcessingException e) {
            callHistory.setParameters("<unserializable>");
        }
        try {
            callHistory.setResponse(response == null ? null : objectMapper.writeValueAsString(response));
        } catch (JsonProcessingException e) {
            callHistory.setResponse("<unserializable>");
        }
        callHistory.setError(error);
        repository.save(callHistory);
    }

    @Override
    public Page<CallHistory> getHistory(Pageable pageable) {
        return repository.findAll(pageable);
    }
}
