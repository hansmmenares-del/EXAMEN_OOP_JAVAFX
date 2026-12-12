package cl.laboratoriodental.model;

/** Paciente identificado tanto por la clínica como por el laboratorio. */
public class Paciente
{
    private final int id;
    private final String nombreCompleto;
    private final String identificadorClinica;

    public Paciente(
        int id,
        String identificadorClinica,
        String nombreCompleto)
    {
        if (id < 0) {
            throw new IllegalArgumentException("El ID del paciente no puede ser negativo.");
        }
        this.id = id;
        this.nombreCompleto = validarTexto(nombreCompleto, "El nombre del paciente");
        this.identificadorClinica = validarTexto(identificadorClinica, "El identificador de la clínica");
    }

    private static String validarTexto(String valor, String campo)
    {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío.");
        }
        return valor.trim();
    }

    public int getId()
    {
        return id;
    }

    public String getNombreCompleto()
    {
        return nombreCompleto;
    }
    
    public String getIdentificadorClinica()
    {
        return identificadorClinica;
    }
}
