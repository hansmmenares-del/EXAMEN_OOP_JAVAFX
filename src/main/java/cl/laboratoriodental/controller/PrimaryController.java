package cl.laboratoriodental.controller;

import cl.laboratoriodental.model.ProtesisFija;
import cl.laboratoriodental.model.ProtesisRemovible;
import cl.laboratoriodental.model.Trabajador;
import cl.laboratoriodental.model.TrabajoDental;
import cl.laboratoriodental.model.TransportistaExterno;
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
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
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

    /**
    * Muestra una ventana emergente con la información detallada de un trabajo dental.
    * <p>
    * Datos generales: identificador, código, tipo, estado, descripción, indicaciones especiales y fecha de retiro.
    * <p>
    * Paciente: identificador, código de identificación de la clínica y nombre completo.
    * <p>
    * Clínica: identificador, razón social, dirección y comuna.
    * <p>
    * Dentista: identificador y nombre completo.
    * <p>
    * Responsable del retiro: identifica si corresponde a un trabajador del laboratorio o a un transportista externo y muestra los datos correspondientes.
    * <p>
    * Prótesis: muestra el material y la cantidad de unidades cuando se trata de una prótesis fija, o la estructura y cantidad de piezas cuando se trata de una prótesis removible.
    * <p>
    * Precio total: obtiene el valor calculado mediante {@link TrabajoDental#calcularPrecio()}.
    **/
    @FXML private void onVerSeleccion()
    {
        TrabajoDental seleccion = tablaTrabajos.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            lblMensaje.setText("Seleccione un trabajo de la tabla.");
            return;
        }
        try
        {
            TrabajoDental trabajo = repository.obtenerTrabajoPorId(seleccion.getId());
            if (trabajo == null) {
                lblMensaje.setText("No se encontró el trabajo seleccionado.");
                return;
            }
            String informacion =
                "DATOS GENERALES"
                +
                "\n\n"
                +
                "ID: " + trabajo.getId()
                +
                "\n"
                +
                "Código: " + trabajo.getCodigo()
                +
                "\n"
                +
                "Tipo: " + trabajo.getTipo()
                +
                "\n"
                +
                "Estado: " + trabajo.getEstado()
                +
                "\n"
                +
                "Descripción: " + trabajo.getDescripcion() +
                "\n"
                +
                "Indicaciones especiales: " + (trabajo.getIndicacionesEspeciales() == null ? "Sin indicaciones" : trabajo.getIndicacionesEspeciales())
                +
                "\n"
                +
                "Fecha de retiro: " + trabajo.getFechaRetiro().format(FORMATO_FECHA)
                +
                "\n\n"
                +
                "DATOS DEL PACIENTE" +
                "\n\n"
                +
                "ID: " + trabajo.getPaciente().getId()
                +
                "\n"
                +
                "Identificador clínica: " + trabajo.getPaciente().getIdentificadorClinica()
                +
                "\n"
                +
                "Nombre: " + trabajo.getPaciente().getNombreCompleto()
                +
                "\n\n"
                +
                "DATOS DE LA CLÍNICA"
                +
                "\n\n"
                +
                "ID: " + trabajo.getClinica().getId()
                +
                "\n"
                +
                "Razón social: " + trabajo.getClinica().getRazonSocial()
                +
                "\n"
                +
                "Dirección: " + trabajo.getClinica().getDireccion()
                +
                "\n"
                +
                "Comuna: " + trabajo.getClinica().getComuna()
                +
                "\n\n"
                +
                "DATOS DEL DENTISTA"
                +
                "\n\n"
                +
                "ID: " + trabajo.getDentista().getId()
                +
                "\n"
                +
                "Nombre: " + trabajo.getDentista().getNombreCompleto()
                +
                "\n\n"
                +
                "RESPONSABLE DEL RETIRO"
                +
                "\n\n";
            if (trabajo.getResponsableRetiro() instanceof Trabajador) {
                Trabajador trabajador = (Trabajador) trabajo.getResponsableRetiro();
                informacion +=
                    "Tipo: TRABAJADOR"
                    +
                    "\n"
                    +
                    "ID: " + trabajador.getId()
                    +
                    "\n"
                    +
                    "Nombre: " + trabajador.getNombreCompleto()
                    +
                    "\n";
            } else if (trabajo.getResponsableRetiro() instanceof TransportistaExterno) {
                TransportistaExterno externo =
                    (TransportistaExterno) trabajo.getResponsableRetiro();
                informacion +=
                    "Tipo: EXTERNO"
                    +
                    "\n"
                    +
                    "Nombre: " + externo.getNombreCompleto()
                    +
                    "\n"
                    +
                    "Teléfono: " + externo.getTelefono()
                    +
                    "\n";
            }
            informacion +=
                "\n"
                +
                "DATOS DE LA PRÓTESIS"
                +
                "\n\n";
            if (trabajo instanceof ProtesisFija) {
                ProtesisFija fija = (ProtesisFija) trabajo;
                informacion +=
                    "Material: " + fija.getMaterial()
                    +
                    "\n"
                    +
                    "Cantidad de unidades: " + fija.getCantidad()
                    +
                    "\n"
                    +
                    "Valor unitario: $" + fija.getValorUnitario()
                    +
                    "\n";

            } else if (trabajo instanceof ProtesisRemovible) {
                ProtesisRemovible removible = (ProtesisRemovible) trabajo;
                informacion +=
                    "Estructura: " + removible.getEstructura()
                    +
                    "\n"
                    +
                    "Cantidad de piezas: " + removible.getCantidad()
                    +
                    "\n"
                    +
                    "Valor unitario: $" + removible.getValorUnitario()
                    +
                    "\n";
                }
            informacion +=
                "\n"
                +
                "PRECIO TOTAL"
                +
                "\n\n"
                +
                "$" + trabajo.calcularPrecio().toPlainString();

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Información del trabajo dental");
            alerta.setHeaderText(trabajo.getCodigo());
            TextArea areaTexto = new TextArea(informacion);
            areaTexto.setEditable(false);
            areaTexto.setWrapText(true);
            areaTexto.setPrefColumnCount(65);
            areaTexto.setPrefRowCount(25);
            alerta.getDialogPane().setContent(areaTexto);
            alerta.getDialogPane().setPrefWidth(650);
            alerta.getDialogPane().setPrefHeight(550);
            alerta.showAndWait();
            lblMensaje.setText("Información consultada: " + trabajo.getCodigo());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al consultar el trabajo: " + e.getMessage());
        }
    }

    @FXML private void onEliminarSeleccion()
    {
        TrabajoDental seleccion = tablaTrabajos.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            lblMensaje.setText("Seleccione un trabajo para eliminar.");
            return;
        }
        try
        {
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
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/laboratoriodental/view/secondary.fxml"));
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
                ventana.setMinHeight(1000);
                ventana.showAndWait();

                if (controller.isGuardado()) {
                    cargarDesdeBD();
                }
            }
        catch (IOException e) {
            lblMensaje.setText("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML private void onGestionarTecnicos()
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/laboratoriodental/view/terciary.fxml"));
            Scene scene = new Scene(loader.load());
            Stage ventana = new Stage();
            ventana.setTitle("Asignación de técnicos");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaTrabajos.getScene().getWindow());
            ventana.setScene(scene);
            ventana.showAndWait();
            cargarDesdeBD();
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la gestión de técnicos: " + e.getMessage());
        }
    }
}