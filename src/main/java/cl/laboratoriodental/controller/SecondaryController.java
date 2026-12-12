package cl.laboratoriodental.controller;

import cl.laboratoriodental.model.*;
import cl.laboratoriodental.model.constants.*;
import cl.laboratoriodental.dao.PersistenciaException;
import cl.laboratoriodental.repository.LaboratorioRepository;
import cl.laboratoriodental.model.interfaces.ResponsableTraslado;
import cl.laboratoriodental.repository.LaboratorioRepositoryImpl;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.collections.FXCollections;

import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SecondaryController
{

    private final LaboratorioRepository repository = new LaboratorioRepositoryImpl();
    private TrabajoDental trabajoEditar;
    private boolean guardado = false;

    @FXML private Label lblTitulo;
    @FXML private Button btnGuardar;
    @FXML private Label lblSubtitulo;

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<EstadoTrabajo> cbEstadoTrabajo;

    @FXML private DatePicker dpFechaRetiro;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtHoraRetiro;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtIndicaciones;

    @FXML private TextField txtPaciente;
    @FXML private TextField txtIdPaciente;
    @FXML private TextField txtIdentificadorPaciente;

    @FXML private TextField txtClinica;
    @FXML private TextField txtDentista;
    @FXML private TextField txtIdClinica;
    @FXML private TextField txtIdDentista;
    @FXML private TextField txtComunaClinica;
    @FXML private TextField txtDireccionClinica;

    @FXML private ComboBox<String> cbTipoResponsable;

    @FXML private TextField txtIdTrabajador;
    @FXML private TextField txtResponsable;
    @FXML private TextField txtTelefonoResponsable;

    @FXML private VBox paneFija;
    @FXML private ComboBox<String> cbMaterial;

    @FXML private TextField txtCantidadFija;
    @FXML private TextField txtValorFija;

    @FXML private VBox paneRemovible;

    @FXML private ComboBox<String> cbEstructura;
    @FXML private TextField txtCantidadRemovible;
    @FXML private TextField txtValorRemovible;

    @FXML private Label lblMensaje;

    @FXML private void initialize()
    {
        cbTipo.getItems().addAll("Prótesis fija", "Prótesis removible");
        cbEstadoTrabajo.setItems(FXCollections.observableArrayList(EstadoTrabajo.values()));
        cbEstadoTrabajo.setValue(EstadoTrabajo.RETIRADO);
        cbTipoResponsable.getItems().addAll("TRABAJADOR", "EXTERNO");
        cbMaterial.getItems().addAll("ZIRCONIA", "DISILICATO_DE_LITIO", "METAL_PORCELANA");
        cbEstructura.getItems().addAll("ACRILICA", "METALICA");
        dpFechaRetiro.setValue(LocalDate.now());
        txtHoraRetiro.setText("09:00");
        paneFija.setVisible(false);
        paneFija.setManaged(false);
        paneRemovible.setVisible(false);
        paneRemovible.setManaged(false);

        txtIdTrabajador.setDisable(true);
        txtTelefonoResponsable.setDisable(true);
    }

    public boolean isGuardado()
    {
        return guardado;
    }

    public void cargarTrabajo(TrabajoDental trabajo)
    {
        this.trabajoEditar = trabajo;

        lblTitulo.setText("Editar trabajo dental");
        lblSubtitulo.setText("ID BD: " + trabajo.getId() + " · " + trabajo.getCodigo());
        btnGuardar.setText("Actualizar");

        txtCodigo.setText(trabajo.getCodigo());
        txtCodigo.setDisable(true);
        cbEstadoTrabajo.setValue(trabajo.getEstado());

        dpFechaRetiro.setValue(trabajo.getFechaRetiro().toLocalDate());
        txtHoraRetiro.setText(trabajo.getFechaRetiro().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        txtDescripcion.setText(trabajo.getDescripcion());
        
        if (trabajo.getIndicacionesEspeciales() != null) {
            txtIndicaciones.setText(trabajo.getIndicacionesEspeciales());
        } else {
            txtIndicaciones.setText("");
        }

        txtIdPaciente.setText(String.valueOf(trabajo.getPaciente().getId()));
        txtIdentificadorPaciente.setText(trabajo.getPaciente().getIdentificadorClinica());
        txtPaciente.setText(trabajo.getPaciente().getNombreCompleto());

        txtIdClinica.setText(String.valueOf(trabajo.getClinica().getId()));
        txtClinica.setText(trabajo.getClinica().getRazonSocial());
        txtDireccionClinica.setText(trabajo.getClinica().getDireccion());
        txtComunaClinica.setText(trabajo.getClinica().getComuna());

        txtIdDentista.setText(String.valueOf(trabajo.getDentista().getId()));
        txtDentista.setText(trabajo.getDentista().getNombreCompleto());

        ResponsableTraslado resp = trabajo.getResponsableRetiro();
        if (resp instanceof Trabajador) {
            Trabajador t = (Trabajador) resp;
            cbTipoResponsable.setValue("TRABAJADOR");
            onResponsableCambiado();
            txtIdTrabajador.setText(String.valueOf(t.getId()));
            txtResponsable.setText(t.getNombreCompleto());
        } else if (resp instanceof TransportistaExterno) {
            TransportistaExterno ext = (TransportistaExterno) resp;
            cbTipoResponsable.setValue("EXTERNO");
            onResponsableCambiado();
            txtResponsable.setText(ext.getNombreCompleto());
            if (ext.getTelefono() != null) {
                txtTelefonoResponsable.setText(ext.getTelefono());
            } else {
                txtTelefonoResponsable.setText("");
            }
        }

        if (trabajo instanceof ProtesisFija) {
            ProtesisFija fija = (ProtesisFija) trabajo;
            cbTipo.setValue("Prótesis fija");
            onTipoCambiado();
            cbMaterial.setValue(fija.getMaterial().name());
            txtCantidadFija.setText(String.valueOf(fija.getCantidad()));
            txtValorFija.setText(fija.getValorUnitario().toPlainString());
        } else if (trabajo instanceof ProtesisRemovible) {
            ProtesisRemovible rem = (ProtesisRemovible) trabajo;
            cbTipo.setValue("Prótesis removible");
            onTipoCambiado();
            cbEstructura.setValue(rem.getEstructura().name());
            txtCantidadRemovible.setText(String.valueOf(rem.getCantidad()));
            txtValorRemovible.setText(rem.getValorUnitario().toPlainString());
        }
    }

    @FXML private void onTipoCambiado()
    {
        boolean fija = "Prótesis fija".equals(cbTipo.getValue());
        boolean removible = "Prótesis removible".equals(cbTipo.getValue());

        paneFija.setVisible(fija);
        paneFija.setManaged(fija);
        paneRemovible.setVisible(removible);
        paneRemovible.setManaged(removible);
    }

    @FXML private void onResponsableCambiado()
    {
        boolean trabajador = "TRABAJADOR".equals(cbTipoResponsable.getValue());
        boolean externo = "EXTERNO".equals(cbTipoResponsable.getValue());

        txtIdTrabajador.setDisable(!trabajador);
        txtTelefonoResponsable.setDisable(!externo);
    }

    @FXML private void onVistaPrevia()
    {
        if (cbTipo.getValue() == null ||
            txtCodigo.getText().trim().isEmpty() ||
            txtPaciente.getText().trim().isEmpty()) {
                lblMensaje.setText("Vista previa incompleta: indique tipo, código y paciente.");
                return;
        } else {
            lblMensaje.setText(
                "Vista previa: " + txtCodigo.getText().trim() +
                " · " + cbTipo.getValue() +
                " · Paciente: " + txtPaciente.getText().trim()
            );
        }
    }

    @FXML private void onRegistrar()
    {
        try {
                if (cbTipo.getValue() == null) {
                    lblMensaje.setText("Seleccione el tipo de prótesis.");
                    return;
                }

                String codigo = txtCodigo.getText().trim();

                LocalDate fecha = dpFechaRetiro.getValue();
                if (fecha == null) {
                    lblMensaje.setText("Seleccione la fecha de retiro.");
                    return;
                }

                LocalTime hora;
                try {
                    String horaStr = txtHoraRetiro.getText().trim();

                    if (horaStr.isEmpty()) {
                        hora = LocalTime.of(9, 0);
                    } else {
                        hora = LocalTime.parse(
                            horaStr,
                            DateTimeFormatter.ofPattern("HH:mm")
                        );
                    }

                } catch (DateTimeParseException ex) {
                    lblMensaje.setText("La hora debe tener formato HH:mm (ejemplo 09:30).");
                    return;
                }

                LocalDateTime fechaRetiro = LocalDateTime.of(fecha, hora);

                String descripcion = txtDescripcion.getText().trim();
                String indicaciones = txtIndicaciones.getText().trim();
                int idPaciente = Integer.parseInt(txtIdPaciente.getText().trim());
                String identClinicaPac = txtIdentificadorPaciente.getText().trim();
                String nombrePaciente = txtPaciente.getText().trim();
                Paciente paciente = new Paciente(idPaciente, identClinicaPac, nombrePaciente);

                if (repository.obtenerPacientePorId(idPaciente) == null) {
                    repository.insertarPaciente(paciente);
                } else {
                    repository.actualizarPaciente(paciente);
                }

                int idClinica = Integer.parseInt(txtIdClinica.getText().trim());
                String nombreClinica = txtClinica.getText().trim();

                String direccionClinica;
                if (txtDireccionClinica.getText().trim().isEmpty()) {
                    direccionClinica = "Sin dirección";
                } else {
                    direccionClinica = txtDireccionClinica.getText().trim();
                }

                String comunaClinica;
                if (txtComunaClinica.getText().trim().isEmpty()) {
                    comunaClinica = "Sin comuna";
                } else {
                    comunaClinica = txtComunaClinica.getText().trim();
                }

                ClinicaDental clinica = repository.obtenerClinicaPorId(idClinica);
                if (clinica == null) {
                    clinica = new ClinicaDental(
                        idClinica,
                        nombreClinica,
                        direccionClinica,
                        comunaClinica,
                        null
                    );
                    repository.insertarClinica(clinica);
                } else {
                    clinica.setRazonSocial(nombreClinica);
                    clinica.setDireccion(direccionClinica);
                    clinica.setComuna(comunaClinica);
                    repository.actualizarClinica(clinica);
                }

                int idDentista = Integer.parseInt(txtIdDentista.getText().trim());
                String nombreDentista = txtDentista.getText().trim();

                Dentista dentista = repository.obtenerDentistaPorId(idDentista);
                if (dentista == null) {
                    dentista = new Dentista(
                        idDentista,
                        nombreDentista,
                        null
                    );
                    repository.insertarDentista(
                        dentista,
                        idClinica
                    );
                } else {
                    dentista.setNombreCompleto(nombreDentista);
                    repository.actualizarDentista(dentista);
                }

                boolean yaAsociado = false;
                for (Dentista d : clinica.getDentistas()) {
                    if (d.getId() == dentista.getId()) {
                        dentista = d;
                        yaAsociado = true;
                        break;
                    }
                }
                if (!yaAsociado) {
                    clinica.agregarDentista(dentista);
                }

                ResponsableTraslado responsable;
                String tipoResp = cbTipoResponsable.getValue();
                if ("TRABAJADOR".equals(tipoResp)) {
                    int idTrab = Integer.parseInt(txtIdTrabajador.getText().trim());
                    Trabajador trab = repository.obtenerTrabajadorPorId(idTrab);
                    if (trab == null) {
                        String nomTrab = txtResponsable.getText().trim();
                        trab = new Trabajador(idTrab, nomTrab, FuncionTrabajador.TRANSPORTE);
                        repository.insertarTrabajador(trab);
                    }
                    responsable = trab;
                } else if ("EXTERNO".equals(tipoResp)) {
                    responsable = new TransportistaExterno(
                        txtResponsable.getText().trim(),
                        txtTelefonoResponsable.getText().trim()
                    );
                } else {
                    lblMensaje.setText("Seleccione el tipo de responsable del retiro.");
                    return;
                }

                TrabajoDental trabajo;
                if ("Prótesis fija".equals(cbTipo.getValue())) {
                    if (cbMaterial.getValue() == null) {
                        lblMensaje.setText("Seleccione el material de fabricación.");
                        return;
                    }
                    TipoMaterial material = TipoMaterial.valueOf(cbMaterial.getValue());
                    int cantidad = Integer.parseInt(txtCantidadFija.getText().trim());
                    BigDecimal valorUnitario = new BigDecimal(txtValorFija.getText().trim());

                    trabajo = new ProtesisFija(
                        codigo, paciente, clinica, dentista,
                        descripcion, indicaciones, fechaRetiro, responsable,
                        material, cantidad, valorUnitario
                    );
                } else {
                    if (cbEstructura.getValue() == null) {
                        lblMensaje.setText("Seleccione el tipo de estructura.");
                        return;
                    }
                    TipoEstructura estructura = TipoEstructura.valueOf(cbEstructura.getValue());
                    int cantidad = Integer.parseInt(txtCantidadRemovible.getText().trim());
                    BigDecimal valorUnitario = new BigDecimal(txtValorRemovible.getText().trim());

                    trabajo = new ProtesisRemovible(
                        codigo, paciente, clinica, dentista,
                        descripcion, indicaciones, fechaRetiro, responsable,
                        estructura, cantidad, valorUnitario
                    );
                }

                if (cbEstadoTrabajo.getValue() != null) {
                    trabajo.setEstado(cbEstadoTrabajo.getValue());
                }

                if (trabajoEditar == null) {
                    repository.insertarTrabajo(trabajo);
                } else {
                    trabajo.setId(trabajoEditar.getId());
                    repository.actualizarTrabajo(trabajo);
                }

                guardado = true;
                onCerrar();

        } catch (NumberFormatException e) {
            lblMensaje.setText("Verifique los campos numéricos (IDs, cantidad y valor unitario).");
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar()
    {
        if (trabajoEditar == null) {
            txtCodigo.clear();
        }
        cbTipo.setValue(null);
        cbEstadoTrabajo.setValue(EstadoTrabajo.RETIRADO);
        dpFechaRetiro.setValue(LocalDate.now());
        txtHoraRetiro.setText("09:00");
        txtDescripcion.clear();
        txtIndicaciones.clear();

        txtIdPaciente.clear();
        txtIdentificadorPaciente.clear();
        txtPaciente.clear();
        txtClinica.clear();
        txtIdClinica.clear();
        txtDireccionClinica.clear();
        txtComunaClinica.clear();
        txtDentista.clear();
        txtIdDentista.clear();

        cbTipoResponsable.setValue(null);
        txtIdTrabajador.clear();
        txtResponsable.clear();
        txtTelefonoResponsable.clear();

        cbMaterial.setValue(null);
        txtCantidadFija.clear();
        txtValorFija.clear();
        cbEstructura.setValue(null);
        txtCantidadRemovible.clear();
        txtValorRemovible.clear();

        onTipoCambiado();
        onResponsableCambiado();
        lblMensaje.setText("Formulario limpiado.");
    }

    @FXML
    private void onCerrar()
    {
        Stage ventana = (Stage) lblMensaje.getScene().getWindow();
        ventana.close();
    }
}