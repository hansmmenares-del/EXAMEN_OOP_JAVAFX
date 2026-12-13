package cl.laboratoriodental.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cl.laboratoriodental.model.constants.EstadoTrabajo;
import cl.laboratoriodental.model.constants.FuncionTrabajador;
import cl.laboratoriodental.model.interfaces.ResponsableTraslado;
import cl.laboratoriodental.model.interfaces.Trazable;

public abstract class TrabajoDental implements Trazable
{
    public static final int MAX_TECNICOS = 3;

    private int id;
    private String descripcion;
    private String indicacionesEspeciales;

    private final String codigo;
    private final Paciente paciente;
    private final Dentista dentista;
    private final ClinicaDental clinica;
    private final LocalDateTime fechaRetiro;
    private final ResponsableTraslado responsableRetiro;

    private LocalDateTime fechaTermino;
    private LocalDateTime fechaEntrega;
    private LocalDateTime fechaDespacho;
    private LocalDateTime fechaRecepcion;

    private EstadoTrabajo estado;

    private final List<Trabajador> tecnicos = new ArrayList<>();
    private final List<EventoTrabajo> historial = new ArrayList<>();
    private final List<ActividadTrabajo> actividades = new ArrayList<>();

    protected TrabajoDental(
        String codigo,
        Paciente paciente,
        ClinicaDental clinica,
        Dentista dentista,
        String descripcion,
        String indicacionesEspeciales,
        LocalDateTime fechaRetiro,
        ResponsableTraslado responsableRetiro)
    {
        if (codigo == null || !codigo.trim().matches("LAB-\\d{6}")) {
            throw new IllegalArgumentException("El código debe tener el formato LAB-000001.");
        }

        this.codigo = codigo.trim();

        if (paciente == null || clinica == null || dentista == null) {
            throw new IllegalArgumentException("Paciente, clínica y dentista son obligatorios.");
        }

        if (!clinica.getDentistas().contains(dentista)) {
            throw new IllegalArgumentException("El dentista debe estar asociado a la clínica del trabajo.");
        }

        this.clinica = clinica;
        this.paciente = paciente;
        this.dentista = dentista;
        setDescripcion(descripcion);
        setIndicacionesEspeciales(indicacionesEspeciales);

        if (fechaRetiro == null || responsableRetiro == null) {
            throw new IllegalArgumentException("La fecha y el responsable del retiro son obligatorios.");
        }

        this.fechaRetiro = fechaRetiro;
        this.responsableRetiro = responsableRetiro;
        this.estado = EstadoTrabajo.RETIRADO;
        registrarEvento("Trabajo retirado desde la clínica.", fechaRetiro);
    }

    public abstract String getTipo();
    public abstract int getCantidad();
    public abstract java.math.BigDecimal calcularPrecio();

    public int getId()
    {
        return id;
    }

    public String getCodigo()
    {
        return codigo;
    }

    public Paciente getPaciente()
    {
        return paciente;
    }

    public Dentista getDentista()
    {
        return dentista;
    }

    public String getDescripcion()
    {
        return descripcion;
    }

    public EstadoTrabajo getEstado()
    {
        return estado;
    }

    public ClinicaDental getClinica()
    {
        return clinica;
    }

    public LocalDateTime getFechaRetiro()
    {
        return fechaRetiro;
    }

    public List<Trabajador> getTecnicos()
    {
        return Collections.unmodifiableList(tecnicos);
    }

    public LocalDateTime getFechaTermino()
    {
        return fechaTermino;
    }

    public LocalDateTime getFechaEntrega()
    {
        return fechaEntrega;
    }

    public LocalDateTime getFechaDespacho()
    {
        return fechaDespacho;
    }

    public LocalDateTime getFechaRecepcion()
    {
        return fechaRecepcion;
    }

    public List<EventoTrabajo> getHistorial()
    {
        return Collections.unmodifiableList(historial);
    }

    public String getIndicacionesEspeciales()
    {
        return indicacionesEspeciales;
    }

    public List<ActividadTrabajo> getActividades()
    {
        return Collections.unmodifiableList(actividades);
    }

    public ResponsableTraslado getResponsableRetiro()
    {
        return responsableRetiro;
    }

    public void setId(int id)
    {
        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public void setEstado(EstadoTrabajo estado)
    {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public void setDescripcion(String valor)
    {
        descripcion = textoObligatorio(valor, "La descripción");
    }

    public void setIndicacionesEspeciales(String valor)
    {
        if (valor == null || valor.isBlank()) {
            indicacionesEspeciales = null;
        } else {
            indicacionesEspeciales = valor.trim();
        }
    }

    public void agregarTecnico(Trabajador tecnico)
    {
        if (estado.ordinal() > EstadoTrabajo.REGISTRADO.ordinal()) {
            throw new IllegalStateException("Los técnicos deben asignarse antes de iniciar el proceso.");
        }

        if (tecnico == null || tecnico.getFuncion() != FuncionTrabajador.TECNICO) {
            throw new IllegalArgumentException("Solo se pueden asignar trabajadores con función de técnico.");
        }

        for (Trabajador t : tecnicos) {
            if (t.getId() == tecnico.getId()) {
                throw new IllegalArgumentException("El técnico ya está asignado a este trabajo.");
            }
        }

        if (tecnicos.size() >= MAX_TECNICOS) {
            throw new IllegalStateException("Un trabajo no puede tener más de tres técnicos.");
        }
        tecnicos.add(tecnico);
    }




    public void quitarTecnico(Trabajador tecnico)
    {
        if (estado.ordinal() > EstadoTrabajo.REGISTRADO.ordinal()) {
            throw new IllegalStateException(
                "Los técnicos solo pueden modificarse antes de iniciar el proceso."
            );
        }
        if (tecnico == null) {
            throw new IllegalArgumentException("Debe seleccionar un técnico.");
        }
        for (int i = 0; i < tecnicos.size(); i++) {
            if (tecnicos.get(i).getId() == tecnico.getId()) {
                tecnicos.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException("El técnico no está asignado a este trabajo.");
    }


    public void agregarActividad(ActividadTrabajo actividad)
    {
        if (actividad == null) {
            throw new IllegalArgumentException("La actividad es obligatoria.");
        }

        if (estado != EstadoTrabajo.EN_PROCESO) {
            throw new IllegalStateException("Las actividades solo pueden agregarse mientras el trabajo está en proceso.");
        }
        actividades.add(actividad);
    }

    public void avanzarEstado(
        EstadoTrabajo nuevoEstado,
        LocalDateTime fecha,
        ResponsableTraslado responsableTraslado)
    {
        if (nuevoEstado == null || nuevoEstado != estado.siguiente()) {
            throw new IllegalStateException("La transición solicitada no corresponde al siguiente estado.");
        }

        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del cambio de estado es obligatoria.");
        }

        LocalDateTime fechaAnterior = obtenerUltimaFecha();

        if (fecha.isBefore(fechaAnterior)) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al último evento registrado.");
        }

        switch (nuevoEstado) {
            case RECIBIDO: {
                fechaRecepcion = fecha;
                break;
            }
            case EN_PROCESO: {
                if (tecnicos.isEmpty()) {
                    throw new IllegalStateException("Debe asignarse al menos un técnico antes de iniciar.");
                }
                break;
            }
            case TERMINADO: {
                for (ActividadTrabajo actividad : actividades) {
                    if (actividad.getFechaTermino() == null) {
                        throw new IllegalStateException("No pueden quedar actividades sin finalizar.");
                    }
                }
                fechaTermino = fecha;
                break;
            }
            case EN_DESPACHO: {
                if (responsableTraslado == null) {
                    throw new IllegalArgumentException("Debe indicarse quién despacha el trabajo.");
                }
                fechaDespacho = fecha;
                break;
            }
            case ENTREGADO: {
                if (responsableTraslado == null) {
                    throw new IllegalArgumentException("Debe indicarse quién entrega el trabajo.");
                }
                fechaEntrega = fecha;
                break;
            }
            default: {
                break;
            }
        }
        estado = nuevoEstado;
        registrarEvento("Estado actualizado a " + nuevoEstado + ".", fecha);
    }

    @Override public String toString()
    {
        return codigo + " - " + getTipo() + " - " + estado;
    }

    protected LocalDateTime obtenerUltimaFecha()
    {
        return historial.get(historial.size() - 1).getFecha();
    }

    @Override public void registrarEvento(String descripcion, LocalDateTime fecha)
    {
        historial.add(new EventoTrabajo(descripcion, fecha));
    }

    private static String textoObligatorio(String valor, String campo)
    {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacía.");
        }
        return valor.trim();
    }
}