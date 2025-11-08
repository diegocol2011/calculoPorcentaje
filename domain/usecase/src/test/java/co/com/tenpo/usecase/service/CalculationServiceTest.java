package co.com.tenpo.usecase.service;

import co.com.tenpo.model.useCase.ICalculationService;
import co.com.tenpo.usecase.exception.ExternalServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CalculationServiceTest {

    private PercentageClient percentageClient;
    private ICalculationService calculationService;

    @BeforeEach
    void setUp() {
        percentageClient = mock(PercentageClient.class);
        calculationService = new CalculationService(percentageClient);
    }

    @Test
    void getCachedPercentageOnDemand_ShouldReturnPercentage_WhenExternalServiceSucceeds() {
        // Arrange
        when(percentageClient.fetchPercentage()).thenReturn(15.0);

        // Act
        Double result = calculationService.getCachedPercentageOnDemand();

        // Assert
        assertEquals(15.0, result);
        verify(percentageClient, times(1)).fetchPercentage();
    }

    @Test
    void getCachedPercentageOnDemand_ShouldThrowExternalServiceException_WhenExternalServiceFails() {
        // Arrange
        when(percentageClient.fetchPercentage()).thenThrow(new RuntimeException("Service down"));

        // Act & Assert
        ExternalServiceException ex = assertThrows(
                ExternalServiceException.class,
                () -> calculationService.getCachedPercentageOnDemand()
        );

        assertTrue(ex.getMessage().contains("Failed to fetch percentage"));
        verify(percentageClient, times(1)).fetchPercentage();
    }

    @Test
    void refreshPercentage_ShouldAlwaysFetchFromExternalService() {
        // Arrange
        when(percentageClient.fetchPercentage()).thenReturn(20.0);

        // Act
        Double result = calculationService.refreshPercentage();

        // Assert
        assertEquals(20.0, result);
        verify(percentageClient, times(1)).fetchPercentage();
    }

    @Test
    void calculateWithPercentage_ShouldCalculateCorrectly() {
        // Arrange
        double num1 = 100.0;
        double num2 = 50.0;
        double percentage = 10.0;

        // Act
        double result = calculationService.calculateWithPercentage(num1, num2, percentage);

        // Assert
        assertEquals(165.0, result);
    }
}
