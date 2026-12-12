package cl.laboratoriodental.model;

import java.time.LocalDateTime;

/** Registro inmutable de un acontecimiento en el historial de un trabajo. */
public class EventoTrabajo
{
    private final String descripcion;
    private final LocalDateTime fecha;

    public EventoTrabajo(String descripcion, LocalDateTime fecha)
    {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del evento no puede estar vacía.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del evento es obligatoria.");
        }
        this.descripcion = descripcion.trim();
        this.fecha = fecha;
    }

    public String getDescripcion()
    {
        return descripcion;
    }

    public LocalDateTime getFecha()
    {
        return fecha;
    }
}
