package cl.laboratoriodental.dao;

import cl.laboratoriodental.model.Trabajador;
import java.util.List;

public interface TrabajadorDAO
{
    List<Trabajador> obtenerTodos() throws PersistenciaException;
    Trabajador obtenerPorId(int id) throws PersistenciaException;
    
    void insertar(Trabajador trabajador) throws PersistenciaException;
    void actualizar(Trabajador trabajador) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}