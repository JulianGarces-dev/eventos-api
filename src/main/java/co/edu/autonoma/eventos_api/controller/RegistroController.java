package co.edu.autonoma.eventos_api.controller;

import co.edu.autonoma.eventos_api.dto.RegistroRequest;
import co.edu.autonoma.eventos_api.dto.RegistroResponse;
import co.edu.autonoma.eventos_api.service.RegistroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @PostMapping
    public ResponseEntity<RegistroResponse> registrarAsistente(@RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(registroService.crearRegistro(request));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelarRegistro(@PathVariable Long id) {
        registroService.cancelarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
