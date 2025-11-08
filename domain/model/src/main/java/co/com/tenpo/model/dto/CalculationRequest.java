package co.com.tenpo.model.dto;

import jakarta.validation.constraints.NotNull;

public record CalculationRequest(@NotNull Double num1, @NotNull Double num2) {}
