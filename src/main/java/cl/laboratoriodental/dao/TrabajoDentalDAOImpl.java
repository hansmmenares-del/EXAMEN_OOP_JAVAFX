package cl.laboratoriodental.dao;

import cl.laboratoriodental.config.ConexionBD;
import cl.laboratoriodental.model.*;
import cl.laboratoriodental.model.constants.*;
import cl.laboratoriodental.model.interfaces.ResponsableTraslado;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TrabajoDentalDAOImpl implements TrabajoDentalDAO
{
    private static final String SQL_OBTENER_TODOS =
        "SELECT * FROM trabajo_dental ORDER BY id DESC";
    private static final String SQL_OBTENER_POR_ID =
        "SELECT * FROM trabajo_dental WHERE id = ?";
    private static final String SQL_INSERTAR =
        "INSERT INTO trabajo_dental " +
        "(codigo, paciente_id, clinica_id, dentista_id, descripcion, " +
        "indicaciones_especiales, fecha_retiro, responsable_retiro_tipo, " +
        "responsable_retiro_trabajador_id, responsable_retiro_nombre, " +
        "responsable_retiro_telefono, tipo, estado) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
        "UPDATE trabajo_dental SET paciente_id = ?, clinica_id = ?, " +
        "dentista_id = ?, descripcion = ?, indicaciones_especiales = ?, " +
        "fecha_retiro = ?, responsable_retiro_tipo = ?, " +
        "responsable_retiro_trabajador_id = ?, responsable_retiro_nombre = ?, " +
        "responsable_retiro_telefono = ?, tipo = ?, estado = ? WHERE id = ?";
    private static final String SQL_ACTUALIZAR_ESTADO =
        "UPDATE trabajo_dental SET estado = ? WHERE id = ?";
    private static final String SQL_ELIMINAR =
        "DELETE FROM trabajo_dental WHERE id = ?";
    private static final String SQL_CONTAR_ACTIVOS =
        "SELECT COUNT(*) FROM trabajo_dental WHERE estado <> 'ENTREGADO'";
    private static final String SQL_CONTAR_ACTIVOS_TIPO =
        "SELECT COUNT(*) FROM trabajo_dental WHERE estado <> 'ENTREGADO' AND tipo = ?";
    private static final String SQL_CONTAR_ACTIVOS_CLINICA =
        "SELECT COUNT(*) FROM trabajo_dental WHERE estado <> 'ENTREGADO' AND clinica_id = ?";
    private static final String SQL_INSERTAR_PROTESIS_FIJA =
        "INSERT INTO protesis_fija (trabajo_id, material, cantidad_unidades, valor_unitario) " +
        "VALUES (?, ?, ?, ?)";
    private static final String SQL_INSERTAR_PROTESIS_REMOVIBLE =
        "INSERT INTO protesis_removible (trabajo_id, estructura, cantidad_piezas, valor_unitario) " +
        "VALUES (?, ?, ?, ?)";
    private static final String SQL_ELIMINAR_PROTESIS_FIJA =
        "DELETE FROM protesis_fija WHERE trabajo_id = ?";
    private static final String SQL_ELIMINAR_PROTESIS_REMOVIBLE =
        "DELETE FROM protesis_removible WHERE trabajo_id = ?";
    private static final String SQL_OBTENER_DETALLE_PROTESIS_FIJA =
        "SELECT material, cantidad_unidades, valor_unitario " +
        "FROM protesis_fija WHERE trabajo_id = ?";
    private static final String SQL_OBTENER_DETALLE_PROTESIS_REMOVIBLE =
        "SELECT estructura, cantidad_piezas, valor_unitario " +
        "FROM protesis_removible WHERE trabajo_id = ?";
    private static final String SQL_OBTENER_PACIENTE =
        "SELECT id, identificador_clinica, nombre_completo " +
        "FROM paciente WHERE id = ?";
    private static final String SQL_OBTENER_CLINICA =
        "SELECT id, razon_social, direccion, comuna, telefono " +
        "FROM clinica WHERE id = ?";
    private static final String SQL_OBTENER_DENTISTAS_CLINICA =
        "SELECT id, nombre_completo, telefono " +
        "FROM dentista WHERE clinica_id = ?";
    private static final String SQL_OBTENER_DENTISTA =
        "SELECT id, nombre_completo, telefono " +
        "FROM dentista WHERE id = ?";
    private static final String SQL_OBTENER_TRABAJADOR =
        "SELECT id, nombre_completo, funcion " +
        "FROM trabajador WHERE id = ?";
    private static final String SQL_OBTENER_TECNICOS_TRABAJO =
        "SELECT t.id, t.nombre_completo, t.funcion " +
        "FROM trabajador t " +
        "INNER JOIN trabajo_tecnico tt ON t.id = tt.trabajador_id " +
        "WHERE tt.trabajo_id = ?";
    private static final String SQL_INSERTAR_TECNICO =
        "INSERT INTO trabajo_tecnico (trabajo_id, trabajador_id) VALUES (?, ?)";
    private static final String SQL_ACTUALIZAR_TECNICO =
        "UPDATE trabajo_tecnico SET trabajador_id = ? " +
        "WHERE trabajo_id = ? AND trabajador_id = ?";
    private static final String SQL_ELIMINAR_TECNICO =
        "DELETE FROM trabajo_tecnico WHERE trabajo_id = ? AND trabajador_id = ?";

    @Override public List<TrabajoDental> obtenerTodos() throws PersistenciaException
    {
        List<TrabajoDental> trabajos = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODOS);
            ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                trabajos.add(construirTrabajo(conexion, rs));
            }
            return trabajos;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener los trabajos dentales: " + e.getMessage(), e);
        }
    }

    @Override public TrabajoDental obtenerPorId(int id) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_POR_ID))
        {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery())
            {
                if (!rs.next()) {
                    return null;
                }
                return construirTrabajo(conexion, rs);
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener el trabajo dental: " + e.getMessage(), e);
        }
    }

    @Override public void insertar(TrabajoDental trabajo) throws PersistenciaException
    {
        validarReglasNegocio(trabajo);
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
                asignarDatosComunes(ps, trabajo, false);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        trabajo.setId(rs.getInt(1));
                    }
                }
                insertarDatosEspecificos(conexion, trabajo);
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el trabajo dental: " + e.getMessage(), e);
        }
    }

    @Override public void actualizar(TrabajoDental trabajo) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection())
        {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR))
            {
                asignarDatosComunes(ps, trabajo, true);
                ps.executeUpdate();
                actualizarDatosEspecificos(conexion, trabajo);
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el trabajo dental: " + e.getMessage(), e);
        }
    }

    @Override public void actualizarEstado(int id, EstadoTrabajo estado) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO))
        {
            ps.setString(1, estado.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado: " + e.getMessage(), e);
        }
    }

    @Override public void eliminar(int id) throws PersistenciaException
    {
        String sqlFija = "DELETE FROM protesis_fija WHERE trabajo_id = ?";
        String sqlRemovible = "DELETE FROM protesis_removible WHERE trabajo_id = ?";
        try (Connection conexion = ConexionBD.getConnection())
        {
            conexion.setAutoCommit(false);
            try (PreparedStatement psFija = conexion.prepareStatement(sqlFija);
                PreparedStatement psRemovible = conexion.prepareStatement(sqlRemovible);
                PreparedStatement psEliminar = conexion.prepareStatement(SQL_ELIMINAR))
            {
                psFija.setInt(1, id);
                psFija.executeUpdate();
                psRemovible.setInt(1, id);
                psRemovible.executeUpdate();
                psEliminar.setInt(1, id);
                psEliminar.executeUpdate();
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el trabajo dental: " + e.getMessage(), e);
        }
    }

    @Override public int contarActivos() throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_ACTIVOS);
            ResultSet rs = ps.executeQuery())
        {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar trabajos activos: " + e.getMessage(), e);
        }
    }

    @Override public int contarActivosPorTipo(String tipo) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_ACTIVOS_TIPO))
        {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar trabajos activos por tipo: " + e.getMessage(), e);
        }
    }

    @Override public int contarActivosPorClinica(int clinicaId) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_ACTIVOS_CLINICA))
        {
            ps.setInt(1, clinicaId);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt(1);
                }
                return 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar trabajos activos por clínica: " + e.getMessage(), e);
        }
    }

    private void validarReglasNegocio(TrabajoDental trabajo) throws PersistenciaException
    {
        if (trabajo.getEstado() == EstadoTrabajo.ENTREGADO) {
            return;
        }

        if (contarActivos() >= CapacidadLaboratorio.MAX_TRABAJOS_ACTIVOS) {
            throw new PersistenciaException("El laboratorio alcanzó su capacidad máxima de 50 trabajos activos.");
        }

        if (trabajo instanceof ProtesisFija &&
            contarActivosPorTipo("FIJA") >= CapacidadLaboratorio.MAX_PROTESIS_FIJA) {
            throw new PersistenciaException("Se alcanzó la capacidad máxima de 30 prótesis fijas activas.");
        }

        if (trabajo instanceof ProtesisRemovible &&
            contarActivosPorTipo("REMOVIBLE") >= CapacidadLaboratorio.MAX_PROTESIS_REMOVIBLE) {
            throw new PersistenciaException("Se alcanzó la capacidad máxima de 20 prótesis removibles activas.");
        }

        if (contarActivosPorClinica(trabajo.getClinica().getId()) >= ClinicaDental.MAX_TRABAJOS_ACTIVOS) {
            throw new PersistenciaException("La clínica alcanzó el máximo de 10 trabajos no entregados.");
        }
    }
/**
* Asigna al PreparedStatement los datos comunes de un trabajo dental. <br>
* Si se trata de una inserción, incluye el código del trabajo. <br>
* Si se trata de una actualización, incluye el ID del trabajo al final. <br>
* También asigna los datos del responsable de traslado, diferenciando
* entre un trabajador y un transportista externo.
*
* @param ps PreparedStatement al que se asignan los parámetros SQL.
* @param trabajo Trabajo dental cuyos datos se desean asignar.
* @param actualizar Indica si la operación corresponde a una actualización.
* @throws SQLException si el tipo de responsable de traslado no es válido o ocurre un error al asignar los parámetros SQL.
**/
    private void asignarDatosComunes(
        PreparedStatement ps,
        TrabajoDental trabajo,
        boolean actualizar) throws SQLException
    {
        int i = 1;
        if (!actualizar) {
            ps.setString(i++, trabajo.getCodigo());
        }

        ps.setInt(i++, trabajo.getPaciente().getId());
        ps.setInt(i++, trabajo.getClinica().getId());
        ps.setInt(i++, trabajo.getDentista().getId());
        ps.setString(i++, trabajo.getDescripcion());
        ps.setString(i++, trabajo.getIndicacionesEspeciales());
        ps.setTimestamp(i++, Timestamp.valueOf(trabajo.getFechaRetiro()));

        ResponsableTraslado responsable = trabajo.getResponsableRetiro();

        if (responsable instanceof Trabajador) {
            Trabajador trabajador = (Trabajador) responsable;
            ps.setString(i++, "TRABAJADOR");
            ps.setInt(i++, trabajador.getId());
            ps.setNull(i++, Types.VARCHAR);
            ps.setNull(i++, Types.VARCHAR);
        } else if (responsable instanceof TransportistaExterno) {
            TransportistaExterno transportista = (TransportistaExterno) responsable;
            ps.setString(i++, "EXTERNO");
            ps.setNull(i++, Types.INTEGER);
            ps.setString(i++, transportista.getNombreCompleto());
            ps.setString(i++, transportista.getTelefono());
        } else {
            throw new SQLException("Tipo de responsable de traslado no válido.");
        }

        ps.setString(i++, obtenerTipo(trabajo));
        ps.setString(i++, trabajo.getEstado().name());
        if (actualizar) {
            ps.setInt(i, trabajo.getId());
        }
    }

    private String obtenerTipo(TrabajoDental trabajo)
    {
        if (trabajo instanceof ProtesisFija) {
            return "FIJA";
        } else if (trabajo instanceof ProtesisRemovible) {
            return "REMOVIBLE";
        } else {
            throw new IllegalArgumentException("Tipo de trabajo dental no reconocido.");
        }
    }

    private void insertarDatosEspecificos(Connection conexion, TrabajoDental trabajo) throws SQLException
    {
        if (trabajo instanceof ProtesisFija)
        {
            ProtesisFija fija = (ProtesisFija) trabajo;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_PROTESIS_FIJA))
            {
                ps.setInt(1, trabajo.getId());
                ps.setString(2, fija.getMaterial().name());
                ps.setInt(3, fija.getCantidad());
                ps.setBigDecimal(4, fija.getValorUnitario());
                ps.executeUpdate();
            }
        } else if (trabajo instanceof ProtesisRemovible) {
            ProtesisRemovible removible = (ProtesisRemovible) trabajo;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_PROTESIS_REMOVIBLE))
            {
                ps.setInt(1, trabajo.getId());
                ps.setString(2, removible.getEstructura().name());
                ps.setInt(3, removible.getCantidad());
                ps.setBigDecimal(4, removible.getValorUnitario());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarDatosEspecificos(Connection conexion, TrabajoDental trabajo) throws SQLException
    {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR_PROTESIS_FIJA))
        {
            ps.setInt(1, trabajo.getId());
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR_PROTESIS_REMOVIBLE))
        {
            ps.setInt(1, trabajo.getId());
            ps.executeUpdate();
        }
        insertarDatosEspecificos(conexion, trabajo);
    }

    private void cargarTecnicos(Connection conexion, TrabajoDental trabajo) throws SQLException
    {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TECNICOS_TRABAJO))
        {
            ps.setInt(1, trabajo.getId());
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next()) {
                    Trabajador tecnico = new Trabajador(
                        rs.getInt("id"),
                        rs.getString("nombre_completo"),
                        FuncionTrabajador.valueOf(rs.getString("funcion"))
                    );
                    trabajo.agregarTecnico(tecnico);
                }
            }
        }
    }
    /**
    * Construye un objeto TrabajoDental utilizando los datos obtenidos y su correspondiente detalle de prótesis.
    * @param conexion conexión activa con la base de datos.
    * @param rs ResultSet que contiene los datos generales del trabajo.
    * @return ProtesisFija || ProtesisRemovible
    **/
    private TrabajoDental construirTrabajo(Connection conexion, ResultSet rs) throws SQLException
    {
        int id = rs.getInt("id");
        int dentistaId = rs.getInt("dentista_id");
        Paciente paciente = obtenerPaciente(conexion, rs.getInt("paciente_id"));
        ClinicaDental clinica = obtenerClinica(conexion, rs.getInt("clinica_id"));
        Dentista dentista = null;
        for (Dentista d : clinica.getDentistas()) {
            if (d.getId() == dentistaId) {
                dentista = d;
                break;
            }
        }
        if (dentista == null) {
            dentista = obtenerDentista(conexion, dentistaId);
            clinica.agregarDentista(dentista);
        }
        ResponsableTraslado responsable = obtenerResponsable(conexion, rs);
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        String indicaciones = rs.getString("indicaciones_especiales");
        LocalDateTime fechaRetiro = rs.getTimestamp("fecha_retiro").toLocalDateTime();
        String tipo = rs.getString("tipo");
        String estadoStr = rs.getString("estado");
        
        String sql;

        if ("FIJA".equals(tipo)) {
            sql = SQL_OBTENER_DETALLE_PROTESIS_FIJA;
        } else if ("REMOVIBLE".equals(tipo)) {
            sql = SQL_OBTENER_DETALLE_PROTESIS_REMOVIBLE;
        } else {
            throw new SQLException("Tipo de trabajo dental desconocido.");
        }

        TrabajoDental trabajo;
        try (PreparedStatement ps = conexion.prepareStatement(sql))
        {
            ps.setInt(1, id);
            try (ResultSet detalle = ps.executeQuery())
            {
                if (!detalle.next()) {
                    throw new SQLException("No se encontraron los datos de la prótesis.");
                }
                if ("FIJA".equals(tipo)) {
                    trabajo = new ProtesisFija(
                        codigo,
                        paciente,
                        clinica,
                        dentista,
                        descripcion,
                        indicaciones,
                        fechaRetiro,
                        responsable,
                        TipoMaterial.valueOf(detalle.getString("material")),
                        detalle.getInt("cantidad_unidades"),
                        detalle.getBigDecimal("valor_unitario")
                    );
                } else {
                    trabajo = new ProtesisRemovible(
                        codigo,
                        paciente,
                        clinica,
                        dentista,
                        descripcion,
                        indicaciones,
                        fechaRetiro,
                        responsable,
                        TipoEstructura.valueOf(detalle.getString("estructura")),
                        detalle.getInt("cantidad_piezas"),
                        detalle.getBigDecimal("valor_unitario")
                    );
                }
            }
        }
        trabajo.setId(id);
        cargarTecnicos(conexion, trabajo);
        if (estadoStr != null && !estadoStr.isBlank()) {
            trabajo.setEstado(EstadoTrabajo.valueOf(estadoStr));
        }
        return trabajo;
    }

    /**
    * Obtiene paciente mediante su ID.
    * @param conexion conexión activa con la base de datos.
    * @param id identificador del paciente que se desea obtener.
    * @return objeto Paciente con su ID, identificador de clínica y nombre completo.
    **/
    private Paciente obtenerPaciente(Connection conexion, int id) throws SQLException
    {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_PACIENTE))
        {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery())
            {
                if (!rs.next()) {
                    throw new SQLException("No se encontró el paciente con ID " + id + ".");
                }
                Paciente paciente = new Paciente(
                    rs.getInt("id"),
                    rs.getString("identificador_clinica"),
                    rs.getString("nombre_completo")
                );
                return paciente;
            }
        }
    }

    /**
    * Obtiene clínica mediante su ID incluyendo dentistas asociados a ella.
    * @param conexion conexión activa con la base de datos.
    * @param id identificador de la clínica que se desea obtener.
    * @return ClinicaDental con sus datos y dentistas asociados.
    **/
    private ClinicaDental obtenerClinica(Connection conexion, int id) throws SQLException
    {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_CLINICA))
        {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery())
            {
                if (!rs.next()) {
                    throw new SQLException("No se encontró la clínica con ID " + id + ".");
                }
                ClinicaDental clinica = new ClinicaDental(
                    rs.getInt("id"),
                    rs.getString("razon_social"),
                    rs.getString("direccion"),
                    rs.getString("comuna"),
                    rs.getString("telefono")
                );
                try (PreparedStatement psDent = conexion.prepareStatement(SQL_OBTENER_DENTISTAS_CLINICA))
                {
                    psDent.setInt(1, id);
                    try (ResultSet rsDent = psDent.executeQuery())
                    {
                        while (rsDent.next())
                        {
                            Dentista dentista = new Dentista(
                                rsDent.getInt("id"),
                                rsDent.getString("nombre_completo"),
                                rsDent.getString("telefono")
                            );
                            clinica.agregarDentista(dentista);
                        }
                    }
                }
                return clinica;
            }
        }
    }

    /**
    * Obtiene dentista mediante su ID.
    * @param conexion conexión activa con la base de datos.
    * @param id identificador del dentista que se desea obtener.
    * @return objeto Dentista con los datos recuperados.
    */
    private Dentista obtenerDentista(Connection conexion, int id) throws SQLException
    {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_DENTISTA))
        {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery())
            {
                if (!rs.next()) {
                    throw new SQLException("No se encontró el dentista con ID " + id + ".");
                }
                Dentista dentista = new Dentista(
                    rs.getInt("id"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono")
                );
                return dentista;
            }
        }
    }

    /**
    * Obtiene responsable del retiro de un trabajo. <br>
    * Si el responsable es un trabajador, recupera sus datos desde la base de datos. <br>
    * Si es un transportista externo, utiliza los datos almacenados
    * directamente en el registro del trabajo dental.
    * @param conexion conexión activa con la base de datos.
    * @param rs ResultSet que contiene los datos del responsable del retiro.
    * @return objeto Trabajador o TransportistaExterno según corresponda.
    **/
    private ResponsableTraslado obtenerResponsable(Connection conexion, ResultSet rs) throws SQLException
    {
        String tipo = rs.getString("responsable_retiro_tipo");

        if ("TRABAJADOR".equals(tipo)) {
            int id = rs.getInt("responsable_retiro_trabajador_id");

            try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TRABAJADOR))
            {
                ps.setInt(1, id);
                try (ResultSet trabajador = ps.executeQuery())
                {
                    if (!trabajador.next()) {
                        throw new SQLException("No se encontró el trabajador responsable con ID " + id + ".");
                    }
                    Trabajador responsable = new Trabajador(
                        trabajador.getInt("id"),
                        trabajador.getString("nombre_completo"),
                        FuncionTrabajador.valueOf(trabajador.getString("funcion"))
                    );
                    return responsable;
                }
            }
        } else if ("EXTERNO".equals(tipo)) {
            TransportistaExterno responsable = new TransportistaExterno(
                rs.getString("responsable_retiro_nombre"),
                rs.getString("responsable_retiro_telefono")
            );
            return responsable;
        }
        throw new SQLException("Tipo de responsable de retiro desconocido.");
    }






    @Override public void insertarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_TECNICO))
        {
            ps.setInt(1, trabajoId);
            ps.setInt(2, trabajadorId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al asignar el técnico: " + e.getMessage(), e);
        }
    }

    @Override public void actualizarTecnico(int trabajoId, int tecnicoActualId, int nuevoTecnicoId) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_TECNICO))
        {
            ps.setInt(1, nuevoTecnicoId);
            ps.setInt(2, trabajoId);
            ps.setInt(3, tecnicoActualId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la asignación que se desea modificar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al modificar el técnico: " + e.getMessage(), e);
        }
    }

    @Override public void eliminarTecnico(int trabajoId, int trabajadorId) throws PersistenciaException
    {
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR_TECNICO))
        {
            ps.setInt(1, trabajoId);
            ps.setInt(2, trabajadorId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la asignación que se desea eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el técnico: " + e.getMessage(), e);
        }
    }
}