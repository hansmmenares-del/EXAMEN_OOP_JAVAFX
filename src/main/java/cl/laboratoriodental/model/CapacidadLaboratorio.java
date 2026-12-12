package cl.laboratoriodental.model;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

import cl.laboratoriodental.model.constants.EstadoTrabajo;

/**
 * Gestiona cupos de trabajos del laboratorio.
 * <p>
 * Permite registrar trabajos, controlar la cantidad máxima
 * de trabajos activos y establecer límites específicos para prótesis
 * fijas y removibles.
 * <p>
 * Permite consultar cantidad de trabajos activos y obtener
 * la lista de trabajos registrados.
 * <p>
 * Los límites de capacidad establecidos son:
 * - 50 trabajos activos en total.
 * - 30 trabajos activos de prótesis fija.
 * - 20 trabajos activos de prótesis removible.
 */
public class CapacidadLaboratorio
{
    private final List<TrabajoDental> trabajos = new ArrayList<>();
    public static final int MAX_PROTESIS_REMOVIBLE = 20;
    public static final int MAX_TRABAJOS_ACTIVOS = 50;
    public static final int MAX_PROTESIS_FIJA = 30;
    
    /**
    * Registra un nuevo trabajo dental en el laboratorio, verificando que no
    * esté registrado previamente, que exista capacidad disponible tanto
    * para el laboratorio como para el tipo de trabajo correspondiente.
    * Por último, se registra el trabajo en la clínica asociada y lo agrega
    * a la lista de trabajos del laboratorio.
    * @param TranajoDental trabajo -> Trabajo dental que se desea registrar.
    * @throws IllegalArgumentException Si el trabajo es null o ya está registrado.
    * @throws IllegalStateException Si se alcanza la capacidad máxima del laboratorio
    * o la capacidad permitida para el tipo de prótesis.
    **/
    public void registrarTrabajo(TrabajoDental trabajo)
    {
        if (trabajo == null) {
            throw new IllegalArgumentException("El trabajo es obligatorio.");
        }
        if (trabajos.contains(trabajo)) {
            throw new IllegalArgumentException("El trabajo ya está registrado en el laboratorio.");
        }

        long activos = contarActivos();
        if (activos >= MAX_TRABAJOS_ACTIVOS) {
            throw new IllegalStateException("El laboratorio alcanzó su capacidad máxima de 50 trabajos.");
        }

        long porTipo = 0;
        for (TrabajoDental t : trabajos) {
            if (t.getEstado() != EstadoTrabajo.ENTREGADO && t.getClass() == trabajo.getClass()) {
                porTipo++;
            }
        }

        if (trabajo instanceof ProtesisFija && porTipo >= MAX_PROTESIS_FIJA) {
            throw new IllegalStateException("Se alcanzó la capacidad de 30 trabajos de prótesis fija.");
        }
        if (trabajo instanceof ProtesisRemovible && porTipo >= MAX_PROTESIS_REMOVIBLE) {
            throw new IllegalStateException("Se alcanzó la capacidad de 20 trabajos de prótesis removible.");
        }

        trabajo.getClinica().registrarTrabajo(trabajo);
        trabajos.add(trabajo);
    }

    /**
     * Se recorren todos los trabajos registrados y son contados si el trabajo
     * pertenece a la clase recibida y si el trabajo todavía no ha
     * sido entregado.
     * @param String tipo -> Nombre de tipo de trabajo que se desea contar (ProtesisFija, ProtesisRemovible).
     * @return long -> Cantidad de trabajos del tipo especificado que aun no han sido entregados.
     **/
    public long contarActivos(Class<? extends TrabajoDental> tipo)
    {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de trabajo es obligatorio.");
        }

        long contador = 0;
        for (TrabajoDental trabajo : trabajos) {
            if (tipo.isInstance(trabajo) && trabajo.getEstado() != EstadoTrabajo.ENTREGADO) {
                contador++;
            }
        }
        return contador;
    }

    /**
     * Se recorren todos los trabajos registrados y son contados los trabajos que
     * todavía no ha sido entregados.
     * @return Cantidad total de trabajos que no aun no han sido entregados.
     **/
    public long contarActivos()
    {
        long contador = 0;
        for (TrabajoDental trabajo : trabajos) {
            if (trabajo.getEstado() != EstadoTrabajo.ENTREGADO) {
                contador++;
            }
        }
        return contador;
    }

    /**
     * Obtiene lista de trabajos registrados.
     * La lista no puede ser modificada (agregar, modificar o eliminar elementos).
     * @return List -> Lista de trabajos registrados
     **/
    public List<TrabajoDental> getTrabajos()
    {
        return Collections.unmodifiableList(trabajos);
    }
}
