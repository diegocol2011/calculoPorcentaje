package co.com.tenpo.controller;

import co.com.tenpo.model.dto.CalculationRequest;
import co.com.tenpo.model.dto.CalculationResponse;
import co.com.tenpo.model.useCase.ICalculationService;
import co.com.tenpo.model.useCase.IHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CalculationControllerTest {

    @Mock
    private ICalculationService calculationService;

    @Mock
    private IHistoryService historyService;

    @InjectMocks
    private CalculationController calculationController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCalculate_Success() {
        // Arrange
        CalculationRequest request = new CalculationRequest(10.0, 20.0);
        double percentage = 10.0;
        double expectedResult = 33.0;

        when(calculationService.refreshPercentage()).thenReturn(percentage);
        when(calculationService.calculateWithPercentage(10, 20, percentage)).thenReturn(expectedResult);

        // Act
        ResponseEntity<CalculationResponse> response = calculationController.calculate(request);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(expectedResult, response.getBody().result());
        assertEquals(percentage, response.getBody().percentageUsed());
        verify(historyService, times(1)).saveAsync(any(), any(), any(), isNull());
    }

    @Test
    void testCalculate_FallbackToCache() {
        // Arrange
        CalculationRequest request = new CalculationRequest(10.0, 20.0);
        double percentage = 5.0;

        when(calculationService.refreshPercentage()).thenThrow(new RuntimeException("Service down"));
        when(calculationService.getCachedPercentageOnDemand()).thenReturn(percentage);
        when(calculationService.calculateWithPercentage(10, 20, percentage)).thenReturn(31.5);

        // Act
        ResponseEntity<CalculationResponse> response = calculationController.calculate(request);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(percentage, response.getBody().percentageUsed());
        verify(historyService).saveAsync(any(), any(), any(), isNull());
    }

    @Test
    void testCalculate_NoPercentageAvailable() {
        // Arrange
        CalculationRequest request = new CalculationRequest(10.0, 20.0);

        when(calculationService.refreshPercentage()).thenThrow(new RuntimeException("Service down"));
        when(calculationService.getCachedPercentageOnDemand()).thenThrow(new RuntimeException("Cache empty"));

        // Act
        ResponseEntity<CalculationResponse> response = calculationController.calculate(request);

        // Assert
        assertEquals(503, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertNull(response.getBody().percentageUsed());
        assertNull(response.getBody().result());
        verify(historyService).saveAsync(any(), any(), isNull(), any());
    }
}
