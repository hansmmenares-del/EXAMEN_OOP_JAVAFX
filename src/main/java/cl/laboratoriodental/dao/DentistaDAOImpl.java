package cl.laboratoriodental.dao;

import cl.laboratoriodental.config.ConexionBD;
import cl.laboratoriodental.model.Dentista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DentistaDAOImpl implements DentistaDAO {

    private static final String SQL_OBTENER_TODOS =
        "SELECT id, nombre_completo, telefono FROM dentista";

    private static final String SQL_OBTENER_POR_CLINICA =
        "SELECT id, nombre_completo, telefono FROM dentista WHERE clinica_id = ?";

    private static final String SQL_OBTENER_POR_ID =
        "SELECT id, nombre_completo, telefono FROM dentista WHERE id = ?";

    private static final String SQL_INSERTAR =
        "INSERT INTO dentista (id, clinica_id, nombre_completo, telefono) VALUES (?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
        "UPDATE dentista SET nombre_completo = ?, telefono = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
        "DELETE FROM dentista WHERE id = ?";

    @Override
    public List<Dentista> obtenerTodos() throws PersistenciaException {
        List<Dentista> dentistas = new ArrayList<>();

        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODOS);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                dentistas.add(new Dentista(
                    rs.getInt("id"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono")
                ));
            }
            return dentistas;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los dentistas: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Dentista> obtenerTodos(int idClinica) throws PersistenciaException {
        List<Dentista> dentistas = new ArrayList<>();

        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_POR_CLINICA)
        ) {
            ps.setInt(1, idClinica);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dentistas.add(new Dentista(
                        rs.getInt("id"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                    ));
                }
            }
            return dentistas;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los dentistas: " + e.getMessage(), e);
        }
    }

    @Override
    public Dentista obtenerPorId(int id) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_POR_ID)
        ) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Dentista(
                    rs.getInt("id"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono")
                );
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener el dentista: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Dentista dentista, int idClinica) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)
        ) {
            ps.setInt(1, dentista.getId());
            ps.setInt(2, idClinica);
            ps.setString(3, dentista.getNombreCompleto());
            ps.setString(4, dentista.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el dentista: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Dentista dentista) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)
        ) {
            ps.setString(1, dentista.getNombreCompleto());
            ps.setString(2, dentista.getTelefono());
            ps.setInt(3, dentista.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el dentista: " + e.getMessage(), e);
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
            throw new PersistenciaException("Error al eliminar el dentista: " + e.getMessage(), e);
        }
    }
}