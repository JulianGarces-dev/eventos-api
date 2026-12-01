package co.edu.autonoma.eventos_api.service;

import co.edu.autonoma.eventos_api.dto.RegistroRequest;
import co.edu.autonoma.eventos_api.dto.RegistroResponse;
import co.edu.autonoma.eventos_api.model.EstadoEvento;
import co.edu.autonoma.eventos_api.model.EstadoRegistro;
import co.edu.autonoma.eventos_api.model.EventoEntity;
import co.edu.autonoma.eventos_api.model.RegistroEntity;
import co.edu.autonoma.eventos_api.repository.EventoRepository;
import co.edu.autonoma.eventos_api.repository.RegistroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {

    private final RegistroRepository registroRepository;
    private final EventoRepository eventoRepository;
    private final GeneradorCodigoService generadorCodigoService;

    public RegistroService(RegistroRepository registroRepository,
                           EventoRepository eventoRepository,
                           GeneradorCodigoService generadorCodigoService) {
        this.registroRepository = registroRepository;
        this.eventoRepository = eventoRepository;
        this.generadorCodigoService = generadorCodigoService;
    }

    @Transactional
    public RegistroResponse crearRegistro(RegistroRequest request) {
        EventoEntity evento = eventoRepository.findById(request.getEventoId())
                .orElseThrow(() -> new RuntimeException("Evento no encontrado."));

        // RN-03: Un evento CERRADO no admite nuevos registros
        if (evento.getEstado() == EstadoEvento.CERRADO || evento.getEstado() == EstadoEvento.CANCELADO) {
            throw new IllegalStateException("RN-03: El evento está CERRADO y no admite nuevos registros.");
        }

        // RN-01: Los registros confirmados no pueden superar el aforo máximo
        long confirmados = registroRepository.countByEventoIdAndEstado(evento.getId(), EstadoRegistro.CONFIRMADO);
        if (confirmados >= evento.getAforoMaximo()) {
            throw new IllegalStateException("RN-01: Se ha alcanzado el aforo máximo permitido para este evento.");
        }

        // RN-04: Generar código único y no secuencial
        String codigo;
        do {
            codigo = generadorCodigoService.generarCodigoUnico();
        } while (registroRepository.existsByCodigo(codigo));

        RegistroEntity registro = new RegistroEntity(
                codigo,
                evento,
                request.getTipoEntrada(),
                request.getNombreAsistente(),
                request.getEmailAsistente()
        );

        RegistroEntity guardado = registroRepository.save(registro);
        return mapearAResponse(guardado);
    }

    @Transactional
    public void cancelarRegistro(Long id) {
        RegistroEntity registro = registroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro no encontrado con ID: " + id));

        registro.setEstado(EstadoRegistro.CANCELADO);
        registroRepository.save(registro);
    }

    private RegistroResponse mapearAResponse(RegistroEntity entity) {
        return new RegistroResponse(
                entity.getId(),
                entity.getCodigo(),
                entity.getEvento().getId(),
                entity.getTipoEntrada(),
                entity.getNombreAsistente(),
                entity.getEmailAsistente(),
                entity.getEstado(),
                entity.getFechaRegistro()
        );
    }
}
