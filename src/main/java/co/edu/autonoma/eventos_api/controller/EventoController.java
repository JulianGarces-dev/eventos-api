package co.edu.autonoma.eventos_api.controller;

import co.edu.autonoma.eventos_api.dto.EstadoEventoUpdateRequest;
import co.edu.autonoma.eventos_api.dto.EstadisticasResponse;
import co.edu.autonoma.eventos_api.dto.EventoRequest;
import co.edu.autonoma.eventos_api.dto.EventoResponse;
import co.edu.autonoma.eventos_api.dto.EventoUpdateRequest;
import co.edu.autonoma.eventos_api.service.EventoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @GetMapping
    public ResponseEntity<List<EventoResponse>> listar() {
        return ResponseEntity.ok(eventoService.listarEventos());
    }

    @PostMapping
    public ResponseEntity<EventoResponse> crear(@RequestBody EventoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.crearEvento(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventoResponse> actualizar(@PathVariable Long id, @RequestBody EventoUpdateRequest request) {
        return ResponseEntity.ok(eventoService.actualizarEvento(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<EventoResponse> cambiarEstado(@PathVariable Long id, @RequestBody EstadoEventoUpdateRequest request) {
        return ResponseEntity.ok(eventoService.cambiarEstado(id, request.getEstado()));
    }

    @GetMapping("/{id}/estadisticas")
    public ResponseEntity<EstadisticasResponse> obtenerEstadisticas(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.obtenerEstadisticas(id));
    }
}