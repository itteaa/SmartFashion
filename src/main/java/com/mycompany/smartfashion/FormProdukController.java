package com.mycompany.smartfashion;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Predicate;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

// Pertemuan 14: Controller untuk FormProdukView.fxml
public class FormProdukController {

    // Custom exception untuk pelanggaran aturan bisnis
    public static class ProdukTidakValidException extends Exception {
        public ProdukTidakValidException(String pesan) {
            super(pesan);
        }
    }

    // Nama variabel WAJIB sama dengan fx:id di FormProdukView.fxml
    @FXML private ToggleGroup toggleJenis;
    @FXML private RadioButton rbBaju;
    @FXML private RadioButton rbCelana;
    @FXML private RadioButton rbDress;
    @FXML private TextField tfKode;
    @FXML private TextField tfNama;
    @FXML private TextField tfHarga;
    @FXML private TextField tfStok;
    @FXML private ComboBox<String> cbUkuran;
    @FXML private TextField tfDetail;
    @FXML private DatePicker dpTanggal;
    @FXML private CheckBox chkKonfirmasi;
    @FXML private Label lblError;
    @FXML private Label lblStatus;
    @FXML private Button btnReset;
    @FXML private Button btnTemplate;

    private static final String STYLE_ERROR =
            "-fx-border-color: red; -fx-border-width: 1.5;";

    private Stage stage;
    private Predicate<String> kodeSudahAda;
    private Predicate<Produk> penyimpan;

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        dpTanggal.setValue(LocalDate.now());
        isiUkuran();
        // Pilihan ukuran berubah mengikuti jenis produk
        toggleJenis.selectedToggleProperty().addListener(
                (obs, lama, baru) -> isiUkuran());
    }

    // Dipanggil SmartFashionGUI setelah FXML dimuat
    public void setPenghubung(Stage stage, Predicate<String> kodeSudahAda,
                              Predicate<Produk> penyimpan) {
        this.stage = stage;
        this.kodeSudahAda = kodeSudahAda;
        this.penyimpan = penyimpan;
        stage.setOnCloseRequest(this::handleTutupJendela);
    }

    // =====================================================
    // EVENT HANDLING (memanfaatkan parameter event)
    // =====================================================

    // ActionEvent: satu handler untuk dua tombol, dibedakan getSource()
    @FXML
    private void handleAksiCepat(ActionEvent event) {
        Object sumber = event.getSource();

        if (sumber == btnReset) {
            if (!formBerubah() || konfirmasi("Konfirmasi Reset",
                    "Semua isian akan dihapus. Lanjutkan?")) {
                kosongkanForm();
                setStatus("Formulir direset.", true);
            }
        } else if (sumber == btnTemplate) {
            // ChoiceDialog: memilih template produk
            ChoiceDialog<String> dialog = new ChoiceDialog<>("Kaos Basic",
                    Arrays.asList("Kaos Basic", "Celana Chino", "Dress Casual"));
            dialog.initOwner(stage);
            dialog.setTitle("Template Produk");
            dialog.setHeaderText("Isi formulir otomatis");
            dialog.setContentText("Pilih template:");
            Optional<String> hasil = dialog.showAndWait();
            hasil.ifPresent(this::terapkanTemplate);
        }
    }

    // KeyEvent: Ctrl+S untuk simpan, ESC untuk menutup formulir
    @FXML
    private void handleKeyboard(KeyEvent event) {
        if (event.isControlDown() && event.getCode() == KeyCode.S) {
            handleSimpan();
            event.consume();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            handleTutup();
            event.consume();
        }
    }

    // WindowEvent: mencegah jendela tertutup jika ada isian belum disimpan
    private void handleTutupJendela(WindowEvent event) {
        if (formBerubah() && !konfirmasi("Perubahan Belum Disimpan",
                "Data yang sudah diisi akan hilang. Tutup formulir?")) {
            event.consume();
        }
    }

    @FXML
    private void handleTutup() {
        stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST));
    }

    // =====================================================
    // SIMPAN: validasi -> konfirmasi -> simpan (dengan try-catch)
    // =====================================================
    @FXML
    private void handleSimpan() {
        try {
            if (!validasiForm()) {
                alert(AlertType.WARNING, "Validasi Gagal",
                        "Data belum valid. Periksa kolom bertanda merah.");
                setStatus("Terdapat isian yang belum valid.", false);
                return;
            }

            Produk produk = buatProduk();

            if (!konfirmasi("Konfirmasi Penyimpanan", "Simpan \""
                    + produk.getNamaProduk() + "\" ("
                    + produk.getKodeProduk() + ") ke daftar produk?")) {
                setStatus("Penyimpanan dibatalkan.", false);
                return;
            }

            if (!penyimpan.test(produk)) {
                throw new ProdukTidakValidException(
                        "Data produk sudah penuh, produk tidak dapat ditambah.");
            }

            ManajemenFile.catatLog("FORM FXML - tambah " + produk.getKodeProduk()
                    + " - " + produk.getNamaProduk()
                    + " | tanggal masuk: " + dpTanggal.getValue());

            alert(AlertType.INFORMATION, "Berhasil",
                    "Produk \"" + produk.getNamaProduk() + "\" berhasil disimpan.");
            kosongkanForm();
            setStatus("Produk berhasil disimpan.", true);

        } catch (ProdukTidakValidException e) {
            alert(AlertType.ERROR, "Gagal Menyimpan", e.getMessage());
            setStatus(e.getMessage(), false);
        } catch (NumberFormatException e) {
            alert(AlertType.ERROR, "Format Angka Salah",
                    "Harga atau stok tidak dapat dikonversi menjadi angka.");
        } catch (Exception e) {
            alert(AlertType.ERROR, "Kesalahan Sistem",
                    "Terjadi kesalahan tak terduga. Silakan coba lagi.");
            e.printStackTrace();
        }
    }

    // =====================================================
    // VALIDASI INPUT: keberadaan, regex, keunikan, tipe data, rentang, tanggal
    // =====================================================
    private boolean validasiForm() {
        bersihkanError();
        StringBuilder pesan = new StringBuilder();

        String awalan = awalanKode();
        String kode = tfKode.getText().trim().toUpperCase();
        String nama = tfNama.getText().trim();

        // Keberadaan + format (regex) + keunikan kode
        if (kode.isEmpty()) {
            tandai(tfKode, pesan, "Kode wajib diisi.");
        } else if (!kode.matches(awalan + "\\d{3}")) {
            tandai(tfKode, pesan, "Format kode: " + awalan
                    + " + 3 digit (contoh " + awalan + "001).");
        } else if (kodeSudahAda.test(kode)) {
            tandai(tfKode, pesan, "Kode sudah terdaftar.");
        }

        // Keberadaan + panjang karakter
        if (nama.length() < 3 || nama.length() > 50) {
            tandai(tfNama, pesan, "Nama wajib diisi (3 sampai 50 karakter).");
        }

        // Tipe data + rentang nilai
        try {
            double harga = Double.parseDouble(tfHarga.getText().trim());
            if (harga < 1000 || harga > 10000000) {
                tandai(tfHarga, pesan, "Harga harus Rp1.000 sampai Rp10.000.000.");
            }
        } catch (NumberFormatException e) {
            tandai(tfHarga, pesan, "Harga harus berupa angka.");
        }

        try {
            int stok = Integer.parseInt(tfStok.getText().trim());
            if (stok < 0 || stok > 10000) {
                tandai(tfStok, pesan, "Stok harus 0 sampai 10.000.");
            }
        } catch (NumberFormatException e) {
            tandai(tfStok, pesan, "Stok harus berupa bilangan bulat.");
        }

        if (cbUkuran.getValue() == null) {
            tandai(cbUkuran, pesan, "Pilih ukuran produk.");
        }
        if (tfDetail.getText().trim().length() < 2) {
            tandai(tfDetail, pesan, "Jenis/model wajib diisi (min. 2 karakter).");
        }

        // Tanggal: wajib diisi dan tidak boleh di masa depan
        if (dpTanggal.getValue() == null
                || dpTanggal.getValue().isAfter(LocalDate.now())) {
            tandai(dpTanggal, pesan, "Tanggal wajib diisi dan tidak boleh di masa depan.");
        }
        if (!chkKonfirmasi.isSelected()) {
            pesan.append("- Centang pernyataan bahwa data sudah benar.\n");
        }

        lblError.setText(pesan.toString());
        return pesan.length() == 0;
    }

    // =====================================================
    // METODE BANTU
    // =====================================================
    private Produk buatProduk() {
        String kode = tfKode.getText().trim().toUpperCase();
        String nama = tfNama.getText().trim();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        int stok = Integer.parseInt(tfStok.getText().trim());
        String ukuran = cbUkuran.getValue();
        String detail = tfDetail.getText().trim();

        if (rbCelana.isSelected()) {
            return new Celana(kode, nama, harga, stok, ukuran, detail);
        } else if (rbDress.isSelected()) {
            return new Dress(kode, nama, harga, stok, ukuran, detail);
        }
        return new Baju(kode, nama, harga, stok, ukuran, detail);
    }

    private String awalanKode() {
        if (rbCelana.isSelected()) {
            return "CL";
        } else if (rbDress.isSelected()) {
            return "DR";
        }
        return "BJ";
    }

    private void isiUkuran() {
        if (rbCelana.isSelected()) {
            cbUkuran.getItems().setAll("28", "30", "32", "34", "36");
        } else {
            cbUkuran.getItems().setAll("XS", "S", "M", "L", "XL", "XXL");
        }
        cbUkuran.setValue(null);
        tfKode.setPromptText("Contoh: " + awalanKode() + "001");
    }

    private void terapkanTemplate(String template) {
        if (template.startsWith("Celana")) {
            rbCelana.setSelected(true);
            tfNama.setText("Celana Chino");
            tfHarga.setText("210000");
            tfStok.setText("8");
            cbUkuran.setValue("32");
            tfDetail.setText("Chino");
        } else if (template.startsWith("Dress")) {
            rbDress.setSelected(true);
            tfNama.setText("Dress Casual");
            tfHarga.setText("250000");
            tfStok.setText("5");
            cbUkuran.setValue("M");
            tfDetail.setText("Casual");
        } else {
            rbBaju.setSelected(true);
            tfNama.setText("Kaos Basic");
            tfHarga.setText("75000");
            tfStok.setText("10");
            cbUkuran.setValue("M");
            tfDetail.setText("Kaos");
        }
        bersihkanError();
        setStatus("Template diterapkan. Lengkapi kode produk.", true);
    }

    private boolean formBerubah() {
        return !tfKode.getText().trim().isEmpty()
                || !tfNama.getText().trim().isEmpty()
                || !tfHarga.getText().trim().isEmpty()
                || !tfStok.getText().trim().isEmpty()
                || !tfDetail.getText().trim().isEmpty();
    }

    private void kosongkanForm() {
        rbBaju.setSelected(true);
        tfKode.clear();
        tfNama.clear();
        tfHarga.clear();
        tfStok.clear();
        tfDetail.clear();
        chkKonfirmasi.setSelected(false);
        dpTanggal.setValue(LocalDate.now());
        isiUkuran();
        bersihkanError();
    }

    private void tandai(Control komponen, StringBuilder pesan, String teks) {
        komponen.setStyle(STYLE_ERROR);
        pesan.append("- ").append(teks).append("\n");
    }

    private void bersihkanError() {
        Control[] komponen = {tfKode, tfNama, tfHarga, tfStok,
            cbUkuran, tfDetail, dpTanggal};
        for (Control k : komponen) {
            k.setStyle("");
        }
        lblError.setText("");
    }

    private void setStatus(String pesan, boolean berhasil) {
        lblStatus.setStyle(berhasil
                ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        lblStatus.setText(pesan);
    }

    // Alert INFORMATION / WARNING / ERROR
    private void alert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.initOwner(stage);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    // Alert CONFIRMATION: showAndWait() mengembalikan Optional<ButtonType>
    private boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.initOwner(stage);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }
}