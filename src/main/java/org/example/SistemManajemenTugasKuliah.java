package org.example;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class SistemManajemenTugasKuliah extends JFrame {

    // 1. DEKLARASI VARIABEL DAN KOMPONEN

    private ArrayList<Tugas> daftarTugas = new ArrayList<>();
    private ArrayList<Tugas> hasilPencarian = new ArrayList<>();

    private JTextField txtMataKuliah;
    private JTextField txtNamaTugas;
    private JTextField txtHari;
    private JTextField txtJam;
    private JTextField txtDeadline;
    private JTextField txtCari;

    private JComboBox<String> cbPrioritas;
    private JComboBox<String> cbStatus;

    private JTable tabel;
    private DefaultTableModel modelTabel;

    // File penyimpanan CSV berada di folder kerja proyek
    private final Path fileCSV = Paths.get(
            System.getProperty("user.dir"),
            "tugas.csv"
    );

    // 2. CONSTRUCTOR

    public SistemManajemenTugasKuliah() {

        setTitle("Sistem Manajemen Tugas Kuliah");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buatTampilan();

        // Memuat data lama saat aplikasi dibuka
        muatData();

        // Menampilkan data yang sudah dimuat
        tampilkanData("");

    }

    // 3. MEMBUAT TAMPILAN GUI

    private void buatTampilan() {

        setLayout(new BorderLayout(10, 10));

        // Judul aplikasi
        JLabel judul = new JLabel(
                "SISTEM MANAJEMEN TUGAS KULIAH",
                SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setBorder(BorderFactory.createEmptyBorder(
                20, 10, 10, 10
        ));

        add(judul, BorderLayout.NORTH);

        // FORM INPUT

        JPanel panelForm = new JPanel(
                new GridLayout(7, 2, 10, 10)
        );

        panelForm.setBorder(
                BorderFactory.createTitledBorder("Form Input Tugas")
        );

        txtMataKuliah = new JTextField();
        txtNamaTugas = new JTextField();
        txtHari = new JTextField();
        txtJam = new JTextField();
        txtDeadline = new JTextField();

        txtDeadline.setToolTipText("Contoh: 10-12-2026");

        cbPrioritas = new JComboBox<>(
                new String[]{"Rendah", "Sedang", "Tinggi"}
        );

        cbStatus = new JComboBox<>(
                new String[]{
                        "Belum Dikerjakan",
                        "Sedang Dikerjakan",
                        "Selesai"
                }
        );

        panelForm.add(new JLabel("Mata Kuliah"));
        panelForm.add(txtMataKuliah);

        panelForm.add(new JLabel("Nama Tugas"));
        panelForm.add(txtNamaTugas);

        panelForm.add(new JLabel("Hari Kuliah"));
        panelForm.add(txtHari);

        panelForm.add(new JLabel("Jam Kuliah"));
        panelForm.add(txtJam);

        panelForm.add(new JLabel("Deadline"));
        panelForm.add(txtDeadline);

        panelForm.add(new JLabel("Prioritas"));
        panelForm.add(cbPrioritas);

        panelForm.add(new JLabel("Status"));
        panelForm.add(cbStatus);

        // TOMBOL

        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel panelTombol = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);


        // Menghubungkan tombol dengan method
        btnTambah.addActionListener(e -> tambahTugas());
        btnEdit.addActionListener(e -> editTugas());
        btnHapus.addActionListener(e -> hapusTugas());
        btnBersihkan.addActionListener(e -> bersihkanForm());


        // Panel bagian atas
        JPanel panelAtas = new JPanel(new BorderLayout());

        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        // TABEL DATA TUGAS

        modelTabel = new DefaultTableModel(
                new String[]{
                        "Mata Kuliah",
                        "Nama Tugas",
                        "Hari",
                        "Jam Kuliah",
                        "Deadline",
                        "Prioritas",
                        "Status"
                }, 0
        ) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

        };

        tabel = new JTable(modelTabel);

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tabel);

        JPanel panelTabel = new JPanel(new BorderLayout(5, 5));

        panelTabel.setBorder(
                BorderFactory.createTitledBorder("Daftar Tugas")
        );

        // PENCARIAN

        txtCari = new JTextField();

        txtCari.setToolTipText(
                "Cari berdasarkan mata kuliah atau nama tugas"
        );

        panelTabel.add(txtCari, BorderLayout.NORTH);
        panelTabel.add(scrollPane, BorderLayout.CENTER);


        // Pencarian otomatis ketika pengguna mengetik
        txtCari.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        cariTugas();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        cariTugas();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        cariTugas();
                    }

                }
        );


        // Ketika baris tabel dipilih, data masuk ke form
        tabel.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }

        });


        // Menggabungkan seluruh panel
        JPanel panelKonten = new JPanel(new BorderLayout(10, 10));

        panelKonten.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        panelKonten.add(panelAtas, BorderLayout.NORTH);
        panelKonten.add(panelTabel, BorderLayout.CENTER);

        add(panelKonten, BorderLayout.CENTER);

    }


    // 4. METHOD TAMBAH TUGAS

    private void tambahTugas() {

        if (!validasiForm()) {
            return;
        }

        Tugas tugas = ambilDataForm();

        daftarTugas.add(tugas);

        // Menyimpan perubahan ke CSV
        simpanData();

        tampilkanData(txtCari.getText());

        bersihkanForm();

        JOptionPane.showMessageDialog(
                this,
                "Tugas berhasil ditambahkan!"
        );

    }


    // 5. METHOD EDIT TUGAS

    private void editTugas() {

        Tugas tugas = getTugasTerpilih();

        if (tugas == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih tugas yang ingin diedit!"
            );

            return;
        }

        if (!validasiForm()) {
            return;
        }

        // Mengubah data objek yang dipilih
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

        JOptionPane.showMessageDialog(
                this,
                "Data tugas berhasil diperbarui!"
        );

    }


    // 6. METHOD HAPUS TUGAS

    private void hapusTugas() {

        Tugas tugas = getTugasTerpilih();

        if (tugas == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih tugas yang ingin dihapus!"
            );

            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus tugas ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {

            daftarTugas.remove(tugas);

            simpanData();

            tampilkanData(txtCari.getText());

            bersihkanForm();

            JOptionPane.showMessageDialog(
                    this,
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
                cbPrioritas.getSelectedItem().toString(),
                cbStatus.getSelectedItem().toString()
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

            JOptionPane.showMessageDialog(
                    this,
                    "Semua data harus diisi!"
            );

            return false;

        }

        return true;

    }


    // 9. MENAMPILKAN DATA KE TABEL

    private void tampilkanData(String keyword) {

        modelTabel.setRowCount(0);

        hasilPencarian.clear();

        for (Tugas tugas : daftarTugas) {

            String mataKuliah = tugas.getMataKuliah().toLowerCase();
            String namaTugas = tugas.getNamaTugas().toLowerCase();

            keyword = keyword.toLowerCase();

            if (
                    mataKuliah.contains(keyword)
                            || namaTugas.contains(keyword)
            ) {

                hasilPencarian.add(tugas);

                modelTabel.addRow(new Object[]{
                        tugas.getMataKuliah(),
                        tugas.getNamaTugas(),
                        tugas.getHari(),
                        tugas.getJam(),
                        tugas.getDeadline(),
                        tugas.getPrioritas(),
                        tugas.getStatus()
                });

            }

        }

    }


    // 10. METHOD PENCARIAN

    private void cariTugas() {

        tampilkanData(txtCari.getText());

    }


    // 11. MENGAMBIL TUGAS YANG DIPILIH

    private Tugas getTugasTerpilih() {

        int baris = tabel.getSelectedRow();

        if (baris >= 0 && baris < hasilPencarian.size()) {

            return hasilPencarian.get(baris);

        }

        return null;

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

            cbPrioritas.setSelectedItem(tugas.getPrioritas());
            cbStatus.setSelectedItem(tugas.getStatus());

        }

    }


    // 13. MEMBERSIHKAN FORM

    private void bersihkanForm() {

        txtMataKuliah.setText("");
        txtNamaTugas.setText("");
        txtHari.setText("");
        txtJam.setText("");
        txtDeadline.setText("");

        cbPrioritas.setSelectedIndex(1);
        cbStatus.setSelectedIndex(0);

        tabel.clearSelection();

    }


    // 14. MENYIMPAN DATA KE FILE CSV

    private void simpanData() {

        try (BufferedWriter writer = Files.newBufferedWriter(
                fileCSV,
                StandardCharsets.UTF_8
        )) {

            // Header CSV
            writer.write(
                    "Mata Kuliah,Nama Tugas,Hari,Jam,Deadline,Prioritas,Status"
            );

            writer.newLine();

            // Menulis seluruh data tugas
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

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan data: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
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

                // Melewati header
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

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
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


    // 18. METHOD MAIN

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new SistemManajemenTugasKuliah().setVisible(true);

        });

    }

}


