package prak601;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class MahasiswaController {

    @FXML
    private TableView<Mahasiswa> table;

    @FXML
    private TableColumn<Mahasiswa, String> colNim;

    @FXML
    private TableColumn<Mahasiswa, String> colNama;

    private ObservableList<Mahasiswa> data = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colNim.setCellValueFactory(new PropertyValueFactory<>("nim"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));

        data.addAll(
            new Mahasiswa(1, "John", "123"),
            new Mahasiswa(2, "Jane", "124"),
            new Mahasiswa(3, "Jono", "124123"),
            new Mahasiswa(4, "Agus", "1241234"),
            new Mahasiswa(5, "Budi", "125001"),
            new Mahasiswa(6, "Siti", "125002"),
            new Mahasiswa(7, "Dewi", "125003"),
            new Mahasiswa(8, "Rina", "125004"),
            new Mahasiswa(9, "Andi", "125005"),
            new Mahasiswa(10, "Dina", "125006")
        );
        table.setItems(data);
    }
}