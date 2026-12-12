package cl.laboratoriodental.model;

import cl.laboratoriodental.model.interfaces.ResponsableTraslado;

/** Persona externa contratada para transportar trabajos, sin integración con plataformas. */
public class TransportistaExterno implements ResponsableTraslado
{
    private String nombreCompleto;
    private String telefono;

    public TransportistaExterno(String nombreCompleto, String telefono)
    {
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    @Override public String getNombreCompleto()
    {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto)
    {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del transportista no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono()
    {
        return telefono;
    }

    public void setTelefono(String telefono)
    {
        if (telefono == null || telefono.isBlank()) {
            this.telefono = null;
        } else {
            this.telefono = telefono.trim();
        }
    }
}
