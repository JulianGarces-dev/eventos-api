package co.edu.autonoma.eventos_api.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class EventoEntityTest {

    @Test
    void constructor_eventoNuevo_iniciaEnEstadoBorrador() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 9, 0);
        LocalDateTime fin = LocalDateTime.of(2026, 12, 10, 17, 0);

        // Act
        EventoEntity evento = new EventoEntity(
                "Congreso Ingeniería",
                "Evento académico anual",
                150,
                inicio,
                fin
        );

        // Assert
        assertThat(evento.getTitulo()).isEqualTo("Congreso Ingeniería");
        assertThat(evento.getAforoMaximo()).isEqualTo(150);
        assertThat(evento.getEstado()).isEqualTo(EstadoEvento.BORRADOR);
    }
}