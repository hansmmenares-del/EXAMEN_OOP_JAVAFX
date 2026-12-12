package cl.laboratoriodental.controller;

import cl.laboratoriodental.model.TrabajoDental;
import cl.laboratoriodental.dao.PersistenciaException;
import cl.laboratoriodental.model.constants.EstadoTrabajo;
import cl.laboratoriodental.repository.LaboratorioRepository;
import cl.laboratoriodental.repository.LaboratorioRepositoryImpl;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;

import java.util.Locale;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class PrimaryController
{
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML private TableView<TrabajoDental> tablaTrabajos;
        @FXML private TableColumn<TrabajoDental, String> colCodigo;
        @FXML private TableColumn<TrabajoDental, String> colPaciente;
        @FXML private TableColumn<TrabajoDental, String> colClinica;
        @FXML private TableColumn<TrabajoDental, String> colTipo;
        @FXML private TableColumn<TrabajoDental, String> colEstado;
        @FXML private TableColumn<TrabajoDental, String> colPrecio;
        @FXML private TableColumn<TrabajoDental, String> colFecha;
        
    private FilteredList<TrabajoDental> trabajosFiltrados;
    private final LaboratorioRepository repository = new LaboratorioRepositoryImpl();
    private final ObservableList<TrabajoDental> listaMaestra = FXCollections.observableArrayList();
    
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;
    @FXML private Label lblCapacidad;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbEstado;


    @FXML private void initialize()
    {
        configurarTabla();
        cbEstado.setItems(FXCollections.observableArrayList("Todos los estados"));
        for (EstadoTrabajo est : EstadoTrabajo.values()) {
            cbEstado.getItems().add(est.name());
        }
        cbEstado.setValue("Todos los estados");
        trabajosFiltrados = new FilteredList<>(listaMaestra, t -> true);
        tablaTrabajos.setItems(trabajosFiltrados);
        tablaTrabajos.setPlaceholder(new Label("No hay trabajos registrados en la base de datos."));
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        cbEstado.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        cargarDesdeBD();
    }
    
    @FXML private void onRecargar()
    {
        cargarDesdeBD();
    }

    @FXML private void onLimpiarFiltros()
    {
        txtBuscar.clear();
        cbEstado.setValue("Todos los estados");
        lblMensaje.setText("Filtros restablecidos.");
    }

    @FXML private void onNuevo()
    {
        abrirFormulario(null);
    }

    @FXML private void onEditarSeleccion()
    {
        TrabajoDental seleccion = tablaTrabajos.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            lblMensaje.setText("Seleccione un trabajo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccion);
    }

    @FXML private void onAvanzarEstado()
    {
        TrabajoDental seleccion = tablaTrabajos.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            lblMensaje.setText("Seleccione un trabajo para avanzar su estado.");
            return;
        }
        EstadoTrabajo siguiente = seleccion.getEstado().siguiente();
        if (siguiente == null) {
            lblMensaje.setText("El trabajo " + seleccion.getCodigo() + " ya se encuentra en estado ENTREGADO.");
            return;
        }
        try {
                repository.actualizarEstadoTrabajo(seleccion.getId(), siguiente);
                cargarDesdeBD();
                lblMensaje.setText("Trabajo " + seleccion.getCodigo() + " actualizado a estado " + siguiente.name() + ".");
            }
        catch (PersistenciaException e) {
            lblMensaje.setText("Error al actualizar estado: " + e.getMessage());
        }
    }

    @FXML private void onVerSeleccion()
    {
        TrabajoDental seleccion = tablaTrabajos.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            lblMensaje.setText("Seleccione un trabajo de la tabla.");
            return;
        } else {
        lblMensaje.setText(
            seleccion.getCodigo() +
            " | " + seleccion.getTipo() +
            " | Paciente: " +
            seleccion.getPaciente().getNombreCompleto() +
            " | Dentista: " +
            seleccion.getDentista().getNombreCompleto() +
            " | Estado: " +
            seleccion.getEstado().name() +
            " | Total: $" +
            seleccion.calcularPrecio().toPlainString());
        }
    }

    @FXML private void onEliminarSeleccion()
    {
        TrabajoDental seleccion = tablaTrabajos.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            lblMensaje.setText("Seleccione un trabajo para eliminar.");
            return;
        }
        try {
                repository.eliminarTrabajo(seleccion.getId());
                cargarDesdeBD();
                lblMensaje.setText("Trabajo " + seleccion.getCodigo() + " eliminado de MariaDB.");
            }
        catch (PersistenciaException e) {
            lblMensaje.setText("Error al eliminar en MariaDB: " + e.getMessage());
        }
    }

    private void configurarTabla()
    {
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colClinica.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClinica().getRazonSocial()));
        colPaciente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaciente().getNombreCompleto()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaRetiro().format(FORMATO_FECHA)));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().calcularPrecio().toPlainString()));
    }

    private void cargarDesdeBD()
    {
        try {
                listaMaestra.setAll(repository.obtenerTrabajos());
                int activos = repository.contarTrabajosActivos();
                lblCapacidad.setText(activos + " / 50");
                aplicarFiltros();
                lblMensaje.setText("Datos cargados desde MariaDB (" + listaMaestra.size() + " registros).");
            }
        catch (PersistenciaException e) {
            lblMensaje.setText("Error de conexión/consulta MariaDB: " + e.getMessage());
        }
    }

    private void aplicarFiltros()
    {
        String estado = cbEstado.getValue();
        String texto = txtBuscar.getText() == null ? "" :
            txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        trabajosFiltrados.setPredicate(
            trabajo ->
            {
                boolean coincideTexto = texto.isEmpty()
                    || trabajo.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    || trabajo.getPaciente().getNombreCompleto().toLowerCase(Locale.ROOT).contains(texto)
                    || trabajo.getClinica().getRazonSocial().toLowerCase(Locale.ROOT).contains(texto);
                boolean coincideEstado = estado == null
                    || "Todos los estados".equals(estado)
                    || trabajo.getEstado().name().equals(estado);
                return coincideTexto && coincideEstado;
            }
        );
        actualizarContador();
    }

    private void actualizarContador()
    {
        if (lblTotal != null && trabajosFiltrados != null) {
            lblTotal.setText(String.valueOf(trabajosFiltrados.size()));
        }
    }

    private void abrirFormulario(TrabajoDental trabajoEditar)
    {
        try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/laboratoriodental/secondary.fxml"));
                Scene scene = new Scene(loader.load());

                SecondaryController controller = loader.getController();
                if (trabajoEditar != null) {
                    controller.cargarTrabajo(trabajoEditar);
                }

                Stage ventana = new Stage();
                ventana.setTitle(trabajoEditar == null ? "Nuevo trabajo dental" : "Editar trabajo " + trabajoEditar.getCodigo());
                ventana.initModality(Modality.APPLICATION_MODAL);
                ventana.initOwner(tablaTrabajos.getScene().getWindow());
                ventana.setScene(scene);
                ventana.setMinWidth(820);
                ventana.setMinHeight(700);
                ventana.showAndWait();

                if (controller.isGuardado()) {
                    cargarDesdeBD();
                }
            }
        catch (IOException e) {
            lblMensaje.setText("No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}