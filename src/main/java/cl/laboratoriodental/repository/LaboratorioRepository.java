package cl.laboratoriodental.repository;

import cl.laboratoriodental.dao.PersistenciaException;
import cl.laboratoriodental.model.ClinicaDental;
import cl.laboratoriodental.model.Dentista;
import cl.laboratoriodental.model.Paciente;
import cl.laboratoriodental.model.Trabajador;
import cl.laboratoriodental.model.TrabajoDental;
import cl.laboratoriodental.model.constants.EstadoTrabajo;

import java.util.List;

/**
* Define las operaciones de acceso y gestión de datos del laboratorio dental.
* Centraliza las operaciones CRUD de clínicas, dentistas, pacientes,
* trabajadores y trabajos dentales.
**/
public interface LaboratorioRepository
{
// -------- CLINICA -------- //
    List<ClinicaDental> obtenerClinicas() throws PersistenciaException;
    ClinicaDental obtenerClinicaPorId(int id) throws PersistenciaException;
    
    void insertarClinica(ClinicaDental clinica) throws PersistenciaException;
    void actualizarClinica(ClinicaDental clinica) throws PersistenciaException;
    void eliminarClinica(int id) throws PersistenciaException;

// -------- DENTISTA -------- //
    List<Dentista> obtenerDentistas() throws PersistenciaException;
    List<Dentista> obtenerDentistas(int idClinica) throws PersistenciaException;
    Dentista obtenerDentistaPorId(int id) throws PersistenciaException;
    
    void insertarDentista(Dentista dentista, int idClinica) throws PersistenciaException;
    void actualizarDentista(Dentista dentista) throws PersistenciaException;
    void eliminarDentista(int id) throws PersistenciaException;

// -------- PACIENTE -------- //
    List<Paciente> obtenerPacientes() throws PersistenciaException;
    Paciente obtenerPacientePorId(int id) throws PersistenciaException;
    
    void insertarPaciente(Paciente paciente) throws PersistenciaException;
    void actualizarPaciente(Paciente paciente) throws PersistenciaException;
    void eliminarPaciente(int id) throws PersistenciaException;

// ------- TRABAJADOR ------- //
    List<Trabajador> obtenerTrabajadores() throws PersistenciaException;
    Trabajador obtenerTrabajadorPorId(int id) throws PersistenciaException;
    
    void insertarTrabajador(Trabajador trabajador) throws PersistenciaException;
    void actualizarTrabajador(Trabajador trabajador) throws PersistenciaException;
    void eliminarTrabajador(int id) throws PersistenciaException;

// ----- TRABAJO DENTAL ----- //
    List<TrabajoDental> obtenerTrabajos() throws PersistenciaException;
    TrabajoDental obtenerTrabajoPorId(int id) throws PersistenciaException;
    int contarTrabajosActivos() throws PersistenciaException;

    void insertarTrabajo(TrabajoDental trabajo) throws PersistenciaException;
    void actualizarTrabajo(TrabajoDental trabajo) throws PersistenciaException;
    void actualizarEstadoTrabajo(int id, EstadoTrabajo estado) throws PersistenciaException;
    void eliminarTrabajo(int id) throws PersistenciaException;

// -------- TECNICOS DE TRABAJOS -------- //
    void asignarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException;
    void reemplazarTecnico(int trabajoId, int tecnicoActualId, int nuevoTecnicoId) throws PersistenciaException;
    void eliminarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException;
}