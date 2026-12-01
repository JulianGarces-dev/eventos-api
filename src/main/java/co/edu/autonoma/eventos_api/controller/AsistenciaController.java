package co.edu.autonoma.eventos_api.controller;

import co.edu.autonoma.eventos_api.dto.AsistenciaRequest;
import co.edu.autonoma.eventos_api.dto.AsistenciaResponse;
import co.edu.autonoma.eventos_api.service.AsistenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    public AsistenciaController(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    @PostMapping("/check-in")
    public ResponseEntity<AsistenciaResponse> realizarCheckIn(@RequestBody AsistenciaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(asistenciaService.realizarCheckIn(request));
    }
}