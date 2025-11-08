package co.com.tenpo.usecase.service;

import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class PercentageClient {

    private final Random rnd = new Random();

    /**
     * Simula llamada a servicio externo que devuelve un porcentaje (e.g., 10 = 10%)
     * Puede simular fallo lanzando RuntimeException aleatoriamente.
     */
    public double fetchPercentage() {
        if (rnd.nextInt(10) < 2) {
            throw new RuntimeException("External percentage service failed");
        }
        // Return a percent between 5 and 20
        return 5.0 + rnd.nextDouble() * 15.0;
    }
}
