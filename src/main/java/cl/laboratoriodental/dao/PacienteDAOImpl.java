package cl.laboratoriodental.dao;

import cl.laboratoriodental.config.ConexionBD;
import cl.laboratoriodental.model.Paciente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAOImpl implements PacienteDAO {

    private static final String SQL_OBTENER_TODOS =
        "SELECT id, identificador_clinica, nombre_completo FROM paciente";

    private static final String SQL_OBTENER_POR_ID =
        "SELECT id, identificador_clinica, nombre_completo FROM paciente WHERE id = ?";

    private static final String SQL_INSERTAR =
        "INSERT INTO paciente (id, identificador_clinica, nombre_completo) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
        "UPDATE paciente SET identificador_clinica = ?, nombre_completo = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
        "DELETE FROM paciente WHERE id = ?";

    @Override
    public List<Paciente> obtenerTodos() throws PersistenciaException {
        List<Paciente> pacientes = new ArrayList<>();

        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODOS);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                pacientes.add(new Paciente(
                    rs.getInt("id"),
                    rs.getString("identificador_clinica"),
                    rs.getString("nombre_completo")
                ));
            }
            return pacientes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los pacientes: " + e.getMessage(), e);
        }
    }

    @Override
    public Paciente obtenerPorId(int id) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_POR_ID)
        ) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Paciente(
                    rs.getInt("id"),
                    rs.getString("identificador_clinica"),
                    rs.getString("nombre_completo")
                );
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener el paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Paciente paciente) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)
        ) {
            ps.setInt(1, paciente.getId());
            ps.setString(2, paciente.getIdentificadorClinica());
            ps.setString(3, paciente.getNombreCompleto());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Paciente paciente) throws PersistenciaException {
        try (
            Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)
        ) {
            ps.setString(1, paciente.getIdentificadorClinica());
            ps.setString(2, paciente.getNombreCompleto());
            ps.setInt(3, paciente.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el paciente: " + e.getMessage(), e);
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
            throw new PersistenciaException("Error al eliminar el paciente: " + e.getMessage(), e);
        }
    }
}