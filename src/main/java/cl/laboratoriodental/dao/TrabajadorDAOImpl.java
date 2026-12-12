package cl.laboratoriodental.dao;

import cl.laboratoriodental.config.ConexionBD;
import cl.laboratoriodental.model.Trabajador;
import cl.laboratoriodental.model.constants.FuncionTrabajador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TrabajadorDAOImpl implements TrabajadorDAO {

    private static final String SQL_OBTENER_TODOS =
        "SELECT id, nombre_completo, funcion FROM trabajador";

    private static final String SQL_OBTENER_POR_ID =
        "SELECT id, nombre_completo, funcion FROM trabajador WHERE id = ?";

    private static final String SQL_INSERTAR =
        "INSERT INTO trabajador (id, nombre_completo, funcion) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
        "UPDATE trabajador SET nombre_completo = ?, funcion = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
        "DELETE FROM trabajador WHERE id = ?";

    @Override
    public List<Trabajador> obtenerTodos() throws PersistenciaException {
        List<Trabajador> trabajadores = new ArrayList<>();

        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODOS);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                trabajadores.add(new Trabajador(
                    rs.getInt("id"),
                    rs.getString("nombre_completo"),
                    FuncionTrabajador.valueOf(rs.getString("funcion"))
                ));
            }
            return trabajadores;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener los trabajadores: " + e.getMessage(), e);
        }
    }

    @Override
    public Trabajador obtenerPorId(int id) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_POR_ID)
        ) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Trabajador(
                    rs.getInt("id"),
                    rs.getString("nombre_completo"),
                    FuncionTrabajador.valueOf(rs.getString("funcion"))
                );
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener el trabajador: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Trabajador trabajador) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)
        ) {
            ps.setInt(1, trabajador.getId());
            ps.setString(2, trabajador.getNombreCompleto());
            ps.setString(3, trabajador.getFuncion().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el trabajador: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Trabajador trabajador) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)
        ) {
            ps.setString(1, trabajador.getNombreCompleto());
            ps.setString(2, trabajador.getFuncion().name());
            ps.setInt(3, trabajador.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el trabajador: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el trabajador: " + e.getMessage(), e);
        }
    }
}