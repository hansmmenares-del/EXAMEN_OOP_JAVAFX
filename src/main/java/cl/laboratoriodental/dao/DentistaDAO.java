package cl.laboratoriodental.dao;

import cl.laboratoriodental.model.Dentista;
import java.util.List;

public interface DentistaDAO
{
    List<Dentista> obtenerTodos() throws PersistenciaException;
    List<Dentista> obtenerTodos(int idClinica) throws PersistenciaException;
    Dentista obtenerPorId(int id) throws PersistenciaException;
    
    void insertar(Dentista dentista, int idClinica) throws PersistenciaException;
    void actualizar(Dentista dentista) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}