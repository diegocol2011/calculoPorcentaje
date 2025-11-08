package co.com.tenpo.usecase.service;


import co.com.tenpo.model.useCase.ICalculationService;
import co.com.tenpo.usecase.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CalculationService implements ICalculationService {

    private final PercentageClient percentageClient;

    public static final String CACHE = "percentageCache";

    @Override
    @Cacheable(value = CACHE)
    public Double getCachedPercentageOnDemand() {
        try {
            return percentageClient.fetchPercentage();
        } catch (RuntimeException ex) {
            throw new ExternalServiceException("Failed to fetch percentage", ex);
        }
    }

    @Override
    @CachePut(value = CACHE)
    public Double refreshPercentage() {
        return percentageClient.fetchPercentage();
    }

    @Override
    public double calculateWithPercentage(double num1, double num2, Double percentage) {
        double sum = num1 + num2;
        return sum + (sum * (percentage / 100.0));
    }
}
