package cl.duoc.granoorigenroasters.controller;

import cl.duoc.granoorigenroasters.App;
import cl.duoc.granoorigenroasters.model.LoteTueste;
import cl.duoc.granoorigenroasters.model.MaestroTostador;
import cl.duoc.granoorigenroasters.model.TuesteEspresso;
import cl.duoc.granoorigenroasters.model.TuesteFiltro;
import cl.duoc.granoorigenroasters.repository.LoteTuesteRepository;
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
import java.util.ArrayList;

public class LoteTuesteController {
    @FXML private Label labelTitulo;
    @FXML private Label labelSubtitulo;
    @FXML private Label labelListadoLotes;
    @FXML private Label labelBuscarCodigo;
    @FXML private Label labelMensaje;
    @FXML private Label labelTotalLotes;
    @FXML private Label labelCantidadLotes;
    @FXML private TextField textFieldBuscarCodigo;
    @FXML private ComboBox<String> comboBoxFiltroTipo;
    @FXML private Button buttonNuevoLote;
    @FXML private Button buttonModificar;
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

    @FXML private VBox vboxFiltro;
    @FXML private VBox vboxEspresso;
    @FXML private VBox vboxNuevoTostador;
    @FXML private Label labelTituloFormulario;
    @FXML private Label labelSubtituloFormulario;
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

    private LoteTueste loteEnEdicion;

    @FXML
    public void initialize(){
        if (tableViewLotes != null) {
            if (comboBoxFiltroTipo.getItems().isEmpty()) {
                comboBoxFiltroTipo.getItems().addAll("TODOS", "FILTRO", "ESPRESSO");
                comboBoxFiltroTipo.setValue("TODOS");
                comboBoxFiltroTipo.setOnAction(event -> cargarTabla());
            }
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
            if (loteEnEdicion != null) {
                cargarLoteEnFormulario();
            }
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

            LoteTuesteRepository repo = new LoteTuesteRepository();
            String filtro = comboBoxFiltroTipo.getValue();
            ArrayList<LoteTueste> lotes;
            if (filtro == null || filtro.equals("TODOS")) {
                lotes = repo.obtenerLotes();
            } else {
                lotes = repo.obtenerLotes(filtro);
            }
            ObservableList<LoteTueste> data = FXCollections.observableArrayList(lotes);
            tableViewLotes.setItems(data);

            labelCantidadLotes.setText(String.valueOf(data.size()));
        }catch (Exception ex){
            mostrarMensaje( ex.getMessage() );
        }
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

    public void cargarLoteEnFormulario(){
        LoteTueste l = loteEnEdicion;
        labelTituloFormulario.setText("Modificar lote de tueste");
        labelSubtituloFormulario.setText("El código y el tipo del lote no se pueden modificar");
        buttonRegistrar.setText("Guardar cambios");

        textFieldCodigoLote.setText(l.getCodigoLote());
        textFieldCodigoLote.setDisable(true);
        textFieldVariedad.setText(l.getVariedadGrano());
        textFieldPesoVerdeKg.setText(String.valueOf(l.getPesoVerdeKg()));
        datePickerConsumo.setValue(l.getFechaConsumoPreferente());

        radioButtonExistente.setSelected(true);
        cambiarModoTostador();
        for (MaestroTostador t : comboBoxTostador.getItems()) {
            if (t.getCodigoTostador().equals(l.getTostador().getCodigoTostador())) {
                comboBoxTostador.setValue(t);
            }
        }

        comboBoxTipo.setValue(l.getTipo());
        comboBoxTipo.setDisable(true);
        if (l instanceof TuesteFiltro tf) {
            vboxFiltro.setDisable(false);
            vboxEspresso.setDisable(true);
            textFieldNivelAcidez.setText(String.valueOf(tf.getNivelAcidez()));
            comboBoxPerfil.setValue(tf.getPerfilTueste());
            checkBoxNotasFlorales.setSelected(tf.isNotasFlorales());
        } else if (l instanceof TuesteEspresso te) {
            vboxFiltro.setDisable(true);
            vboxEspresso.setDisable(false);
            textFieldPorcentajeRobusta.setText(String.valueOf(te.getPorcentajeRobusta()));
            textFieldTiempoDesarrollo.setText(String.valueOf(te.getTiempoDesarrolloSeg()));
            checkBoxDescafeinado.setSelected(te.isDescafeinadoNatural());
        }
        labelMensajeFormulario.setText("");
    }

    public void mostrarMensaje(String mensaje){
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setContentText(mensaje);
        alerta.show();
    }

    private void abrirFormulario(LoteTueste lote) {
        try {
            loteEnEdicion = lote;
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-lote-view.fxml"));
            loader.setController(this);
            Scene scene = new Scene(loader.load());

            Stage stage = new Stage();
            stage.setTitle(lote == null ? "Registrar lote de tueste" : "Modificar lote " + lote.getCodigoLote());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(buttonNuevoLote.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();
            labelMensaje.setText("Sistema preparado");
        } catch (Exception ex) {
            labelMensaje.setText(ex.getMessage());
        } finally {
            loteEnEdicion = null;
        }
    }

    @FXML protected void abrirFormularioRegistro() {
        abrirFormulario(null);
    }

    @FXML protected void abrirFormularioModificacion() {
        LoteTueste l = tableViewLotes.getSelectionModel().getSelectedItem();
        if (l == null) {
            labelMensaje.setText("Seleccione un lote de la tabla para modificar");
            return;
        }
        abrirFormulario(l);
    }

    @FXML protected void avanzarEtapa() {
        LoteTueste l = tableViewLotes.getSelectionModel().getSelectedItem();
        if (l == null) {
            labelMensaje.setText("Seleccione un lote de la tabla");
            return;
        }
        try {
            l.avanzarEstado();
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
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Desea eliminar el lote " + codigoLote + "?", ButtonType.YES, ButtonType.NO);
            confirmacion.setHeaderText(null);
            if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                return;
            }
            boolean resp = new LoteTuesteRepository().eliminarLote(codigoLote);
            if(resp){
                mostrarMensaje("LOTE ELIMINADO");
                labelMensaje.setText("Sistema preparado");
                cargarTabla();
            }else{
                mostrarMensaje("LOTE NO ELIMINADO");
            }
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
        try {
            LoteTueste l = new LoteTuesteRepository().obtenerLote(codigo);
            if(l==null){
                mostrarMensaje("LOTE NO EXISTE");
                return;
            }
            comboBoxFiltroTipo.setValue("TODOS");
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
    }

    @FXML protected void listarTodoLotes() {
        textFieldBuscarCodigo.clear();
        tableViewLotes.getSelectionModel().clearSelection();
        labelMensaje.setText("Sistema preparado");
        comboBoxFiltroTipo.setValue("TODOS");
        cargarTabla();
    }

    @FXML protected void registrarLote() {
        try {
            boolean edicion = loteEnEdicion != null;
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
            boolean fechaCambio = !edicion || !fechaConsumo_igual(fechaConsumo, loteEnEdicion);
            if (fechaConsumo == null || (fechaCambio && !fechaConsumo.isAfter(LocalDate.now()))) {
                labelMensajeFormulario.setText("La fecha de consumo preferente debe ser posterior a hoy");
                return;
            }

            LoteTuesteRepository repo = new LoteTuesteRepository();
            if (!edicion && repo.obtenerLote(codigoLote) != null) {
                labelMensajeFormulario.setText("Ya existe un lote con el código " + codigoLote);
                return;
            }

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

            if (edicion) {
                lote.setEstado(loteEnEdicion.getEstado());
            }
            if (tostadorNuevo) {
                if (!repo.agregarTostador(tostador)) {
                    mostrarMensaje("TOSTADOR NO REGISTRADO");
                    return;
                }
            }
            boolean resp = edicion ? repo.modificarLote(lote) : repo.agregarLote(lote);
            if(resp){
                mostrarMensaje(edicion ? "LOTE MODIFICADO" : "LOTE REGISTRADO");
                limpiarFormulario();
                cargarTabla();
                cancelarRegistro();
            }else{
                mostrarMensaje(edicion ? "LOTE NO MODIFICADO" : "LOTE NO REGISTRADO");
            }
        } catch (NumberFormatException e) {
            labelMensajeFormulario.setText("Ingrese valores numéricos válidos");
        } catch (Exception ex){
            labelMensajeFormulario.setText(ex.getMessage());
        }
    }

    private boolean fechaConsumo_igual(LocalDate fecha, LoteTueste lote) {
        return fecha != null && fecha.equals(lote.getFechaConsumoPreferente());
    }

    @FXML protected void limpiar() {
        if (loteEnEdicion != null) {
            cargarLoteEnFormulario();
        } else {
            limpiarFormulario();
        }
    }

    @FXML protected void cancelarRegistro() {
        buttonCancelar.getScene().getWindow().hide();
    }

}
