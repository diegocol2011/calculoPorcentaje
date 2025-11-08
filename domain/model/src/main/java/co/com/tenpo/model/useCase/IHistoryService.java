package co.com.tenpo.model.useCase;

import co.com.tenpo.model.entities.CallHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IHistoryService {
    void saveAsync(String endpoint, Object parameters, Object response, String error);
    Page<CallHistory> getHistory(Pageable pageable);
}
