package cl.laboratoriodental.dao;

import cl.laboratoriodental.model.TrabajoDental;
import cl.laboratoriodental.model.constants.EstadoTrabajo;
import java.util.List;

public interface TrabajoDentalDAO
{
    List<TrabajoDental> obtenerTodos() throws PersistenciaException;
    TrabajoDental obtenerPorId(int id) throws PersistenciaException;
    
    void insertar(TrabajoDental trabajo) throws PersistenciaException;
    void actualizar(TrabajoDental trabajo) throws PersistenciaException;
    void actualizarEstado(int id, EstadoTrabajo estado) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
    int contarActivos() throws PersistenciaException;
    int contarActivosPorTipo(String tipo) throws PersistenciaException;
    int contarActivosPorClinica(int clinicaId) throws PersistenciaException;

    void insertarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException;
    void actualizarTecnico(int trabajoId, int tecnicoActualId, int nuevoTecnicoId) throws PersistenciaException;
    void eliminarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException;
}