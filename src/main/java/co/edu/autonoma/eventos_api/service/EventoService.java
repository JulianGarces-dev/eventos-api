package co.edu.autonoma.eventos_api.service;

import co.edu.autonoma.eventos_api.dto.*;
import co.edu.autonoma.eventos_api.model.EstadoEvento;
import co.edu.autonoma.eventos_api.model.EstadoRegistro;
import co.edu.autonoma.eventos_api.model.EventoEntity;
import co.edu.autonoma.eventos_api.repository.AsistenciaRepository;
import co.edu.autonoma.eventos_api.repository.EventoRepository;
import co.edu.autonoma.eventos_api.repository.RegistroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final RegistroRepository registroRepository;
    private final AsistenciaRepository asistenciaRepository;

    public EventoService(EventoRepository eventoRepository,
                         RegistroRepository registroRepository,
                         AsistenciaRepository asistenciaRepository) {
        this.eventoRepository = eventoRepository;
        this.registroRepository = registroRepository;
        this.asistenciaRepository = asistenciaRepository;
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> listarEventos() {
        return eventoRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public EventoResponse crearEvento(EventoRequest request) {
        if (request.getAforoMaximo() == null || request.getAforoMaximo() <= 0) {
            throw new IllegalArgumentException("El aforo máximo debe ser mayor a cero.");
        }
        EventoEntity evento = new EventoEntity(
                request.getTitulo(),
                request.getDescripcion(),
                request.getAforoMaximo(),
                request.getFechaInicio(),
                request.getFechaFin()
        );
        EventoEntity guardado = eventoRepository.save(evento);
        return mapearAResponse(guardado);
    }

    @Transactional
    public EventoResponse actualizarEvento(Long id, EventoUpdateRequest request) {
        EventoEntity evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado con ID: " + id));

        // Validación: Reemplaza configuración del evento únicamente antes de abrirlo (en estado BORRADOR)
        if (evento.getEstado() != EstadoEvento.BORRADOR) {
            throw new IllegalStateException("Solo se puede modificar la configuración del evento cuando está en estado BORRADOR.");
        }

        evento.setTitulo(request.getTitulo());
        evento.setDescripcion(request.getDescripcion());
        evento.setAforoMaximo(request.getAforoMaximo());
        evento.setFechaInicio(request.getFechaInicio());
        evento.setFechaFin(request.getFechaFin());

        return mapearAResponse(eventoRepository.save(evento));
    }

    @Transactional
    public EventoResponse cambiarEstado(Long id, EstadoEvento nuevoEstado) {
        EventoEntity evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado con ID: " + id));

        evento.setEstado(nuevoEstado);
        return mapearAResponse(eventoRepository.save(evento));
    }


    @Transactional(readOnly = true)
    public EstadisticasResponse obtenerEstadisticas(Long eventoId) {
        EventoEntity evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado con ID: " + eventoId));

        long confirmados = registroRepository.countByEventoIdAndEstado(eventoId, EstadoRegistro.CONFIRMADO);
        long asistencias = asistenciaRepository.countAsistenciasByEventoId(eventoId);

        return new EstadisticasResponse(eventoId, evento.getAforoMaximo(), confirmados, asistencias);
    }

    private EventoResponse mapearAResponse(EventoEntity entity) {
        return new EventoResponse(
                entity.getId(),
                entity.getTitulo(),
                entity.getDescripcion(),
                entity.getAforoMaximo(),
                entity.getFechaInicio(),
                entity.getFechaFin(),
                entity.getEstado()
        );
    }
}
