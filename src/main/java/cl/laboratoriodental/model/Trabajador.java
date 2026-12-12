package cl.laboratoriodental.model;

import cl.laboratoriodental.model.constants.FuncionTrabajador;
import cl.laboratoriodental.model.interfaces.ResponsableTraslado;

/** Persona que trabaja en el laboratorio y puede asumir funciones operativas. */
public class Trabajador implements ResponsableTraslado
{
    private final int id;
    private String nombreCompleto;
    private FuncionTrabajador funcion;

    public Trabajador(
        int id,
        String nombreCompleto,
        FuncionTrabajador funcion)
    {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del trabajador debe ser mayor que cero.");
        }
        this.id = id;
        setFuncion(funcion);
        setNombreCompleto(nombreCompleto);
    }

    // GETTERS
    public int getId()
    {
        return id;
    }
    
    public FuncionTrabajador getFuncion()
    {
        return funcion;
    }

    @Override public String getNombreCompleto()
    {
        return nombreCompleto;
    }

    // SETTERS
    public void setFuncion(FuncionTrabajador funcion)
    {
        if (funcion == null) {
            throw new IllegalArgumentException("La función del trabajador es obligatoria.");
        }
        this.funcion = funcion;
    }

    public void setNombreCompleto(String nombreCompleto)
    {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del trabajador no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }
}
