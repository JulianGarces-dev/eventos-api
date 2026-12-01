package co.edu.autonoma.eventos_api.service;

import co.edu.autonoma.eventos_api.dto.EstadisticasResponse;
import co.edu.autonoma.eventos_api.dto.EventoRequest;
import co.edu.autonoma.eventos_api.dto.EventoResponse;
import co.edu.autonoma.eventos_api.model.EstadoEvento;
import co.edu.autonoma.eventos_api.model.EstadoRegistro;
import co.edu.autonoma.eventos_api.model.EventoEntity;
import co.edu.autonoma.eventos_api.repository.AsistenciaRepository;
import co.edu.autonoma.eventos_api.repository.EventoRepository;
import co.edu.autonoma.eventos_api.repository.RegistroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private RegistroRepository registroRepository;

    @Mock
    private AsistenciaRepository asistenciaRepository;

    @InjectMocks
    private EventoService eventoService;

    // Misión 5: Camino feliz de buscar/consultar por ID
    @Test
    void obtenerEstadisticas_eventoExistente_devuelveEstadisticas() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 9, 0);
        LocalDateTime fin = LocalDateTime.of(2026, 12, 10, 17, 0);
        EventoEntity evento = new EventoEntity("Congreso Ingeniería", "Evento anual", 150, inicio, fin);

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(registroRepository.countByEventoIdAndEstado(1L, EstadoRegistro.CONFIRMADO)).thenReturn(80L);
        when(asistenciaRepository.countAsistenciasByEventoId(1L)).thenReturn(65L);

        // Act
        EstadisticasResponse respuesta = eventoService.obtenerEstadisticas(1L);

        // Assert
        assertThat(respuesta.getEventoId()).isEqualTo(1L);
        assertThat(respuesta.getAforoMaximo()).isEqualTo(150);
        assertThat(respuesta.getRegistrosConfirmados()).isEqualTo(80L);
        assertThat(respuesta.getAsistencias()).isEqualTo(65L);
    }

    // Misión 6: Camino de error cuando el recurso no existe
    @Test
    void obtenerEstadisticas_eventoInexistente_lanzaExcepcion() {
        // Arrange
        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        RuntimeException error = assertThrows(RuntimeException.class,
                () -> eventoService.obtenerEstadisticas(99L));

        // Assert
        assertThat(error.getMessage()).contains("99");
    }

    // Misión 7: Prueba de regla de negocio (crear evento válido inicia en BORRADOR)
    @Test
    void crearEvento_conAforoValido_guardaYQuedaEnBorrador() {
        // Arrange
        EventoRequest request = new EventoRequest();
        request.setTitulo("Hackathon");
        request.setDescripcion("Reto de código");
        request.setAforoMaximo(100);
        request.setFechaInicio(LocalDateTime.of(2026, 12, 15, 8, 0));
        request.setFechaFin(LocalDateTime.of(2026, 12, 15, 12, 0));

        when(eventoRepository.save(any(EventoEntity.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        // Act
        EventoResponse respuesta = eventoService.crearEvento(request);

        // Assert
        assertThat(respuesta.getTitulo()).isEqualTo("Hackathon");
        assertThat(respuesta.getAforoMaximo()).isEqualTo(100);
        assertThat(respuesta.getEstado()).isEqualTo(EstadoEvento.BORRADOR);
    }

    // Misión 7 (Regla de negocio negativa): Aforo <= 0 lanza excepción y nunca guarda
    @Test
    void crearEvento_conAforoCeroONegativo_lanzaExcepcionYNoGuarda() {
        // Arrange
        EventoRequest request = new EventoRequest();
        request.setTitulo("Hackathon");
        request.setDescripcion("Reto de código");
        request.setAforoMaximo(0);
        request.setFechaInicio(LocalDateTime.of(2026, 12, 15, 8, 0));
        request.setFechaFin(LocalDateTime.of(2026, 12, 15, 12, 0));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> eventoService.crearEvento(request));
        verify(eventoRepository, never()).save(any());
    }

    // Misión 8: Verificar interacciones con verify() y never()
    @Test
    void cambiarEstado_eventoExistente_actualizaYGuardaEnRepositorio() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 9, 0);
        LocalDateTime fin = LocalDateTime.of(2026, 12, 10, 17, 0);
        EventoEntity evento = new EventoEntity("Congreso", "Desc", 100, inicio, fin);

        when(eventoRepository.findById(3L)).thenReturn(Optional.of(evento));
        when(eventoRepository.save(any(EventoEntity.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        // Act
        EventoResponse respuesta = eventoService.cambiarEstado(3L, EstadoEvento.ACTIVO);

        // Assert
        assertThat(respuesta.getEstado()).isEqualTo(EstadoEvento.ACTIVO);
        verify(eventoRepository).save(evento);
    }

    @Test
    void cambiarEstado_eventoInexistente_noGuardaNada() {
        // Arrange
        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class,
                () -> eventoService.cambiarEstado(99L, EstadoEvento.ACTIVO));
        verify(eventoRepository, never()).save(any());
    }
}
