package cl.laboratoriodental.model.interfaces;

import java.time.LocalDateTime;

/** Contrato para registrar eventos cronológicos asociados a un trabajo. */
public interface Trazable
{
    void registrarEvento(String descripcion, LocalDateTime fecha);
}
