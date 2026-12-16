package PRAK701.view;

import PRAK701.controller.BukuController;
import PRAK701.controller.PelangganController;
import PRAK701.controller.PenjualanController;
import PRAK701.model.Buku;
import PRAK701.model.Pelanggan;
import PRAK701.model.Penjualan;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;

public class MainApp extends Application {

    private final PelangganController pelangganCtrl = new PelangganController();
    private final BukuController bukuCtrl = new BukuController();
    private final PenjualanController penjualanCtrl = new PenjualanController();

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(buatTabPelanggan(), buatTabBuku(), buatTabPenjualan());

        stage.setTitle("PRAKTIKUM7 - Toko Buku");
        stage.setScene(new Scene(tabPane, 850, 550));
        stage.show();
    }

    // ============================== TAB PELANGGAN ==============================
    private Tab buatTabPelanggan() {
        TextField tfNama = new TextField();
        TextField tfEmail = new TextField();
        TextField tfTelepon = new TextField();

        Button btnAdd = new Button("Add");
        Button btnEdit = new Button("Edit");
        Button btnDelete = new Button("Delete");

        TableView<Pelanggan> table = new TableView<>();
        ObservableList<Pelanggan> data = FXCollections.observableArrayList();
        table.setItems(data);

        TableColumn<Pelanggan, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("pelangganId"));
        TableColumn<Pelanggan, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        TableColumn<Pelanggan, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Pelanggan, String> colTelepon = new TableColumn<>("Telepon");
        colTelepon.setCellValueFactory(new PropertyValueFactory<>("telepon"));
        table.getColumns().addAll(colId, colNama, colEmail, colTelepon);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable muat = () -> {
            try {
                data.setAll(pelangganCtrl.getAll());
            } catch (SQLException ex) {
                error("Gagal memuat data pelanggan:\n" + ex.getMessage());
            }
        };
        Runnable bersih = () -> {
            tfNama.clear();
            tfEmail.clear();
            tfTelepon.clear();
            table.getSelectionModel().clearSelection();
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                tfNama.setText(baru.getNama());
                tfEmail.setText(baru.getEmail());
                tfTelepon.setText(baru.getTelepon());
            }
        });

        btnAdd.setOnAction(e -> {
            if (kosong(tfNama, tfEmail, tfTelepon)) {
                error("Semua kolom harus diisi.");
                return;
            }
            try {
                pelangganCtrl.insert(new Pelanggan(tfNama.getText().trim(),
                        tfEmail.getText().trim(), tfTelepon.getText().trim()));
                muat.run();
                bersih.run();
            } catch (SQLException ex) {
                error("Gagal menambah data:\n" + ex.getMessage());
            }
        });

        btnEdit.setOnAction(e -> {
            Pelanggan p = table.getSelectionModel().getSelectedItem();
            if (p == null) {
                error("Pilih data pada tabel yang akan diedit.");
                return;
            }
            if (kosong(tfNama, tfEmail, tfTelepon)) {
                error("Semua kolom harus diisi.");
                return;
            }
            p.setNama(tfNama.getText().trim());
            p.setEmail(tfEmail.getText().trim());
            p.setTelepon(tfTelepon.getText().trim());
            try {
                pelangganCtrl.update(p);
                muat.run();
                bersih.run();
            } catch (SQLException ex) {
                error("Gagal mengubah data:\n" + ex.getMessage());
            }
        });

        btnDelete.setOnAction(e -> {
            Pelanggan p = table.getSelectionModel().getSelectedItem();
            if (p == null) {
                error("Pilih data pada tabel yang akan dihapus.");
                return;
            }
            if (!konfirmasi("Hapus pelanggan \"" + p.getNama() + "\"?")) {
                return;
            }
            try {
                pelangganCtrl.delete(p.getPelangganId());
                muat.run();
                bersih.run();
            } catch (SQLIntegrityConstraintViolationException ex) {
                error("Pelanggan ini masih dipakai pada data penjualan, hapus penjualannya dulu.");
            } catch (SQLException ex) {
                error("Gagal menghapus data:\n" + ex.getMessage());
            }
        });

        GridPane form = buatForm();
        form.addRow(0, new Label("Nama"), tfNama);
        form.addRow(1, new Label("Email"), tfEmail);
        form.addRow(2, new Label("Telepon"), tfTelepon);

        muat.run();
        return new Tab("Data Pelanggan", susun(form, new HBox(10, btnAdd, btnEdit, btnDelete), table));
    }

    // ================================ TAB BUKU =================================
    private Tab buatTabBuku() {
        TextField tfJudul = new TextField();
        TextField tfPenulis = new TextField();
        TextField tfHarga = new TextField();
        TextField tfStok = new TextField();

        Button btnAdd = new Button("Add");
        Button btnEdit = new Button("Edit");
        Button btnDelete = new Button("Delete");

        TableView<Buku> table = new TableView<>();
        ObservableList<Buku> data = FXCollections.observableArrayList();
        table.setItems(data);

        TableColumn<Buku, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("bukuId"));
        TableColumn<Buku, String> colJudul = new TableColumn<>("Judul");
        colJudul.setCellValueFactory(new PropertyValueFactory<>("judul"));
        TableColumn<Buku, String> colPenulis = new TableColumn<>("Penulis");
        colPenulis.setCellValueFactory(new PropertyValueFactory<>("penulis"));
        TableColumn<Buku, Double> colHarga = new TableColumn<>("Harga");
        colHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        TableColumn<Buku, Integer> colStok = new TableColumn<>("Stok");
        colStok.setCellValueFactory(new PropertyValueFactory<>("stok"));
        table.getColumns().addAll(colId, colJudul, colPenulis, colHarga, colStok);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable muat = () -> {
            try {
                data.setAll(bukuCtrl.getAll());
            } catch (SQLException ex) {
                error("Gagal memuat data buku:\n" + ex.getMessage());
            }
        };
        Runnable bersih = () -> {
            tfJudul.clear();
            tfPenulis.clear();
            tfHarga.clear();
            tfStok.clear();
            table.getSelectionModel().clearSelection();
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                tfJudul.setText(baru.getJudul());
                tfPenulis.setText(baru.getPenulis());
                tfHarga.setText(String.valueOf(baru.getHarga()));
                tfStok.setText(String.valueOf(baru.getStok()));
            }
        });

        btnAdd.setOnAction(e -> {
            if (kosong(tfJudul, tfPenulis, tfHarga, tfStok)) {
                error("Semua kolom harus diisi.");
                return;
            }
            try {
                double harga = Double.parseDouble(tfHarga.getText().trim());
                int stok = Integer.parseInt(tfStok.getText().trim());
                bukuCtrl.insert(new Buku(tfJudul.getText().trim(), tfPenulis.getText().trim(), harga, stok));
                muat.run();
                bersih.run();
            } catch (NumberFormatException ex) {
                error("Harga dan stok harus berupa angka.");
            } catch (SQLException ex) {
                error("Gagal menambah data:\n" + ex.getMessage());
            }
        });

        btnEdit.setOnAction(e -> {
            Buku b = table.getSelectionModel().getSelectedItem();
            if (b == null) {
                error("Pilih data pada tabel yang akan diedit.");
                return;
            }
            if (kosong(tfJudul, tfPenulis, tfHarga, tfStok)) {
                error("Semua kolom harus diisi.");
                return;
            }
            try {
                b.setJudul(tfJudul.getText().trim());
                b.setPenulis(tfPenulis.getText().trim());
                b.setHarga(Double.parseDouble(tfHarga.getText().trim()));
                b.setStok(Integer.parseInt(tfStok.getText().trim()));
                bukuCtrl.update(b);
                muat.run();
                bersih.run();
            } catch (NumberFormatException ex) {
                error("Harga dan stok harus berupa angka.");
            } catch (SQLException ex) {
                error("Gagal mengubah data:\n" + ex.getMessage());
            }
        });

        btnDelete.setOnAction(e -> {
            Buku b = table.getSelectionModel().getSelectedItem();
            if (b == null) {
                error("Pilih data pada tabel yang akan dihapus.");
                return;
            }
            if (!konfirmasi("Hapus buku \"" + b.getJudul() + "\"?")) {
                return;
            }
            try {
                bukuCtrl.delete(b.getBukuId());
                muat.run();
                bersih.run();
            } catch (SQLIntegrityConstraintViolationException ex) {
                error("Buku ini masih dipakai pada data penjualan, hapus penjualannya dulu.");
            } catch (SQLException ex) {
                error("Gagal menghapus data:\n" + ex.getMessage());
            }
        });

        GridPane form = buatForm();
        form.addRow(0, new Label("Judul"), tfJudul);
        form.addRow(1, new Label("Penulis"), tfPenulis);
        form.addRow(2, new Label("Harga"), tfHarga);
        form.addRow(3, new Label("Stok"), tfStok);

        muat.run();
        return new Tab("Data Buku", susun(form, new HBox(10, btnAdd, btnEdit, btnDelete), table));
    }

    // ============================== TAB PENJUALAN ==============================
    private Tab buatTabPenjualan() {
        Tab tab = new Tab("Data Penjualan");

        ComboBox<Pelanggan> cbPelanggan = new ComboBox<>();
        ComboBox<Buku> cbBuku = new ComboBox<>();
        TextField tfJumlah = new TextField();
        DatePicker dpTanggal = new DatePicker(LocalDate.now());
        Label lblTotal = new Label("0");

        cbPelanggan.setPrefWidth(250);
        cbBuku.setPrefWidth(250);

        Button btnAdd = new Button("Add");
        Button btnEdit = new Button("Edit");
        Button btnDelete = new Button("Delete");

        TableView<Penjualan> table = new TableView<>();
        ObservableList<Penjualan> data = FXCollections.observableArrayList();
        table.setItems(data);

        TableColumn<Penjualan, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("penjualanId"));
        TableColumn<Penjualan, String> colPelanggan = new TableColumn<>("Pelanggan");
        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        TableColumn<Penjualan, String> colBuku = new TableColumn<>("Buku");
        colBuku.setCellValueFactory(new PropertyValueFactory<>("judulBuku"));
        TableColumn<Penjualan, Integer> colJumlah = new TableColumn<>("Jumlah");
        colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        TableColumn<Penjualan, Double> colTotal = new TableColumn<>("Total Harga");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));
        TableColumn<Penjualan, LocalDate> colTanggal = new TableColumn<>("Tanggal");
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        table.getColumns().addAll(colId, colPelanggan, colBuku, colJumlah, colTotal, colTanggal);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable muat = () -> {
            try {
                data.setAll(penjualanCtrl.getAll());
            } catch (SQLException ex) {
                error("Gagal memuat data penjualan:\n" + ex.getMessage());
            }
        };
        Runnable muatPilihan = () -> {
            try {
                cbPelanggan.getItems().setAll(pelangganCtrl.getAll());
                cbBuku.getItems().setAll(bukuCtrl.getAll());
            } catch (SQLException ex) {
                error("Gagal memuat pilihan pelanggan/buku:\n" + ex.getMessage());
            }
        };
        Runnable hitung = () -> {
            Buku b = cbBuku.getValue();
            try {
                int jumlah = Integer.parseInt(tfJumlah.getText().trim());
                lblTotal.setText(b == null ? "0" : String.format("%.0f", b.getHarga() * jumlah));
            } catch (NumberFormatException ex) {
                lblTotal.setText("0");
            }
        };
        Runnable bersih = () -> {
            cbPelanggan.setValue(null);
            cbBuku.setValue(null);
            tfJumlah.clear();
            dpTanggal.setValue(LocalDate.now());
            lblTotal.setText("0");
            table.getSelectionModel().clearSelection();
        };

        cbBuku.valueProperty().addListener((obs, lama, baru) -> hitung.run());
        tfJumlah.textProperty().addListener((obs, lama, baru) -> hitung.run());

        table.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                cbPelanggan.getItems().stream()
                        .filter(x -> x.getPelangganId() == baru.getPelanggan().getPelangganId())
                        .findFirst().ifPresent(cbPelanggan::setValue);
                cbBuku.getItems().stream()
                        .filter(x -> x.getBukuId() == baru.getBuku().getBukuId())
                        .findFirst().ifPresent(cbBuku::setValue);
                tfJumlah.setText(String.valueOf(baru.getJumlah()));
                dpTanggal.setValue(baru.getTanggal());
            }
        });

        btnAdd.setOnAction(e -> {
            Pelanggan pel = cbPelanggan.getValue();
            Buku buku = cbBuku.getValue();
            if (pel == null || buku == null || dpTanggal.getValue() == null || tfJumlah.getText().isBlank()) {
                error("Semua kolom harus diisi.");
                return;
            }
            try {
                int jumlah = Integer.parseInt(tfJumlah.getText().trim());
                if (jumlah <= 0) {
                    error("Jumlah harus lebih dari 0.");
                    return;
                }
                double total = buku.getHarga() * jumlah;
                penjualanCtrl.insert(new Penjualan(jumlah, total, dpTanggal.getValue(), pel, buku));
                muat.run();
                bersih.run();
            } catch (NumberFormatException ex) {
                error("Jumlah harus berupa angka.");
            } catch (SQLException ex) {
                error("Gagal menambah data:\n" + ex.getMessage());
            }
        });

        btnEdit.setOnAction(e -> {
            Penjualan p = table.getSelectionModel().getSelectedItem();
            if (p == null) {
                error("Pilih data pada tabel yang akan diedit.");
                return;
            }
            Pelanggan pel = cbPelanggan.getValue();
            Buku buku = cbBuku.getValue();
            if (pel == null || buku == null || dpTanggal.getValue() == null || tfJumlah.getText().isBlank()) {
                error("Semua kolom harus diisi.");
                return;
            }
            try {
                int jumlah = Integer.parseInt(tfJumlah.getText().trim());
                if (jumlah <= 0) {
                    error("Jumlah harus lebih dari 0.");
                    return;
                }
                p.setJumlah(jumlah);
                p.setTotalHarga(buku.getHarga() * jumlah);
                p.setTanggal(dpTanggal.getValue());
                p.setPelanggan(pel);
                p.setBuku(buku);
                penjualanCtrl.update(p);
                muat.run();
                bersih.run();
            } catch (NumberFormatException ex) {
                error("Jumlah harus berupa angka.");
            } catch (SQLException ex) {
                error("Gagal mengubah data:\n" + ex.getMessage());
            }
        });

        btnDelete.setOnAction(e -> {
            Penjualan p = table.getSelectionModel().getSelectedItem();
            if (p == null) {
                error("Pilih data pada tabel yang akan dihapus.");
                return;
            }
            if (!konfirmasi("Hapus data penjualan ID " + p.getPenjualanId() + "?")) {
                return;
            }
            try {
                penjualanCtrl.delete(p.getPenjualanId());
                muat.run();
                bersih.run();
            } catch (SQLException ex) {
                error("Gagal menghapus data:\n" + ex.getMessage());
            }
        });

        GridPane form = buatForm();
        form.addRow(0, new Label("Pelanggan"), cbPelanggan);
        form.addRow(1, new Label("Buku"), cbBuku);
        form.addRow(2, new Label("Jumlah"), tfJumlah);
        form.addRow(3, new Label("Tanggal"), dpTanggal);
        form.addRow(4, new Label("Total Harga"), lblTotal);

        // Pilihan pelanggan/buku diperbarui setiap tab ini dibuka
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                muatPilihan.run();
                muat.run();
            }
        });

        muatPilihan.run();
        muat.run();
        tab.setContent(susun(form, new HBox(10, btnAdd, btnEdit, btnDelete), table));
        return tab;
    }

    // ================================ HELPER ===================================
    private GridPane buatForm() {
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);
        form.setPadding(new Insets(15, 15, 0, 15));
        return form;
    }

    private VBox susun(GridPane form, HBox tombol, TableView<?> table) {
        tombol.setPadding(new Insets(0, 15, 0, 15));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new VBox(10, form, tombol, table);
    }

    private boolean kosong(TextField... fields) {
        for (TextField f : fields) {
            if (f.getText() == null || f.getText().isBlank()) {
                return true;
            }
        }
        return false;
    }

    private void error(String pesan) {
        Alert a = new Alert(Alert.AlertType.ERROR, pesan);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private boolean konfirmasi(String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
