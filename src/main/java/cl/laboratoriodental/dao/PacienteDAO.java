package cl.laboratoriodental.dao;

import cl.laboratoriodental.model.Paciente;
import java.util.List;

public interface PacienteDAO
{
    List<Paciente> obtenerTodos() throws PersistenciaException;
    Paciente obtenerPorId(int id) throws PersistenciaException;
    
    void insertar(Paciente paciente) throws PersistenciaException;
    void actualizar(Paciente paciente) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}