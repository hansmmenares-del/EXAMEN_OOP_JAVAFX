package cl.laboratoriodental.dao;

import cl.laboratoriodental.model.ClinicaDental;
import java.util.List;

public interface ClinicaDAO
{
    List<ClinicaDental> obtenerTodos() throws PersistenciaException;
    ClinicaDental obtenerPorId(int id) throws PersistenciaException;
    
    void insertar(ClinicaDental clinica) throws PersistenciaException;
    void actualizar(ClinicaDental clinica) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}