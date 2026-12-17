
package com.mycompany.smartfashion.controller;

import com.mycompany.smartfashion.Baju;
import com.mycompany.smartfashion.Celana;
import com.mycompany.smartfashion.Dress;
import com.mycompany.smartfashion.Produk;
import com.mycompany.smartfashion.model.SmartFashionModel;

import java.io.IOException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class SmartFashionController {

    private static final String JENIS_BAJU = "Baju";
    private static final String JENIS_CELANA = "Celana";
    private static final String JENIS_DRESS = "Dress";

    @FXML private TextField tfKode;
    @FXML private TextField tfNama;
    @FXML private TextField tfHarga;
    @FXML private TextField tfStok;
    @FXML private TextField tfUkuran;
    @FXML private TextField tfDetail;
    @FXML private TextField tfCari;

    @FXML private ComboBox<String> cbJenis;

    @FXML private ListView<Produk> lvProduk;

    @FXML private TextArea taDetail;

    @FXML private Label lblStatus;
    @FXML private Label lblJumlah;

    private SmartFashionModel model;

    // Menerima Model dari SmartFashionMVC.
    public void setModel(SmartFashionModel model) {
        this.model = model;
        refreshView();
    }

    // Inisialisasi komponen View.
    @FXML
    private void initialize() {

        lvProduk.setCellFactory(view -> new ListCell<Produk>() {

            @Override
            protected void updateItem(
                    Produk item,
                    boolean empty) {

                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(
                        item.getKodeProduk()
                        + " | "
                        + item.getNamaProduk()
                        + " | Rp"
                        + item.getHarga()
                        + " | Stok: "
                        + item.getStok()
                    );
                }
            }
        });

        cbJenis.setItems(
            FXCollections.observableArrayList(
                JENIS_BAJU,
                JENIS_CELANA,
                JENIS_DRESS
            )
        );

        cbJenis.setValue(JENIS_BAJU);

        cbJenis.valueProperty().addListener(
            (observable, nilaiLama, nilaiBaru) -> {

                if (JENIS_CELANA.equals(nilaiBaru)) {
                    tfUkuran.setPromptText("Contoh: 32");
                    tfDetail.setPromptText("Jenis celana");

                } else if (JENIS_DRESS.equals(nilaiBaru)) {
                    tfUkuran.setPromptText("Contoh: M");
                    tfDetail.setPromptText("Model dress");

                } else {
                    tfUkuran.setPromptText("Contoh: M");
                    tfDetail.setPromptText("Jenis baju");
                }
            }
        );

        lvProduk.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, lama, dipilih) -> {

                if (dipilih != null && model != null) {
                    taDetail.setText(
                        model.detailProduk(dipilih)
                    );
                }
            });
    }

    // Menambahkan produk baru.
    @FXML
    private void handleTambah() {

        try {

            String kode = tfKode.getText().trim();
            String nama = tfNama.getText().trim();
            String ukuran = tfUkuran.getText().trim();
            String detail = tfDetail.getText().trim();

            if (kode.isEmpty()
                    || nama.isEmpty()
                    || ukuran.isEmpty()
                    || detail.isEmpty()
                    || tfHarga.getText().trim().isEmpty()
                    || tfStok.getText().trim().isEmpty()) {

                tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Input Tidak Lengkap",
                    "Semua kolom wajib diisi."
                );

                return;
            }

            double harga = Double.parseDouble(
                tfHarga.getText().trim()
            );

            int stok = Integer.parseInt(
                tfStok.getText().trim()
            );

            if (harga < 0 || stok < 0) {
                tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Input Tidak Valid",
                    "Harga dan stok tidak boleh negatif."
                );
                return;
            }

            Produk produk;

            String jenis = cbJenis.getValue();

            if (JENIS_CELANA.equals(jenis)) {

                produk = new Celana(
                    kode, nama, harga, stok, ukuran, detail
                );

            } else if (JENIS_DRESS.equals(jenis)) {

                produk = new Dress(
                    kode, nama, harga, stok, ukuran, detail
                );

            } else {

                produk = new Baju(
                    kode, nama, harga, stok, ukuran, detail
                );
            }

            model.tambahProduk(produk);

            kosongkanForm();
            refreshView();

            setStatus("Produk berhasil ditambahkan.");

        } catch (NumberFormatException e) {

            tampilkanAlert(
                Alert.AlertType.WARNING,
                "Format Angka Salah",
                "Harga harus berupa angka dan stok harus berupa bilangan bulat."
            );

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            tampilkanAlert(
                Alert.AlertType.WARNING,
                "Tidak Dapat Menambah Produk",
                e.getMessage()
            );

        } catch (RuntimeException e) {

            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Kesalahan Sistem",
                e.getMessage()
            );
        }
    }

    // Menghapus produk yang dipilih.
    @FXML
    private void handleHapus() {

        Produk dipilih = lvProduk
            .getSelectionModel()
            .getSelectedItem();

        if (dipilih == null) {

            tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Produk Belum Dipilih",
                "Pilih produk yang akan dihapus."
            );

            return;
        }

        try {

            model.hapusProduk(dipilih.getKodeProduk());

            taDetail.clear();
            refreshView();

            setStatus("Produk berhasil dihapus.");

        } catch (RuntimeException e) {

            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Gagal Menghapus",
                e.getMessage()
            );
        }
    }

    // Pencarian produk.
    @FXML
    private void handleCari() {
        refreshView();
    }

    // Reset pencarian.
    @FXML
    private void handleResetCari() {
        tfCari.clear();
        refreshView();
    }

    // Menghitung diskon.
    @FXML
    private void handleDiskon() {

        Produk produk = lvProduk
            .getSelectionModel()
            .getSelectedItem();

        if (produk == null) {

            tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Pilih Produk",
                "Pilih produk terlebih dahulu."
            );

            return;
        }

        taDetail.setText(
            model.hitungDiskon(produk)
        );
    }

    // Memproses penukaran.
    @FXML
    private void handleTukar() {

        Produk produk = lvProduk
            .getSelectionModel()
            .getSelectedItem();

        if (produk == null) {

            tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Pilih Produk",
                "Pilih produk terlebih dahulu."
            );

            return;
        }

        taDetail.setText(
            model.prosesPenukaran(produk)
        );
    }

    // Menyimpan data.
    @FXML
    private void handleSimpan() {

        try {

            model.simpanData();

            setStatus(
                "Data berhasil disimpan ke data_produk.dat."
            );

        } catch (IOException | RuntimeException e) {

            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Gagal Menyimpan",
                e.getMessage()
            );
        }
    }

    // Memuat data.
    @FXML
    private void handleMuat() {

        try {

            model.muatData();
            refreshView();

            setStatus(
                "Data berhasil dimuat dari data_produk.dat."
            );

        } catch (IOException
                | ClassNotFoundException
                | RuntimeException e) {

            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Gagal Memuat",
                e.getMessage()
            );
        }
    }

    // Membaca log transaksi.
    @FXML
    private void handleLog() {

        try {

            taDetail.setText(model.bacaLog());

        } catch (IOException e) {

            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Gagal Membaca Log",
                e.getMessage()
            );
        }
    }

    // Memperbarui daftar produk pada View.
    private void refreshView() {

        if (model == null) {
            return;
        }

        String kataKunci = tfCari == null
            ? ""
            : tfCari.getText();

        var hasil = model.cariProduk(kataKunci);

        lvProduk.setItems(
            FXCollections.observableArrayList(hasil)
        );

        lblJumlah.setText(
            "Produk: "
            + hasil.size()
            + " / "
            + model.getJumlahProduk()
        );
    }

    // Membersihkan form.
    private void kosongkanForm() {

        tfKode.clear();
        tfNama.clear();
        tfHarga.clear();
        tfStok.clear();
        tfUkuran.clear();
        tfDetail.clear();
    }

    private void setStatus(String pesan) {
        lblStatus.setText(pesan);
    }

    // Menampilkan pesan kepada pengguna.
    private void tampilkanAlert(
            Alert.AlertType tipe,
            String judul,
            String pesan) {

        Alert alert = new Alert(tipe);

        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);

        alert.showAndWait();
    }
}
