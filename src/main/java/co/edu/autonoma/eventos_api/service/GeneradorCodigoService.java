package co.edu.autonoma.eventos_api.service;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.Random;

@Service
public class GeneradorCodigoService {

    private static final String ALFABETO = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private final Random random = new SecureRandom();


    public String generarCodigoUnico() {
        StringBuilder sb = new StringBuilder("EVT-");
        for (int i = 0; i < 6; i++) {
            sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }
}