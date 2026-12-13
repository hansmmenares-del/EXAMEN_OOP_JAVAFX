
package cl.laboratoriodental.controller;

import cl.laboratoriodental.model.Trabajador;
import cl.laboratoriodental.model.TrabajoDental;
import cl.laboratoriodental.dao.PersistenciaException;
import cl.laboratoriodental.repository.LaboratorioRepository;
import cl.laboratoriodental.model.constants.FuncionTrabajador;
import cl.laboratoriodental.repository.LaboratorioRepositoryImpl;

import java.util.List;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.util.StringConverter;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.collections.FXCollections;
import javafx.beans.property.SimpleStringProperty;

public class TerciaryController
{
    @FXML private TableView<TrabajoDental> tablaTrabajos;
    @FXML private TableColumn<TrabajoDental, String> colCodigo;
    @FXML private TableColumn<TrabajoDental, String> colPaciente;
    @FXML private TableColumn<TrabajoDental, String> colEstado;

    @FXML private TableView<Trabajador> tablaTecnicos;
    @FXML private TableColumn<Trabajador, String> colNombreTecnico;
    @FXML private TableColumn<Trabajador, String> colFuncion;

    @FXML private ComboBox<Trabajador> cbTecnico;
    @FXML private Label lblCantidad;
    @FXML private Label lblMensaje;

    private final LaboratorioRepository repository = new LaboratorioRepositoryImpl();

    @FXML
    public void initialize()
    {
        configurarTablas();
        configurarComboBox();

        tablaTrabajos.getSelectionModel().selectedItemProperty().addListener(
            (observable, anterior, actual) -> cargarTecnicos(actual)
        );

        cargarDatos();
    }

    private void configurarTablas()
    {
        colCodigo.setCellValueFactory(
            celda -> new SimpleStringProperty(celda.getValue().getCodigo())
        );

        colPaciente.setCellValueFactory(
            celda -> new SimpleStringProperty(
                celda.getValue().getPaciente().getNombreCompleto()
            )
        );

        colEstado.setCellValueFactory(
            celda -> new SimpleStringProperty(
                celda.getValue().getEstado().name()
            )
        );

        colNombreTecnico.setCellValueFactory(
            celda -> new SimpleStringProperty(
                celda.getValue().getNombreCompleto()
            )
        );

        colFuncion.setCellValueFactory(
            celda -> new SimpleStringProperty(
                celda.getValue().getFuncion().name()
            )
        );
    }

    private void configurarComboBox()
    {
        cbTecnico.setConverter(new StringConverter<Trabajador>() {

            @Override
            public String toString(Trabajador trabajador)
            {
                if (trabajador == null) {
                    return "";
                }

                return trabajador.getNombreCompleto();
            }

            @Override
            public Trabajador fromString(String texto)
            {
                return null;
            }
        });
    }

    private void cargarDatos()
    {
        try {
            List<TrabajoDental> trabajos = repository.obtenerTrabajos();
            List<Trabajador> trabajadores = repository.obtenerTrabajadores();

            tablaTrabajos.setItems(
                FXCollections.observableArrayList(trabajos)
            );

            cbTecnico.setItems(FXCollections.observableArrayList());

            for (Trabajador trabajador : trabajadores) {
                if (trabajador.getFuncion() == FuncionTrabajador.TECNICO) {
                    cbTecnico.getItems().add(trabajador);
                }
            }

            lblMensaje.setText("Datos cargados correctamente.");

        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al cargar los datos: " + e.getMessage());
        }
    }

    private void cargarTecnicos(TrabajoDental trabajo)
    {
        if (trabajo == null) {
            tablaTecnicos.setItems(FXCollections.observableArrayList());
            lblCantidad.setText("Técnicos asignados: 0 / 3");
            return;
        }

        tablaTecnicos.setItems(
            FXCollections.observableArrayList(trabajo.getTecnicos())
        );

        lblCantidad.setText(
            "Técnicos asignados: " +
            trabajo.getTecnicos().size() + " / " +
            TrabajoDental.MAX_TECNICOS
        );
    }

    @FXML
    private void onAgregarTecnico()
    {
        TrabajoDental trabajo = tablaTrabajos.getSelectionModel().getSelectedItem();
        Trabajador tecnico = cbTecnico.getValue();

        if (trabajo == null || tecnico == null) {
            lblMensaje.setText("Seleccione un trabajo y un técnico.");
            return;
        }

        try {
            repository.asignarTecnico(trabajo.getId(), tecnico.getId());

            recargarTrabajo(trabajo.getId());
            lblMensaje.setText("Técnico asignado correctamente.");

        } catch (PersistenciaException | IllegalArgumentException | IllegalStateException e) {
            lblMensaje.setText("No se pudo asignar el técnico: " + e.getMessage());
        }
    }

    @FXML
    private void onReemplazarTecnico()
    {
        TrabajoDental trabajo = tablaTrabajos.getSelectionModel().getSelectedItem();
        Trabajador actual = tablaTecnicos.getSelectionModel().getSelectedItem();
        Trabajador nuevo = cbTecnico.getValue();

        if (trabajo == null || actual == null || nuevo == null) {
            lblMensaje.setText("Seleccione el trabajo, el técnico asignado y el reemplazo.");
            return;
        }

        try {
            repository.reemplazarTecnico(
                trabajo.getId(),
                actual.getId(),
                nuevo.getId()
            );

            recargarTrabajo(trabajo.getId());
            lblMensaje.setText("Técnico reemplazado correctamente.");

        } catch (PersistenciaException | IllegalArgumentException | IllegalStateException e) {
            lblMensaje.setText("No se pudo reemplazar el técnico: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminarTecnico()
    {
        TrabajoDental trabajo = tablaTrabajos.getSelectionModel().getSelectedItem();
        Trabajador tecnico = tablaTecnicos.getSelectionModel().getSelectedItem();

        if (trabajo == null || tecnico == null) {
            lblMensaje.setText("Seleccione un trabajo y un técnico asignado.");
            return;
        }

        try {
            repository.eliminarTecnico(trabajo.getId(), tecnico.getId());

            recargarTrabajo(trabajo.getId());
            lblMensaje.setText("Técnico eliminado correctamente.");

        } catch (PersistenciaException | IllegalArgumentException | IllegalStateException e) {
            lblMensaje.setText("No se pudo eliminar el técnico: " + e.getMessage());
        }
    }

    private void recargarTrabajo(int trabajoId) throws PersistenciaException
    {
        List<TrabajoDental> trabajos = repository.obtenerTrabajos();

        tablaTrabajos.setItems(
            FXCollections.observableArrayList(trabajos)
        );

        for (TrabajoDental trabajo : trabajos) {
            if (trabajo.getId() == trabajoId) {
                tablaTrabajos.getSelectionModel().select(trabajo);
                break;
            }
        }
    }

    @FXML
    private void onCerrar()
    {
        Stage ventana = (Stage) tablaTrabajos.getScene().getWindow();
        ventana.close();
    }
}
