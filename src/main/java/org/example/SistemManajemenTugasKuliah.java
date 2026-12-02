
package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SistemManajemenTugasKuliah extends Application {

    // 1. DEKLARASI VARIABEL

    private ArrayList<Tugas> daftarTugas = new ArrayList<>();
    private ArrayList<Tugas> hasilPencarian = new ArrayList<>();

    private ObservableList<Tugas> dataTabel =
            FXCollections.observableArrayList();

    private TextField txtMataKuliah;
    private TextField txtNamaTugas;
    private TextField txtHari;
    private TextField txtJam;
    private TextField txtDeadline;
    private TextField txtCari;

    private ComboBox<String> cbPrioritas;
    private ComboBox<String> cbStatus;

    private TableView<Tugas> tabel;

    private final Path fileCSV = Paths.get(
            System.getProperty("user.dir"),
            "tugas.csv"
    );

    // 2. MEMBUAT JENDELA UTAMA

    @Override
    public void start(Stage stage) {

        stage.setTitle("Sistem Manajemen Tugas Kuliah");

        // Membuat tampilan
        BorderPane root = buatTampilan();

        // Memuat data lama
        muatData();

        // Menampilkan data
        tampilkanData("");

        Scene scene = new Scene(root, 1000, 750);

        stage.setScene(scene);
        stage.show();
    }

    // 3. MEMBUAT TAMPILAN GUI

    private BorderPane buatTampilan() {

        BorderPane root = new BorderPane();
        root.setPadding(new javafx.geometry.Insets(10));

        // JUDUL APLIKASI

        Label judul = new Label(
                "SISTEM MANAJEMEN TUGAS KULIAH"
        );

        judul.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;"
        );

        HBox panelJudul = new HBox(judul);
        panelJudul.setAlignment(
                javafx.geometry.Pos.CENTER
        );
        panelJudul.setPadding(
                new javafx.geometry.Insets(15)
        );

        root.setTop(panelJudul);

        // FORM INPUT

        GridPane panelForm = new GridPane();

        panelForm.setHgap(10);
        panelForm.setVgap(10);
        panelForm.setPadding(
                new javafx.geometry.Insets(10)
        );

        txtMataKuliah = new TextField();
        txtNamaTugas = new TextField();
        txtHari = new TextField();
        txtJam = new TextField();
        txtDeadline = new TextField();

        txtDeadline.setPromptText("Contoh: 10-12-2026");

        cbPrioritas = new ComboBox<>();
        cbPrioritas.getItems().addAll(
                "Rendah", "Sedang", "Tinggi"
        );
        cbPrioritas.setValue("Rendah");

        cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll(
                "Belum Dikerjakan",
                "Sedang Dikerjakan",
                "Selesai"
        );
        cbStatus.setValue("Belum Dikerjakan");

        // Menambahkan komponen form

        panelForm.add(new Label("Mata Kuliah"), 0, 0);
        panelForm.add(txtMataKuliah, 1, 0);

        panelForm.add(new Label("Nama Tugas"), 0, 1);
        panelForm.add(txtNamaTugas, 1, 1);

        panelForm.add(new Label("Hari Kuliah"), 0, 2);
        panelForm.add(txtHari, 1, 2);

        panelForm.add(new Label("Jam Kuliah"), 0, 3);
        panelForm.add(txtJam, 1, 3);

        panelForm.add(new Label("Deadline"), 0, 4);
        panelForm.add(txtDeadline, 1, 4);

        panelForm.add(new Label("Prioritas"), 0, 5);
        panelForm.add(cbPrioritas, 1, 5);

        panelForm.add(new Label("Status"), 0, 6);
        panelForm.add(cbStatus, 1, 6);

        // FORM DIBUNGKUS DALAM TAMPILAN

        TitledPane bagianForm = new TitledPane(
                "Form Input Tugas",
                panelForm
        );

        bagianForm.setCollapsible(false);

        // TOMBOL

        Button btnTambah = new Button("Tambah");
        Button btnEdit = new Button("Edit");
        Button btnHapus = new Button("Hapus");
        Button btnBersihkan = new Button("Bersihkan");

        HBox panelTombol = new HBox(
                10,
                btnTambah,
                btnEdit,
                btnHapus,
                btnBersihkan
        );

        panelTombol.setAlignment(
                javafx.geometry.Pos.TOP_LEFT
        );

        panelTombol.setPadding(
                new javafx.geometry.Insets(8)
        );

        // Menghubungkan tombol dengan method

        btnTambah.setOnAction(e -> tambahTugas());
        btnEdit.setOnAction(e -> editTugas());
        btnHapus.setOnAction(e -> hapusTugas());
        btnBersihkan.setOnAction(e -> bersihkanForm());

        // PANEL BAGIAN ATAS

        VBox panelAtas = new VBox(
                bagianForm,
                panelTombol
        );

        // TABEL DATA TUGAS

        tabel = new TableView<>();

        tabel.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        TableColumn<Tugas, String> kolomMataKuliah =
                new TableColumn<>("Mata Kuliah");

        kolomMataKuliah.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getMataKuliah()
                )
        );

        TableColumn<Tugas, String> kolomNamaTugas =
                new TableColumn<>("Nama Tugas");

        kolomNamaTugas.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getNamaTugas()
                )
        );

        TableColumn<Tugas, String> kolomHari =
                new TableColumn<>("Hari");

        kolomHari.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getHari()
                )
        );

        TableColumn<Tugas, String> kolomJam =
                new TableColumn<>("Jam Kuliah");

        kolomJam.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getJam()
                )
        );

        TableColumn<Tugas, String> kolomDeadline =
                new TableColumn<>("Deadline");

        kolomDeadline.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getDeadline()
                )
        );

        TableColumn<Tugas, String> kolomPrioritas =
                new TableColumn<>("Prioritas");

        kolomPrioritas.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPrioritas()
                )
        );

        TableColumn<Tugas, String> kolomStatus =
                new TableColumn<>("Status");

        kolomStatus.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatus()
                )
        );

        tabel.getColumns().addAll(
                kolomMataKuliah,
                kolomNamaTugas,
                kolomHari,
                kolomJam,
                kolomDeadline,
                kolomPrioritas,
                kolomStatus
        );

        tabel.setItems(dataTabel);

        // PENCARIAN

        txtCari = new TextField();
        txtCari.setPromptText(
                "Cari berdasarkan mata kuliah atau nama tugas"
        );

        txtCari.textProperty().addListener(
                (observable, nilaiLama, nilaiBaru) -> {
                    cariTugas();
                }
        );

        // PANEL TABEL
        VBox panelTabel = new VBox(
                10,
                txtCari,
                tabel
        );

// PANEL TOMBOL DI SEBELAH KANAN
        VBox panelTombolKanan = new VBox(
                10,
                btnTambah,
                btnEdit,
                btnHapus,
                btnBersihkan
        );

        panelTombolKanan.setPrefWidth(110);
        panelTombolKanan.setAlignment(
                javafx.geometry.Pos.TOP_CENTER
        );

// MENGGABUNGKAN TABEL DAN TOMBOL
        HBox panelDaftar = new HBox(
                10,
                panelTabel,
                panelTombolKanan
        );

        HBox.setHgrow(
                panelTabel,
                javafx.scene.layout.Priority.ALWAYS
        );

// MEMBUAT JUDUL BAGIAN TABEL
        TitledPane bagianTabel = new TitledPane(
                "Daftar Tugas",
                panelDaftar
        );

        bagianTabel.setCollapsible(false);
        bagianTabel.setCollapsible(false);

        // KETIKA BARIS TABEL DIPILIH

        tabel.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, lama, baru) -> {

                    if (baru != null) {
                        isiFormDariTabel();
                    }

                });

        // MENGGABUNGKAN SELURUH PANEL

        VBox panelKonten = new VBox(
                15,
                panelAtas,
                bagianTabel
        );

        root.setCenter(panelKonten);

        return root;
    }

    // 4. METHOD TAMBAH TUGAS

    private void tambahTugas() {

        if (!validasiForm()) {
            return;
        }

        Tugas tugas = ambilDataForm();

        daftarTugas.add(tugas);

        simpanData();

        tampilkanData(txtCari.getText());

        bersihkanForm();

        tampilkanPesan(
                Alert.AlertType.INFORMATION,
                "Tugas berhasil ditambahkan!"
        );
    }

    // 5. METHOD EDIT TUGAS

    private void editTugas() {

        Tugas tugas = getTugasTerpilih();

        if (tugas == null) {

            tampilkanPesan(
                    Alert.AlertType.WARNING,
                    "Pilih tugas yang ingin diedit!"
            );

            return;
        }

        if (!validasiForm()) {
            return;
        }

        Tugas dataBaru = ambilDataForm();

        tugas.setMataKuliah(dataBaru.getMataKuliah());
        tugas.setNamaTugas(dataBaru.getNamaTugas());
        tugas.setHari(dataBaru.getHari());
        tugas.setJam(dataBaru.getJam());
        tugas.setDeadline(dataBaru.getDeadline());
        tugas.setPrioritas(dataBaru.getPrioritas());
        tugas.setStatus(dataBaru.getStatus());

        simpanData();

        tampilkanData(txtCari.getText());

        bersihkanForm();

        tampilkanPesan(
                Alert.AlertType.INFORMATION,
                "Data tugas berhasil diperbarui!"
        );
    }

    // 6. METHOD HAPUS TUGAS

    private void hapusTugas() {

        Tugas tugas = getTugasTerpilih();

        if (tugas == null) {

            tampilkanPesan(
                    Alert.AlertType.WARNING,
                    "Pilih tugas yang ingin dihapus!"
            );

            return;
        }

        Alert konfirmasi = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText(
                "Apakah kamu yakin ingin menghapus tugas ini?"
        );

        if (konfirmasi.showAndWait().orElse(
                ButtonType.CANCEL
        ) == ButtonType.OK) {

            daftarTugas.remove(tugas);

            simpanData();

            tampilkanData(txtCari.getText());

            bersihkanForm();

            tampilkanPesan(
                    Alert.AlertType.INFORMATION,
                    "Tugas berhasil dihapus!"
            );
        }
    }

    // 7. MENGAMBIL DATA FORM

    private Tugas ambilDataForm() {

        return new Tugas(
                txtMataKuliah.getText().trim(),
                txtNamaTugas.getText().trim(),
                txtHari.getText().trim(),
                txtJam.getText().trim(),
                txtDeadline.getText().trim(),
                cbPrioritas.getValue(),
                cbStatus.getValue()
        );
    }

    // 8. VALIDASI FORM

    private boolean validasiForm() {

        if (
                txtMataKuliah.getText().trim().isEmpty()
                        || txtNamaTugas.getText().trim().isEmpty()
                        || txtHari.getText().trim().isEmpty()
                        || txtJam.getText().trim().isEmpty()
                        || txtDeadline.getText().trim().isEmpty()
        ) {

            tampilkanPesan(
                    Alert.AlertType.WARNING,
                    "Semua data harus diisi!"
            );

            return false;
        }

        return true;
    }

    // 9. MENAMPILKAN DATA KE TABEL

    private void tampilkanData(String keyword) {

        dataTabel.clear();

        hasilPencarian.clear();

        keyword = keyword.toLowerCase(Locale.ROOT);

        for (Tugas tugas : daftarTugas) {

            String mataKuliah =
                    tugas.getMataKuliah().toLowerCase(Locale.ROOT);

            String namaTugas =
                    tugas.getNamaTugas().toLowerCase(Locale.ROOT);

            if (
                    mataKuliah.contains(keyword)
                            || namaTugas.contains(keyword)
            ) {

                hasilPencarian.add(tugas);

                dataTabel.add(tugas);
            }
        }
    }

    // 10. METHOD PENCARIAN

    private void cariTugas() {

        tampilkanData(txtCari.getText());
    }

    // 11. MENGAMBIL TUGAS YANG DIPILIH

    private Tugas getTugasTerpilih() {

        return tabel.getSelectionModel().getSelectedItem();
    }

    // 12. MENGISI FORM DARI TABEL

    private void isiFormDariTabel() {

        Tugas tugas = getTugasTerpilih();

        if (tugas != null) {

            txtMataKuliah.setText(tugas.getMataKuliah());
            txtNamaTugas.setText(tugas.getNamaTugas());
            txtHari.setText(tugas.getHari());
            txtJam.setText(tugas.getJam());
            txtDeadline.setText(tugas.getDeadline());

            cbPrioritas.setValue(tugas.getPrioritas());
            cbStatus.setValue(tugas.getStatus());
        }
    }

    // 13. MEMBERSIHKAN FORM

    private void bersihkanForm() {

        txtMataKuliah.clear();
        txtNamaTugas.clear();
        txtHari.clear();
        txtJam.clear();
        txtDeadline.clear();

        cbPrioritas.setValue("Rendah");
        cbStatus.setValue("Belum Dikerjakan");

        tabel.getSelectionModel().clearSelection();
    }

    // 14. MENYIMPAN DATA KE FILE CSV

    private void simpanData() {

        try (BufferedWriter writer = Files.newBufferedWriter(
                fileCSV,
                StandardCharsets.UTF_8
        )) {

            writer.write(
                    "Mata Kuliah,Nama Tugas,Hari,Jam,Deadline,Prioritas,Status"
            );

            writer.newLine();

            for (Tugas tugas : daftarTugas) {

                String baris = String.join(",",
                        formatCSV(tugas.getMataKuliah()),
                        formatCSV(tugas.getNamaTugas()),
                        formatCSV(tugas.getHari()),
                        formatCSV(tugas.getJam()),
                        formatCSV(tugas.getDeadline()),
                        formatCSV(tugas.getPrioritas()),
                        formatCSV(tugas.getStatus())
                );

                writer.write(baris);
                writer.newLine();
            }

        } catch (IOException e) {

            tampilkanPesan(
                    Alert.AlertType.ERROR,
                    "Gagal menyimpan data: " + e.getMessage()
            );
        }
    }

    // 15. FORMAT DATA CSV

    private String formatCSV(String teks) {

        return "\"" + teks.replace("\"", "\"\"") + "\"";
    }

    // 16. MEMUAT DATA DARI FILE CSV

    private void muatData() {

        if (!Files.exists(fileCSV)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                fileCSV,
                StandardCharsets.UTF_8
        )) {

            String baris;

            boolean barisPertama = true;

            while ((baris = reader.readLine()) != null) {

                if (barisPertama) {

                    barisPertama = false;
                    continue;
                }

                List<String> data = bacaCSV(baris);

                if (data.size() == 7) {

                    Tugas tugas = new Tugas(
                            data.get(0),
                            data.get(1),
                            data.get(2),
                            data.get(3),
                            data.get(4),
                            data.get(5),
                            data.get(6)
                    );

                    daftarTugas.add(tugas);
                }
            }

        } catch (IOException e) {

            tampilkanPesan(
                    Alert.AlertType.ERROR,
                    "Gagal memuat data: " + e.getMessage()
            );
        }
    }

    // 17. MEMBACA FORMAT CSV

    private List<String> bacaCSV(String baris) {

        List<String> hasil = new ArrayList<>();

        StringBuilder nilai = new StringBuilder();

        boolean dalamKutip = false;

        for (int i = 0; i < baris.length(); i++) {

            char karakter = baris.charAt(i);

            if (karakter == '"') {

                if (
                        dalamKutip
                                && i + 1 < baris.length()
                                && baris.charAt(i + 1) == '"'
                ) {

                    nilai.append('"');
                    i++;

                } else {

                    dalamKutip = !dalamKutip;
                }

            } else if (karakter == ',' && !dalamKutip) {

                hasil.add(nilai.toString());
                nilai.setLength(0);

            } else {

                nilai.append(karakter);
            }
        }

        hasil.add(nilai.toString());

        return hasil;
    }

    // 18. MENAMPILKAN PESAN

    private void tampilkanPesan(
            Alert.AlertType jenis,
            String pesan
    ) {

        Alert alert = new Alert(jenis);

        alert.setTitle("Sistem Manajemen Tugas Kuliah");
        alert.setHeaderText(null);
        alert.setContentText(pesan);

        alert.showAndWait();
    }

    // 19. METHOD MAIN

    public static void main(String[] args) {

        launch(args);
    }
}
