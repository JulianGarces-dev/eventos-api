package co.edu.autonoma.eventos_api.service;

import co.edu.autonoma.eventos_api.dto.AsistenciaRequest;
import co.edu.autonoma.eventos_api.dto.AsistenciaResponse;
import co.edu.autonoma.eventos_api.model.AsistenciaEntity;
import co.edu.autonoma.eventos_api.model.EstadoEvento;
import co.edu.autonoma.eventos_api.model.EstadoRegistro;
import co.edu.autonoma.eventos_api.model.RegistroEntity;
import co.edu.autonoma.eventos_api.repository.AsistenciaRepository;
import co.edu.autonoma.eventos_api.repository.RegistroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final RegistroRepository registroRepository;

    public AsistenciaService(AsistenciaRepository asistenciaRepository,
                             RegistroRepository registroRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.registroRepository = registroRepository;
    }

    @Transactional
    public AsistenciaResponse realizarCheckIn(AsistenciaRequest request) {
        RegistroEntity registro = registroRepository.findByCodigo(request.getCodigoRegistro())
                .orElseThrow(() -> new RuntimeException("Código de registro no válido o inexistente."));

        if (registro.getEstado() == EstadoRegistro.CANCELADO) {
            throw new IllegalStateException("No se puede realizar check-in a un registro CANCELADO.");
        }

        // RN-05: La asistencia solo se permite mientras el evento está activo
        if (registro.getEvento().getEstado() != EstadoEvento.ACTIVO) {
            throw new IllegalStateException("RN-05: La asistencia solo se permite mientras el evento está ACTIVO.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        if (ahora.isAfter(registro.getEvento().getFechaFin())) {
            throw new IllegalStateException("RN-05: El evento ya ha finalizado.");
        }

        // RN-02: Un registro solo puede producir una asistencia
        if (asistenciaRepository.existsByRegistroId(registro.getId())) {
            throw new IllegalStateException("RN-02: Ya se ha registrado la asistencia para este código previamente.");
        }

        AsistenciaEntity asistencia = new AsistenciaEntity(registro, request.getRegistradoPor());
        AsistenciaEntity guardada = asistenciaRepository.save(asistencia);

        return new AsistenciaResponse(
                guardada.getId(),
                registro.getCodigo(),
                registro.getNombreAsistente(),
                guardada.getFechaCheckIn(),
                guardada.getRegistradoPor()
        );
    }
}