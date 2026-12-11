package cl.duoc.granoorigen.controller;

import cl.duoc.granoorigen.App;
import cl.duoc.granoorigen.model.LoteTueste;
import cl.duoc.granoorigen.model.MaestroTostador;
import cl.duoc.granoorigen.model.TuesteEspresso;
import cl.duoc.granoorigen.model.TuesteFiltro;
import cl.duoc.granoorigen.repository.LoteTuesteRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;

public class LoteTuesteController {
    // ===== Vista principal (lotes-view.fxml) =====
    @FXML private Label labelTitulo;
    @FXML private Label labelSubtitulo;
    @FXML private Label labelListadoLotes;
    @FXML private Label labelBuscarCodigo;
    @FXML private Label labelMensaje;
    @FXML private Label labelTotalLotes;
    @FXML private Label labelCantidadLotes;
    @FXML private TextField textFieldBuscarCodigo;
    @FXML private Button buttonNuevoLote;
    @FXML private Button buttonAvanzar;
    @FXML private Button buttonFicha;
    @FXML private Button buttonEliminar;
    @FXML private Button buttonBuscar;
    @FXML private Button buttonListar;
    @FXML private TableView<LoteTueste> tableViewLotes;
    @FXML private TableColumn<LoteTueste,String> tableColumnCodigoLote;
    @FXML private TableColumn<LoteTueste,String> tableColumnTipo;
    @FXML private TableColumn<LoteTueste,String> tableColumnVariedad;
    @FXML private TableColumn<LoteTueste,Double> tableColumnPesoVerdeKg;
    @FXML private TableColumn<LoteTueste,LocalDate> tableColumnConsumoPreferente;
    @FXML private TableColumn<LoteTueste,String> tableColumnEstado;
    @FXML private TableColumn<LoteTueste,String> tableColumnTostador;
    @FXML private TableColumn<LoteTueste,String> tableColumnPuntaje;
    @FXML private TableColumn<LoteTueste,String> tableColumnExportacion;

    // ===== Vista secundaria (formulario-lote-view.fxml) =====
    @FXML private VBox vboxFiltro;
    @FXML private VBox vboxEspresso;
    @FXML private VBox vboxNuevoTostador;
    @FXML private Label labelMensajeFormulario;
    @FXML private TextField textFieldCodigoLote;
    @FXML private TextField textFieldVariedad;
    @FXML private TextField textFieldPesoVerdeKg;
    @FXML private DatePicker datePickerConsumo;
    @FXML private ComboBox<String> comboBoxTipo;
    @FXML private RadioButton radioButtonExistente;
    @FXML private RadioButton radioButtonNuevo;
    @FXML private ComboBox<MaestroTostador> comboBoxTostador;
    @FXML private TextField textFieldCodigoTostador;
    @FXML private TextField textFieldNombreTostador;
    @FXML private CheckBox checkBoxQGrader;
    @FXML private TextField textFieldNivelAcidez;
    @FXML private ComboBox<String> comboBoxPerfil;
    @FXML private CheckBox checkBoxNotasFlorales;
    @FXML private TextField textFieldPorcentajeRobusta;
    @FXML private TextField textFieldTiempoDesarrollo;
    @FXML private CheckBox checkBoxDescafeinado;
    @FXML private Button buttonRegistrar;
    @FXML private Button buttonLimpiar;
    @FXML private Button buttonCancelar;

    // Un solo controlador atiende las dos vistas: initialize() corre al cargar cada FXML
    @FXML
    public void initialize(){
        if (tableViewLotes != null) {
            cargarTabla();
        }
        if (comboBoxTipo != null) {
            comboBoxTipo.getItems().setAll("FILTRO", "ESPRESSO");
            comboBoxPerfil.getItems().setAll(TuesteFiltro.PERFILES);
            try {
                comboBoxTostador.setItems(FXCollections.observableArrayList(new LoteTuesteRepository().obtenerTostadores()));
            } catch (Exception ex) {
                mostrarMensaje( ex.getMessage() );
            }
            datePickerConsumo.setValue(LocalDate.now().plusMonths(6));
            vboxFiltro.setDisable(true);
            vboxEspresso.setDisable(true);
            cambiarModoTostador();
            radioButtonExistente.setOnAction(event -> cambiarModoTostador());
            radioButtonNuevo.setOnAction(event -> cambiarModoTostador());
            comboBoxTipo.setOnAction(event -> {
                String tipo = comboBoxTipo.getValue();
                vboxFiltro.setDisable(true);
                vboxEspresso.setDisable(true);
                textFieldNivelAcidez.clear();
                comboBoxPerfil.getSelectionModel().clearSelection();
                checkBoxNotasFlorales.setSelected(false);
                textFieldPorcentajeRobusta.clear();
                textFieldTiempoDesarrollo.clear();
                checkBoxDescafeinado.setSelected(false);
                if ("FILTRO".equals(tipo)) {
                    vboxFiltro.setDisable(false);
                } else if ("ESPRESSO".equals(tipo)) {
                    vboxEspresso.setDisable(false);
                }
            });
        }
    }

    public void cambiarModoTostador(){
        boolean nuevo = radioButtonNuevo.isSelected();
        comboBoxTostador.setDisable(nuevo);
        vboxNuevoTostador.setDisable(!nuevo);
    }

    public void cargarTabla(){
        try {
            tableColumnCodigoLote.setCellValueFactory(new PropertyValueFactory<>("codigoLote"));
            tableColumnTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
            tableColumnVariedad.setCellValueFactory(new PropertyValueFactory<>("variedadGrano"));
            tableColumnPesoVerdeKg.setCellValueFactory(new PropertyValueFactory<>("pesoVerdeKg"));
            tableColumnConsumoPreferente.setCellValueFactory(new PropertyValueFactory<>("fechaConsumoPreferente"));
            tableColumnEstado.setCellValueFactory(new PropertyValueFactory<>("estadoEtiqueta"));
            tableColumnTostador.setCellValueFactory(new PropertyValueFactory<>("nombreTostador"));
            tableColumnPuntaje.setCellValueFactory(new PropertyValueFactory<>("puntajeTexto"));
            tableColumnExportacion.setCellValueFactory(new PropertyValueFactory<>("aptoExportacion"));
            /* ↓ Inicio de su código ↓ */
            ObservableList<LoteTueste> data = FXCollections.observableArrayList(new LoteTuesteRepository().obtenerLotes());
            tableViewLotes.setItems(data);

            labelCantidadLotes.setText(String.valueOf(data.size()));
        }catch (Exception ex){
            mostrarMensaje( ex.getMessage() );
        }
        /* ↑ Fin de su código ↑ */

    }

    public void limpiarFormulario(){
        textFieldCodigoLote.clear();
        textFieldVariedad.clear();
        textFieldPesoVerdeKg.clear();
        datePickerConsumo.setValue(LocalDate.now().plusMonths(6));

        comboBoxTipo.getSelectionModel().clearSelection();

        radioButtonExistente.setSelected(true);
        comboBoxTostador.getSelectionModel().clearSelection();
        textFieldCodigoTostador.clear();
        textFieldNombreTostador.clear();
        checkBoxQGrader.setSelected(false);
        cambiarModoTostador();

        textFieldNivelAcidez.clear();
        comboBoxPerfil.getSelectionModel().clearSelection();
        checkBoxNotasFlorales.setSelected(false);

        textFieldPorcentajeRobusta.clear();
        textFieldTiempoDesarrollo.clear();
        checkBoxDescafeinado.setSelected(false);

        textFieldBuscarCodigo.clear();

        tableViewLotes.getSelectionModel().clearSelection();

        labelMensajeFormulario.setText("");

        textFieldCodigoLote.requestFocus();
    }

    public void mostrarMensaje(String mensaje){
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setContentText(mensaje);
        alerta.show();
    }

    //Vista principal:
    // RF1: abre la vista secundaria con el formulario de registro
    @FXML protected void abrirFormularioRegistro() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-lote-view.fxml"));
            loader.setController(this);   // mismo controlador para las dos vistas
            Scene scene = new Scene(loader.load());

            Stage stage = new Stage();
            stage.setTitle("Registrar lote de tueste");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(buttonNuevoLote.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();
            labelMensaje.setText("Sistema preparado");
        } catch (Exception ex) {
            labelMensaje.setText(ex.getMessage());
        }
    }

    @FXML protected void avanzarEtapa() {
        LoteTueste l = tableViewLotes.getSelectionModel().getSelectedItem();
        if (l == null) {
            labelMensaje.setText("Seleccione un lote de la tabla");
            return;
        }
        try {
            l.avanzarEstado();
            /* ↓ Inicio de su código ↓ */
            boolean resp = new LoteTuesteRepository().modificarLote(l);
            if(resp){
                String codigo = l.getCodigoLote();
                cargarTabla();
                for (LoteTueste item : tableViewLotes.getItems()) {
                    if (item.getCodigoLote().equals(codigo)) {
                        tableViewLotes.getSelectionModel().select(item);
                    }
                }
                labelMensaje.setText("Lote " + codigo + " avanzó a: " + l.getEstadoEtiqueta());
            }else{
                mostrarMensaje("LOTE NO MODIFICADO");
                cargarTabla();
            }
            /* ↑ Fin de su código ↑ */
        } catch (IllegalStateException ex) {
            labelMensaje.setText(ex.getMessage());
        } catch (Exception ex) {
            labelMensaje.setText(ex.getMessage());
        }
    }

    @FXML protected void eliminarLote() {
        try {
            LoteTueste l = tableViewLotes.getSelectionModel().getSelectedItem();
            if (l == null) {
                labelMensaje.setText("Seleccione un lote para eliminar");
                return;
            }
            String codigoLote = l.getCodigoLote();
            /* ↓ Inicio de su código ↓ */
            boolean resp = new LoteTuesteRepository().eliminarLote(codigoLote);
            if(resp){
                mostrarMensaje("LOTE ELIMINADO");
                labelMensaje.setText("Sistema preparado");
                cargarTabla();
            }else{
                mostrarMensaje("LOTE NO ELIMINADO");
            }
            /* ↑ Fin de su código ↑ */
        } catch (Exception ex) {
            labelMensaje.setText(ex.getMessage());
        }
    }

    @FXML protected void verFichaCata() {
        LoteTueste l = tableViewLotes.getSelectionModel().getSelectedItem();
        if (l == null) {
            labelMensaje.setText("Seleccione un lote de la tabla");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.NONE, "", ButtonType.CLOSE);
        alerta.setTitle("Ficha de cata");
        TextArea area = new TextArea(l.generarFichaCata());
        area.setEditable(false);
        area.setPrefSize(480, 300);
        area.setStyle("-fx-font-family: 'Monospaced';");
        alerta.getDialogPane().setContent(area);
        alerta.getDialogPane().getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        alerta.showAndWait();
    }

    @FXML protected void buscarLote() {
        if (textFieldBuscarCodigo.getText().isBlank()) {
            labelMensaje.setText("Ingrese un código para buscar");
            return;
        }
        String codigo = textFieldBuscarCodigo.getText().trim().toUpperCase();
        /* ↓ Inicio de su código ↓ */
        try {
            LoteTueste l = new LoteTuesteRepository().obtenerLote(codigo);
            if(l==null){
                mostrarMensaje("LOTE NO EXISTE");
                return;
            }
            cargarTabla();
            for (LoteTueste item : tableViewLotes.getItems()) {
                if (item.getCodigoLote().equals(codigo)) {
                    tableViewLotes.getSelectionModel().select(item);
                    tableViewLotes.scrollTo(item);
                }
            }
            labelMensaje.setText("Lote encontrado: " + codigo);
        }catch (Exception ex){
            mostrarMensaje( ex.getMessage() );
        }
        /* ↑ Fin de su código ↑ */
    }

    @FXML protected void listarTodoLotes() {
        /* ↓ Inicio de su código ↓ */
        textFieldBuscarCodigo.clear();
        tableViewLotes.getSelectionModel().clearSelection();
        labelMensaje.setText("Sistema preparado");
        cargarTabla();
        /* ↑ Fin de su código ↑ */
    }

    //Vista secundaria (formulario):
    @FXML protected void registrarLote() {
        try {
            if (textFieldCodigoLote.getText().isBlank() || textFieldVariedad.getText().isBlank() || textFieldPesoVerdeKg.getText().isBlank() || comboBoxTipo.getValue() == null) {
                labelMensajeFormulario.setText("Complete todos los campos obligatorios");
                return;
            }

            String codigoLote = textFieldCodigoLote.getText().trim().toUpperCase();
            String variedadGrano = textFieldVariedad.getText().trim();
            double pesoVerdeKg = Double.parseDouble(textFieldPesoVerdeKg.getText().trim().replace(',', '.'));
            LocalDate fechaConsumo = datePickerConsumo.getValue();

            String tipo = comboBoxTipo.getValue().toString();
            if (!LoteTueste.FORMATO_CODIGO.matcher(codigoLote).matches()) {
                labelMensajeFormulario.setText("El código debe tener el formato CAF-XX-0000");
                return;
            }
            if (pesoVerdeKg < 1.0 || pesoVerdeKg > 150.0 || !Double.isFinite(pesoVerdeKg)) {
                labelMensajeFormulario.setText("El peso verde debe estar entre 1,0 y 150,0 kg");
                return;
            }
            if (fechaConsumo == null || !fechaConsumo.isAfter(LocalDate.now())) {
                labelMensajeFormulario.setText("La fecha de consumo preferente debe ser posterior a hoy");
                return;
            }

            LoteTuesteRepository repo = new LoteTuesteRepository();
            if (repo.obtenerLote(codigoLote) != null) {
                labelMensajeFormulario.setText("Ya existe un lote con el código " + codigoLote);
                return;
            }

            // Tostador: ya registrado o se registra en este momento
            MaestroTostador tostador;
            boolean tostadorNuevo = radioButtonNuevo.isSelected();
            if (tostadorNuevo) {
                if (textFieldCodigoTostador.getText().isBlank() || textFieldNombreTostador.getText().isBlank()) {
                    labelMensajeFormulario.setText("Ingrese el código y el nombre del tostador");
                    return;
                }
                String codigoTostador = textFieldCodigoTostador.getText().trim();
                if (repo.obtenerTostador(codigoTostador) != null) {
                    labelMensajeFormulario.setText("Ya existe un tostador con el código " + codigoTostador);
                    return;
                }
                tostador = new MaestroTostador(codigoTostador, textFieldNombreTostador.getText().trim(), checkBoxQGrader.isSelected());
            } else {
                tostador = comboBoxTostador.getValue();
                if (tostador == null) {
                    labelMensajeFormulario.setText("Seleccione un tostador o registre uno nuevo");
                    return;
                }
            }

            LoteTueste lote;
            if (tipo.equals("FILTRO")) {
                if (textFieldNivelAcidez.getText().isBlank() || comboBoxPerfil.getValue() == null) {
                    labelMensajeFormulario.setText("Ingrese el nivel de acidez y el perfil de tueste");
                    return;
                }
                int nivelAcidez = Integer.parseInt(textFieldNivelAcidez.getText().trim());
                String perfilTueste = comboBoxPerfil.getValue();
                boolean notasFlorales = checkBoxNotasFlorales.isSelected();
                if (nivelAcidez < 1 || nivelAcidez > 10) {
                    labelMensajeFormulario.setText("El nivel de acidez debe estar entre 1 y 10");
                    return;
                }
                lote = new TuesteFiltro(codigoLote, variedadGrano, pesoVerdeKg, tostador, fechaConsumo, nivelAcidez, perfilTueste, notasFlorales);
            } else if (tipo.equals("ESPRESSO")) {
                if (textFieldPorcentajeRobusta.getText().isBlank() || textFieldTiempoDesarrollo.getText().isBlank()) {
                    labelMensajeFormulario.setText("Ingrese el porcentaje de robusta y el tiempo de desarrollo");
                    return;
                }
                int porcentajeRobusta = Integer.parseInt(textFieldPorcentajeRobusta.getText().trim());
                int tiempoDesarrolloSeg = Integer.parseInt(textFieldTiempoDesarrollo.getText().trim());
                boolean descafeinadoNatural = checkBoxDescafeinado.isSelected();
                if (porcentajeRobusta < 0 || porcentajeRobusta > 50) {
                    labelMensajeFormulario.setText("El porcentaje de robusta debe estar entre 0 y 50");
                    return;
                }
                if (tiempoDesarrolloSeg < 15 || tiempoDesarrolloSeg > 300) {
                    labelMensajeFormulario.setText("El tiempo de desarrollo debe estar entre 15 y 300 segundos");
                    return;
                }
                lote = new TuesteEspresso(codigoLote, variedadGrano, pesoVerdeKg, tostador, fechaConsumo, porcentajeRobusta, tiempoDesarrolloSeg, descafeinadoNatural);
            } else {
                labelMensajeFormulario.setText("Tipo de tueste no válido");
                return;
            }
            /* ↓ Inicio de su código ↓ */
            if (tostadorNuevo) {
                if (!repo.agregarTostador(tostador)) {
                    mostrarMensaje("TOSTADOR NO REGISTRADO");
                    return;
                }
            }
            boolean resp = repo.agregarLote(lote);
            if(resp){
                mostrarMensaje("LOTE REGISTRADO");
                limpiarFormulario();
                cargarTabla();
                cancelarRegistro();
            }else{
                mostrarMensaje("LOTE NO REGISTRADO");
            }
            /* ↑ Fin de su código ↑ */
        } catch (NumberFormatException e) {
            labelMensajeFormulario.setText("Ingrese valores numéricos válidos");
        } catch (Exception ex){
            labelMensajeFormulario.setText(ex.getMessage());
        }
    }

    @FXML protected void limpiar() {
        /* ↓ Inicio de su código ↓ */
        limpiarFormulario();
        /* ↑ Fin de su código ↑ */
    }

    @FXML protected void cancelarRegistro() {
        buttonCancelar.getScene().getWindow().hide();
    }

}
