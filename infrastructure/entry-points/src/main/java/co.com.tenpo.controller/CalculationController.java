package co.com.tenpo.controller;

import co.com.tenpo.model.dto.CalculationRequest;
import co.com.tenpo.model.dto.CalculationResponse;
import co.com.tenpo.model.useCase.ICalculationService;
import co.com.tenpo.model.useCase.IHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CalculationController {

    private final ICalculationService calculationService;
    private final IHistoryService historyService;

    @PostMapping("/calculate")
    public ResponseEntity<CalculationResponse> calculate(@Valid @RequestBody CalculationRequest req) {
        double num1 = req.num1();
        double num2 = req.num2();

        Double percentage = null;
        double result;
        String error = null;

        try {
            percentage = calculationService.refreshPercentage();
        } catch (Exception ex) {
            try {
                percentage = calculationService.getCachedPercentageOnDemand();
            } catch (Exception e2) {
                error = "No percentage available (external service failed and cache empty)";
            }
        }

        if (percentage == null) {
            historyService.saveAsync("/api/calculate", req, null, error);
            return ResponseEntity.status(503).body(new CalculationResponse(num1, num2, null, null));
        }

        result = calculationService.calculateWithPercentage(num1, num2, percentage);
        CalculationResponse resp = new CalculationResponse(num1, num2, percentage, result);

        historyService.saveAsync("/api/calculate", req, resp, null);

        return ResponseEntity.ok(resp);
    }
}
