package co.com.tenpo.model.useCase;

public interface ICalculationService {
    Double getCachedPercentageOnDemand();
    Double refreshPercentage();
    double calculateWithPercentage(double num1, double num2, Double percentage);
}
