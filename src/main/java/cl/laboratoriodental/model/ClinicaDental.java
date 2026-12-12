package cl.laboratoriodental.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cl.laboratoriodental.model.constants.EstadoTrabajo;

/** Clínica que solicita trabajos al laboratorio dental. */
public class ClinicaDental
{
    public static final int MAX_TRABAJOS_ACTIVOS = 10;
    private String razonSocial;
    private String direccion;
    private String telefono;
    private String comuna;
    private final int id;

    private final List<TrabajoDental> trabajos = new ArrayList<>();
    private final List<Dentista> dentistas = new ArrayList<>();

    public ClinicaDental(
        int id,
        String razonSocial,
        String direccion,
        String comuna,
        String telefono)
    {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de la clínica debe ser mayor que cero.");
        }
        setRazonSocial(razonSocial);
        setDireccion(direccion);
        setTelefono(telefono);
        setComuna(comuna);
        this.id = id;


    }

    // GETTERS
    public int getId()
    {
        return id;
    }

    public String getComuna()
    {
        return comuna;
    }

    public String getTelefono()
    {
        return telefono;
    }

    public String getDireccion()
    {
        return direccion;
    }

    public String getRazonSocial()
    {
        return razonSocial;
    }

    public List<Dentista> getDentistas()
    {
        return Collections.unmodifiableList(dentistas);
    }

    public List<TrabajoDental> getTrabajos()
    {
        return Collections.unmodifiableList(trabajos);
    }

    // SETTERS
    public void setRazonSocial(String valor)
    {
        razonSocial = textoObligatorio(valor, "La razón social");
    }

    public void setDireccion(String valor)
    {
        direccion = textoObligatorio(valor, "La dirección");
    }
    
    public void setTelefono(String valor)
    {
        if (valor == null || valor.isBlank()) {
            telefono = null;
        } else {
            telefono = valor.trim();
        }
    }

    public void setComuna(String valor)
    {
        comuna = textoObligatorio(valor, "La comuna");
    }
    
    
    /**
    * Agrega un dentista a la clinica.
    * <p>
    * Se verifica que no sea null y que el
    * dentista no se repita en la lista registrada de la clinica.
    * <p>
    * @param dentista -> Dentista que sera agregado.
    **/
    public void agregarDentista(Dentista dentista)
    {
        if (dentista == null) {
            throw new IllegalArgumentException("El dentista es obligatorio.");
        }

        for (Dentista d : dentistas) {
            if (d.getId() == dentista.getId()) {
                throw new IllegalArgumentException("La clínica ya tiene registrado ese dentista.");
            }
        }
        dentistas.add(dentista);
    }

    /** Registra un trabajo si la clínica no supera sus diez trabajos no entregados. */
    public void registrarTrabajo(TrabajoDental trabajo)
    {
        if (trabajo == null) {
            throw new IllegalArgumentException("El trabajo es obligatorio.");
        }
        
        if (trabajo.getClinica() != this) {
            throw new IllegalArgumentException("El trabajo pertenece a otra clínica.");
        }
        
        if (trabajos.contains(trabajo)) {
            throw new IllegalArgumentException("El trabajo ya está registrado en la clínica.");
        }

        long activos = 0;
        for (TrabajoDental t : trabajos) {
            if (t.getEstado() != EstadoTrabajo.ENTREGADO) {
                activos++;
            }
        }
        
        if (activos >= MAX_TRABAJOS_ACTIVOS) {
            throw new IllegalStateException("La clínica alcanzó el máximo de 10 trabajos no entregados.");
        }
        trabajos.add(trabajo);
    }

    /**
    * Asegura que String no esté vacío ni sea null.
    * <p>
    * @param valor -> String: palabra que se quiere asignar.
    * @param campo -> String: El campo que se desea rellenar.
    * @return String que se ha escrito como argumento 'valor'
    **/
    private static String textoObligatorio(String valor, String campo)
    {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacía.");
        }
        return valor.trim();
    }
}
