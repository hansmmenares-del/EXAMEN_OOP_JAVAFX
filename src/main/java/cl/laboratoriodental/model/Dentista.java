package cl.laboratoriodental.model;

/** Profesional dental asociado a una clínica. */
public class Dentista
{
    private String nombreCompleto;
    private String telefono;
    private final int id;

    public Dentista(
        int id,
        String nombreCompleto,
        String telefono)
    {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del dentista debe ser mayor que cero.");
        }
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        this.id = id;
    }

    // GETTERS
    public int getId()
    {
        return id;
    }

    public String getTelefono()
    {
        return telefono;
    }

    public String getNombreCompleto()
    {
        return nombreCompleto;
    }

    // SETTERS
    public void setTelefono(String telefono)
    {
        if (telefono == null || telefono.isBlank()) {
            this.telefono = null;
        } else {
            this.telefono = telefono.trim();
        }
    }

    public void setNombreCompleto(String nombreCompleto)
    {
        this.nombreCompleto = textoObligatorio(nombreCompleto, "El nombre del dentista");
    }

    private static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío.");
        }
        return valor.trim();
    }
}
