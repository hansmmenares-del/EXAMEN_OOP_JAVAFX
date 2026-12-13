package cl.laboratoriodental.repository;

import cl.laboratoriodental.dao.*;
import cl.laboratoriodental.model.*;
import cl.laboratoriodental.model.constants.EstadoTrabajo;

import java.util.List;

public class LaboratorioRepositoryImpl implements LaboratorioRepository {

    private final ClinicaDAO clinicaDAO;
    private final DentistaDAO dentistaDAO;
    private final PacienteDAO pacienteDAO;
    private final TrabajadorDAO trabajadorDAO;
    private final TrabajoDentalDAO trabajoDentalDAO;

    public LaboratorioRepositoryImpl()
    {
        this.clinicaDAO = new ClinicaDAOImpl();
        this.dentistaDAO = new DentistaDAOImpl();
        this.pacienteDAO = new PacienteDAOImpl();
        this.trabajadorDAO = new TrabajadorDAOImpl();
        this.trabajoDentalDAO = new TrabajoDentalDAOImpl();
    }

// ELIMINAR

    @Override public void eliminarClinica(int id) throws PersistenciaException
    {
        clinicaDAO.eliminar(id);
    }

    @Override public void eliminarDentista(int id) throws PersistenciaException
    {
        dentistaDAO.eliminar(id);
    }

    @Override public void eliminarPaciente(int id) throws PersistenciaException
    {
        pacienteDAO.eliminar(id);
    }

    @Override public void eliminarTrabajador(int id) throws PersistenciaException
    {
        trabajadorDAO.eliminar(id);
    }

    @Override public void eliminarTrabajo(int id) throws PersistenciaException
    {
        trabajoDentalDAO.eliminar(id);
    }

// OBTENER

    @Override public List<Dentista> obtenerDentistas() throws PersistenciaException
    {
        return dentistaDAO.obtenerTodos();
    }

    @Override public List<Paciente> obtenerPacientes() throws PersistenciaException
    {
        return pacienteDAO.obtenerTodos();
    }

    @Override public List<ClinicaDental> obtenerClinicas() throws PersistenciaException
    {
        return clinicaDAO.obtenerTodos();
    }

    @Override public List<Trabajador> obtenerTrabajadores() throws PersistenciaException
    {
        return trabajadorDAO.obtenerTodos();
    }

    @Override public List<TrabajoDental> obtenerTrabajos() throws PersistenciaException
    {
        return trabajoDentalDAO.obtenerTodos();
    }

    @Override public Dentista obtenerDentistaPorId(int id) throws PersistenciaException
    {
        return dentistaDAO.obtenerPorId(id);
    }

    @Override public Paciente obtenerPacientePorId(int id) throws PersistenciaException
    {
        return pacienteDAO.obtenerPorId(id);
    }
    
    @Override public ClinicaDental obtenerClinicaPorId(int id) throws PersistenciaException
    {
        return clinicaDAO.obtenerPorId(id);
    }

    @Override public Trabajador obtenerTrabajadorPorId(int id) throws PersistenciaException
    {
        return trabajadorDAO.obtenerPorId(id);
    }

    @Override public TrabajoDental obtenerTrabajoPorId(int id) throws PersistenciaException
    {
        return trabajoDentalDAO.obtenerPorId(id);
    }

    @Override public List<Dentista> obtenerDentistas(int idClinica) throws PersistenciaException
    {
        return dentistaDAO.obtenerTodos(idClinica);
    }

// ACTUALIZAR

    @Override public void actualizarDentista(Dentista dentista) throws PersistenciaException
    {
        dentistaDAO.actualizar(dentista);
    }

    @Override public void actualizarPaciente(Paciente paciente) throws PersistenciaException
    {
        pacienteDAO.actualizar(paciente);
    }
    
    @Override public void actualizarClinica(ClinicaDental clinica) throws PersistenciaException
    {
        clinicaDAO.actualizar(clinica);
    }

    @Override public void actualizarTrabajo(TrabajoDental trabajo) throws PersistenciaException
    {
        trabajoDentalDAO.actualizar(trabajo);
    }
    
    @Override public void actualizarTrabajador(Trabajador trabajador) throws PersistenciaException
    {
        trabajadorDAO.actualizar(trabajador);
    }

    @Override public void actualizarEstadoTrabajo(int id, EstadoTrabajo estado) throws PersistenciaException
    {
        trabajoDentalDAO.actualizarEstado(id, estado);
    }

// INSERTAR

    @Override public int contarTrabajosActivos() throws PersistenciaException
    {
        return trabajoDentalDAO.contarActivos();
    }

    @Override public void insertarPaciente(Paciente paciente) throws PersistenciaException
    {
        pacienteDAO.insertar(paciente);
    }
    
    @Override public void insertarClinica(ClinicaDental clinica) throws PersistenciaException
    {
        clinicaDAO.insertar(clinica);
    }
    
    @Override public void insertarTrabajo(TrabajoDental trabajo) throws PersistenciaException
    {
        trabajoDentalDAO.insertar(trabajo);
    }

    @Override public void insertarTrabajador(Trabajador trabajador) throws PersistenciaException
    {
        trabajadorDAO.insertar(trabajador);
    }

    @Override public void insertarDentista(Dentista dentista, int idClinica) throws PersistenciaException {
        dentistaDAO.insertar(dentista, idClinica);
    }






    @Override public void asignarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException
    {
        TrabajoDental trabajo = trabajoDentalDAO.obtenerPorId(trabajoId);
        Trabajador tecnico = trabajadorDAO.obtenerPorId(trabajadorId);
        if (trabajo == null || tecnico == null) {
            throw new PersistenciaException("No se encontró el trabajo o el trabajador seleccionado.");
        }
        trabajo.agregarTecnico(tecnico);
        trabajoDentalDAO.insertarTecnico(trabajoId, trabajadorId);
    }

    @Override public void reemplazarTecnico(int trabajoId, int tecnicoActualId, int nuevoTecnicoId)
        throws PersistenciaException
    {
        if (tecnicoActualId == nuevoTecnicoId) {
            throw new PersistenciaException("Debe seleccionar un técnico diferente.");
        }
        TrabajoDental trabajo = trabajoDentalDAO.obtenerPorId(trabajoId);
        Trabajador nuevoTecnico = trabajadorDAO.obtenerPorId(nuevoTecnicoId);
        if (trabajo == null || nuevoTecnico == null) {
            throw new PersistenciaException("No se encontró el trabajo o el trabajador seleccionado.");
        }
        Trabajador tecnicoActual = buscarTecnico(trabajo, tecnicoActualId);
        trabajo.quitarTecnico(tecnicoActual);
        trabajo.agregarTecnico(nuevoTecnico);
        trabajoDentalDAO.actualizarTecnico(trabajoId, tecnicoActualId, nuevoTecnicoId);
    }

    @Override public void eliminarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException
    {
        TrabajoDental trabajo = trabajoDentalDAO.obtenerPorId(trabajoId);
        if (trabajo == null) {
            throw new PersistenciaException("No se encontró el trabajo seleccionado.");
        }
        Trabajador tecnico = buscarTecnico(trabajo, trabajadorId);
        trabajo.quitarTecnico(tecnico);
        trabajoDentalDAO.eliminarTecnico(trabajoId, trabajadorId);
    }

    private Trabajador buscarTecnico(TrabajoDental trabajo, int trabajadorId)
        throws PersistenciaException
    {
        for (Trabajador tecnico : trabajo.getTecnicos()) {
            if (tecnico.getId() == trabajadorId) {
                return tecnico;
            }
        }
        throw new PersistenciaException("El técnico no está asignado a este trabajo.");
    }
}