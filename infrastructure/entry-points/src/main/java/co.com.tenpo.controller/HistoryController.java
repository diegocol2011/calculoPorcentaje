package co.com.tenpo.controller;

import co.com.tenpo.model.entities.CallHistory;
import co.com.tenpo.model.useCase.IHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HistoryController {

    private final IHistoryService historyService;

    @GetMapping("/history")
    public Page<CallHistory> getHistory(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return historyService.getHistory(PageRequest.of(page, size));
    }
}
