package cl.laboratoriodental.dao;

import cl.laboratoriodental.config.ConexionBD;
import cl.laboratoriodental.model.ClinicaDental;
import cl.laboratoriodental.model.Dentista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClinicaDAOImpl implements ClinicaDAO {

    private static final String SQL_OBTENER_TODOS =
        "SELECT id, razon_social, direccion, comuna, telefono FROM clinica";

    private static final String SQL_OBTENER_POR_ID =
        "SELECT id, razon_social, direccion, comuna, telefono FROM clinica WHERE id = ?";

    private static final String SQL_OBTENER_DENTISTAS =
        "SELECT id, nombre_completo, telefono FROM dentista WHERE clinica_id = ?";

    private static final String SQL_INSERTAR =
        "INSERT INTO clinica (id, razon_social, direccion, comuna, telefono) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
        "UPDATE clinica SET razon_social = ?, direccion = ?, comuna = ?, telefono = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
        "DELETE FROM clinica WHERE id = ?";

    @Override
    public List<ClinicaDental> obtenerTodos() throws PersistenciaException {
        List<ClinicaDental> clinicas = new ArrayList<>();

        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODOS);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                ClinicaDental clinica = new ClinicaDental(
                    rs.getInt("id"),
                    rs.getString("razon_social"),
                    rs.getString("direccion"),
                    rs.getString("comuna"),
                    rs.getString("telefono")
                );
                cargarDentistas(conexion, clinica);
                clinicas.add(clinica);
            }
            return clinicas;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener las clínicas: " + e.getMessage(), e);
        }
    }

    @Override
    public ClinicaDental obtenerPorId(int id) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_POR_ID)
        ) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                ClinicaDental clinica = new ClinicaDental(
                    rs.getInt("id"),
                    rs.getString("razon_social"),
                    rs.getString("direccion"),
                    rs.getString("comuna"),
                    rs.getString("telefono")
                );
                cargarDentistas(conexion, clinica);
                return clinica;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener la clínica: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(ClinicaDental clinica) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)
        ) {
            ps.setInt(1, clinica.getId());
            ps.setString(2, clinica.getRazonSocial());
            ps.setString(3, clinica.getDireccion());
            ps.setString(4, clinica.getComuna());
            ps.setString(5, clinica.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la clínica: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(ClinicaDental clinica) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)
        ) {
            ps.setString(1, clinica.getRazonSocial());
            ps.setString(2, clinica.getDireccion());
            ps.setString(3, clinica.getComuna());
            ps.setString(4, clinica.getTelefono());
            ps.setInt(5, clinica.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la clínica: " + e.getMessage(), e);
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
            throw new PersistenciaException("Error al eliminar la clínica: " + e.getMessage(), e);
        }
    }

    private void cargarDentistas(Connection conexion, ClinicaDental clinica) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_DENTISTAS)) {
            ps.setInt(1, clinica.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clinica.agregarDentista(new Dentista(
                        rs.getInt("id"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                    ));
                }
            }
        }
    }
}