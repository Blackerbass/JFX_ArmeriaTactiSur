package cl.duoc.armeria.controller;

import cl.duoc.armeria.dao.ArmaDAO;
import cl.duoc.armeria.dao.ArmaDAOImpl;
import cl.duoc.armeria.model.Arma;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.util.List;

public class MainController {

    @FXML private TableView<Arma> tablaArmas;
    @FXML private TableColumn<Arma, String> colSerie;
    @FXML private TableColumn<Arma, String> colTipo;
    @FXML private TableColumn<Arma, String> colCalibre;
    @FXML private TableColumn<Arma, Number> colPeso;
    @FXML private TableColumn<Arma, String> colPapeles;
    @FXML private TableColumn<Arma, String> colEstado;
    @FXML private TableColumn<Arma, String> colCliente;
    @FXML private TableColumn<Arma, String> colDetalle;
    @FXML private Label lblTotalArmas;

    private final ArmaDAO armaDAO = new ArmaDAOImpl();
    private final ObservableList<Arma> listaArmas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarInventario();
    }

    private void configurarTabla() {
        colSerie.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNumeroSerie()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClass().getSimpleName()));
        colCalibre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCalibre()));
        colPeso.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getPesoKg()));
        colPapeles.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCondicionPapeles()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRutCliente()));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().obtenerDetalleTecnico()));

        tablaArmas.setItems(listaArmas);
    }

    public void cargarInventario() {
        try {
            List<Arma> publicas = armaDAO.listarTodas().stream()
                    .filter(a -> !a.getNumeroSerie().startsWith("FAN-"))
                    .toList();

            listaArmas.setAll(publicas);
            lblTotalArmas.setText("Total registradas: " + listaArmas.size());
        } catch (SQLException e) {
            System.err.println("Error al cargar inventario: " + e.getMessage());
        }
    }
}
