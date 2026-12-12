package cl.laboratoriodental.model;

import cl.laboratoriodental.model.constants.TipoProceso;

import java.time.LocalDateTime;

/**
* Representa una actividad o proceso realizado durante la elaboración
* de un trabajo dental.
* <p>
* Almacena información sobre el tipo de proceso, su descripción,
* fecha de inicio, fecha de término y trabajador responsable.
* <p>
* Permite actualizar la descripción, asignar un responsable y finalizar
* la actividad registrando su fecha de término.
**/
public class ActividadTrabajo
{
    private final LocalDateTime fechaInicio;
    private final TipoProceso tipoProceso;
    private LocalDateTime fechaTermino;
    private Trabajador responsable;
    private String descripcion;

/**
* Constructor -> Crear nueva actividad de con su tipo de proceso,
* descripción, fecha de inicio y trabajador responsable.
* @param TipoProceso tipoProceso -> Tipo de proceso que se realizará.
* @param String descripcion -> Descripción de la actividad.
* @param LocalDateTime fechaInicio -> Fecha y hora de inicio de la actividad.
* @param Trabajador responsable -> Trabajador responsable de la actividad.
* @throws IllegalArgumentException Si el tipo de proceso o la fecha
* de inicio son null.
**/
    public ActividadTrabajo(
        TipoProceso tipoProceso,
        String descripcion,
        LocalDateTime fechaInicio,
        Trabajador responsable)
    {
        if (tipoProceso == null) {
            throw new IllegalArgumentException("El tipo de proceso es obligatorio.");
        }
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria.");
        }
        this.tipoProceso = tipoProceso;
        this.fechaInicio = fechaInicio;
        setDescripcion(descripcion);
        setResponsable(responsable);
    }
    
    // GETTERS
    public LocalDateTime getFechaTermino()
    {
        return fechaTermino;
    }

    public LocalDateTime getFechaInicio()
    {
        return fechaInicio;
    }

    public TipoProceso getTipoProceso()
    {
        return tipoProceso;
    }
    
    public Trabajador getResponsable()
    {
        return responsable;
    }
    public String getDescripcion()
    {
        return descripcion;
    }

    // SETTERS
    public void setResponsable(Trabajador responsable)
    {
        this.responsable = responsable;
    }

    public void setDescripcion(String descripcion)
    {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción de la actividad no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    
    }
    
    public void finalizar(LocalDateTime fechaTermino)
    {
        if (fechaTermino == null) {
            throw new IllegalArgumentException("La fecha de término es obligatoria.");
        }
        if (fechaTermino.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("El término no puede ser anterior al inicio.");
        }
        if (this.fechaTermino != null) {
            throw new IllegalStateException("La actividad ya fue finalizada.");
        }
        this.fechaTermino = fechaTermino;
    }
}
