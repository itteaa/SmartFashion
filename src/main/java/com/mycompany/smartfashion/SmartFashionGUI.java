package com.mycompany.smartfashion;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

// GUI JavaFX (Pertemuan 13)
public class SmartFashionGUI extends Application {

    // ---------- Stage dan Scene ----------
    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // ---------- Data model (memakai class lama tanpa perubahan) ----------
    private Produk[] daftarProduk = new Produk[20];
    private int jumlahProduk = 0;

    // ---------- Akun login ----------
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    // ---------- Controls yang diakses banyak method ----------
    private TextField fieldUsername;
    private PasswordField fieldPassword;
    private Label labelPesanLogin;

    private Label labelUser;
    private TextField fieldCari;
    private ListView<Produk> listProduk;
    private TextArea areaDetail;
    private Label labelStatus;
    private Label labelJumlah;

    private ComboBox<String> comboJenis;
    private TextField fieldKode;
    private TextField fieldNama;
    private TextField fieldHarga;
    private TextField fieldStok;
    private TextField fieldUkuran;
    private TextField fieldDetail;
    private Label labelDetail;

    private static final String STYLE_TOMBOL
            = "-fx-background-color: #2c3e50; -fx-text-fill: white;"
            + " -fx-cursor: hand;";
    private static final String STYLE_TOMBOL_HOVER
            = "-fx-background-color: #e67e22; -fx-text-fill: white;"
            + " -fx-cursor: hand;";

    // =====================================================
    // TITIK AWAL GUI
    // =====================================================
    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // Memuat data (Deserialization) atau memakai data awal
        muatAtauSiapkanData();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Auto-save saat jendela ditutup dengan tombol X
        stage.setOnCloseRequest(event -> {
            if (ManajemenFile.simpanDataKeFile(daftarProduk, jumlahProduk)) {
                ManajemenFile.catatLog("KELUAR - " + jumlahProduk
                        + " produk disimpan otomatis (jendela ditutup)");
            }
        });

        tampilkanLogin();
        stage.show();
    }

    // =====================================================
    // PERPINDAHAN SCENE DALAM SATU STAGE
    // =====================================================
    private void tampilkanLogin() {
        stage.setTitle("SmartFashion - Login Petugas");
        stage.setResizable(false);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setScene(sceneLogin);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        stage.setTitle("SmartFashion - Dashboard Produk");
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.setScene(sceneDashboard);
        stage.setWidth(950);
        stage.setHeight(700);
        stage.centerOnScreen();
    }

    // =====================================================
    // SCENE 1: HALAMAN LOGIN
    // Layout: VBox (root), GridPane (form), HBox (tombol)
    // =====================================================
    private Scene buatSceneLogin() {
        Label judul = new Label("SMARTFASHION");
        judul.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        Label subJudul = new Label("Sistem Data Produk Fashion");

        Label labelUsername = new Label("Username:");
        fieldUsername = new TextField();
        fieldUsername.setPromptText("Masukkan username...");

        Label labelPassword = new Label("Password:");
        fieldPassword = new PasswordField();
        fieldPassword.setPromptText("Masukkan password...");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);
        form.add(labelUsername, 0, 0);
        form.add(fieldUsername, 1, 0);
        form.add(labelPassword, 0, 1);
        form.add(fieldPassword, 1, 1);

        Button tombolMasuk = new Button("Masuk");
        Button tombolKeluar = new Button("Keluar");
        aturEfekHover(tombolMasuk);
        aturEfekHover(tombolKeluar);

        HBox barisTombol = new HBox(10, tombolMasuk, tombolKeluar);
        barisTombol.setAlignment(Pos.CENTER);

        labelPesanLogin = new Label();
        labelPesanLogin.setStyle("-fx-text-fill: red;");

        VBox root = new VBox(15, judul, subJudul, form,
                barisTombol, labelPesanLogin);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        // ActionEvent: klik tombol Masuk
        tombolMasuk.setOnAction(event -> prosesLogin());

        // ActionEvent: tekan Enter di PasswordField
        fieldPassword.setOnAction(event -> prosesLogin());

        // ActionEvent: klik tombol Keluar
        tombolKeluar.setOnAction(event -> Platform.exit());

        return new Scene(root, 420, 380);
    }

    private void prosesLogin() {
        String user = fieldUsername.getText().trim();
        String pass = fieldPassword.getText();

        if (USERNAME.equals(user) && PASSWORD.equals(pass)) {
            labelPesanLogin.setText("");
            labelUser.setText("Petugas: " + user);
            ManajemenFile.catatLog("LOGIN - petugas " + user + " masuk");
            segarkanList("");
            areaDetail.setText("Selamat datang, " + user + "!\n"
                    + "Klik dua kali pada produk untuk melihat detailnya.");
            setStatus("Login berhasil.");
            tampilkanDashboard();
        } else {
            labelPesanLogin.setText("Username atau password salah!");
            fieldPassword.clear();
        }
    }

    // =====================================================
    // SCENE 2: DASHBOARD UTAMA
    // Layout: BorderPane (kerangka), HBox (navbar, pencarian,
    // status bar), VBox (sidebar, area tengah), GridPane (form)
    // =====================================================
    private Scene buatSceneDashboard() {
        BorderPane root = new BorderPane();

        // ---------- TOP: navbar ----------
        Label judulNavbar = new Label("SMARTFASHION");
        judulNavbar.setStyle("-fx-text-fill: white; -fx-font-size: 18px;"
                + " -fx-font-weight: bold;");

        Region spacerNavbar = new Region();
        HBox.setHgrow(spacerNavbar, Priority.ALWAYS);

        labelUser = new Label("Petugas: -");
        labelUser.setStyle("-fx-text-fill: white;");

        Button tombolLogout = new Button("Logout");
        aturEfekHover(tombolLogout);

        HBox navbar = new HBox(15, judulNavbar, spacerNavbar,
                labelUser, tombolLogout);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(10, 15, 10, 15));
        navbar.setStyle("-fx-background-color: #34495e;");
        root.setTop(navbar);

        // ---------- LEFT: sidebar menu ----------
        Button tombolSemua = new Button("Tampilkan Semua");
        Button tombolDiskon = new Button("Hitung Diskon");
        Button tombolTukar = new Button("Proses Penukaran");
        Button tombolSimpan = new Button("Simpan Data");
        Button tombolMuat = new Button("Muat Data");
        Button tombolLog = new Button("Lihat Log");
        Button tombolFormFxml = new Button("Form Produk (FXML)"); // Pertemuan 14

        Button[] tombolSidebar = {tombolSemua, tombolDiskon, tombolTukar,
            tombolSimpan, tombolMuat, tombolLog};
        for (Button t : tombolSidebar) {
            t.setMaxWidth(Double.MAX_VALUE);
            aturEfekHover(t);
        }

        Label judulSidebar = new Label("MENU");
        judulSidebar.setStyle("-fx-font-weight: bold;");

        VBox sidebar = new VBox(10, judulSidebar, tombolSemua, tombolDiskon,
                tombolTukar, tombolSimpan, tombolMuat, tombolLog);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(170);
        sidebar.setStyle("-fx-background-color: #ecf0f1;");
        // Pertemuan 14: tombol pembuka formulir FXML
        tombolFormFxml.setMaxWidth(Double.MAX_VALUE);
        aturEfekHover(tombolFormFxml);
        sidebar.getChildren().add(tombolFormFxml);
        root.setLeft(sidebar);

        // ---------- CENTER: pencarian, daftar, detail, form ----------
        Label labelCari = new Label("Cari nama:");
        fieldCari = new TextField();
        fieldCari.setPromptText("Ketik untuk mencari (ESC = reset)...");
        HBox.setHgrow(fieldCari, Priority.ALWAYS);
        HBox barisCari = new HBox(10, labelCari, fieldCari);
        barisCari.setAlignment(Pos.CENTER_LEFT);

        listProduk = new ListView<>();
        listProduk.setPrefHeight(170);
        listProduk.setCellFactory(lv -> new ListCell<Produk>() {
            @Override
            protected void updateItem(Produk p, boolean kosong) {
                super.updateItem(p, kosong);
                if (kosong || p == null) {
                    setText(null);
                } else {
                    setText(p.getKodeProduk() + " | " + p.getNamaProduk()
                            + " | Rp" + String.format("%,.0f", p.getHarga())
                            + " | Stok: " + p.getStok());
                }
            }
        });

        areaDetail = new TextArea();
        areaDetail.setEditable(false);
        areaDetail.setPrefRowCount(7);

        Label labelForm = new Label("Tambah Produk Baru");
        labelForm.setStyle("-fx-font-weight: bold;");

        comboJenis = new ComboBox<>();
        comboJenis.getItems().addAll("Baju", "Celana", "Dress");
        comboJenis.setValue("Baju");

        fieldKode = new TextField();
        fieldNama = new TextField();
        fieldHarga = new TextField();
        fieldStok = new TextField();
        fieldUkuran = new TextField();
        fieldDetail = new TextField();
        labelDetail = new Label("Jenis baju:");

        Button tombolTambah = new Button("Tambah");
        aturEfekHover(tombolTambah);

        GridPane formTambah = new GridPane();
        formTambah.setHgap(10);
        formTambah.setVgap(8);
        formTambah.add(new Label("Jenis:"), 0, 0);
        formTambah.add(comboJenis, 1, 0);
        formTambah.add(new Label("Kode:"), 2, 0);
        formTambah.add(fieldKode, 3, 0);
        formTambah.add(new Label("Nama:"), 0, 1);
        formTambah.add(fieldNama, 1, 1);
        formTambah.add(new Label("Harga:"), 2, 1);
        formTambah.add(fieldHarga, 3, 1);
        formTambah.add(new Label("Stok:"), 0, 2);
        formTambah.add(fieldStok, 1, 2);
        formTambah.add(new Label("Ukuran:"), 2, 2);
        formTambah.add(fieldUkuran, 3, 2);
        formTambah.add(labelDetail, 0, 3);
        formTambah.add(fieldDetail, 1, 3);
        formTambah.add(tombolTambah, 3, 3);

        VBox areaTengah = new VBox(10, barisCari, listProduk,
                new Label("Detail / Hasil Aksi:"), areaDetail,
                labelForm, formTambah);
        areaTengah.setPadding(new Insets(15));

        ScrollPane scrollTengah = new ScrollPane(areaTengah);
        scrollTengah.setFitToWidth(true);
        root.setCenter(scrollTengah);

        // ---------- BOTTOM: status bar ----------
        labelStatus = new Label("Siap.");
        labelJumlah = new Label();

        Region spacerStatus = new Region();
        HBox.setHgrow(spacerStatus, Priority.ALWAYS);

        HBox statusBar = new HBox(10, labelStatus, spacerStatus, labelJumlah);
        statusBar.setPadding(new Insets(6, 15, 6, 15));
        statusBar.setStyle("-fx-background-color: #bdc3c7;");
        root.setBottom(statusBar);

        // =================== EVENT HANDLER ===================
        // ActionEvent: tombol-tombol
        tombolLogout.setOnAction(event -> prosesLogout());
        tombolSemua.setOnAction(event -> {
            fieldCari.clear();
            segarkanList("");
            setStatus("Menampilkan seluruh produk.");
        });
        tombolDiskon.setOnAction(event -> aksiDiskon());
        tombolTukar.setOnAction(event -> aksiPenukaran());
        tombolSimpan.setOnAction(event -> aksiSimpan());
        tombolMuat.setOnAction(event -> aksiMuat());
        tombolLog.setOnAction(event -> {
            areaDetail.setText(bacaLogTeks());
            setStatus("Menampilkan log transaksi.");
        });
        tombolTambah.setOnAction(event -> aksiTambah());
        tombolFormFxml.setOnAction(event -> bukaFormFxml()); // Pertemuan 14

        // ActionEvent: pilihan ComboBox mengubah label form
        comboJenis.setOnAction(event -> {
            String jenis = comboJenis.getValue();
            if ("Baju".equals(jenis)) {
                labelDetail.setText("Jenis baju:");
            } else if ("Celana".equals(jenis)) {
                labelDetail.setText("Jenis celana:");
            } else {
                labelDetail.setText("Model dress:");
            }
        });

        // MouseEvent: double-click pada daftar produk
        listProduk.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Produk dipilih = listProduk.getSelectionModel()
                        .getSelectedItem();
                if (dipilih != null) {
                    areaDetail.setText(buatInfoTeks(dipilih));
                    setStatus("Detail produk: " + dipilih.getNamaProduk());
                }
            }
        });

        // KeyEvent: live search setiap tombol dilepas
        fieldCari.setOnKeyReleased(event -> {
            segarkanList(fieldCari.getText().trim());
            setStatus("Pencarian: \"" + fieldCari.getText().trim() + "\"");
        });

        // KeyEvent: shortcut ESC untuk mengosongkan pencarian
        fieldCari.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
                segarkanList("");
                setStatus("Pencarian direset.");
            }
        });

        return new Scene(root, 950, 700);
    }

    // =====================================================
    // EFEK HOVER (MouseEvent) UNTUK TOMBOL
    // =====================================================
    private void aturEfekHover(Button tombol) {
        tombol.setStyle(STYLE_TOMBOL);
        tombol.setOnMouseEntered(event -> tombol.setStyle(STYLE_TOMBOL_HOVER));
        tombol.setOnMouseExited(event -> tombol.setStyle(STYLE_TOMBOL));
    }

    // =====================================================
    // AKSI-AKSI YANG TERHUBUNG KE CLASS MODEL
    // =====================================================
    private void aksiTambah() {
        if (jumlahProduk >= daftarProduk.length) {
            setStatus("Data produk sudah penuh!");
            return;
        }

        String jenis = comboJenis.getValue();
        String kode = fieldKode.getText().trim();
        String nama = fieldNama.getText().trim();
        String ukuran = fieldUkuran.getText().trim();
        String detail = fieldDetail.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || ukuran.isEmpty()
                || detail.isEmpty()
                || fieldHarga.getText().trim().isEmpty()
                || fieldStok.getText().trim().isEmpty()) {
            setStatus("Semua kolom wajib diisi!");
            return;
        }

        double harga;
        int stok;
        try {
            harga = Double.parseDouble(fieldHarga.getText().trim());
            stok = Integer.parseInt(fieldStok.getText().trim());
        } catch (NumberFormatException e) {
            setStatus("Harga dan stok harus berupa angka!");
            return;
        }

        if (harga < 0 || stok < 0) {
            setStatus("Harga dan stok tidak boleh negatif!");
            return;
        }

        if ("Baju".equals(jenis)) {
            daftarProduk[jumlahProduk++] = new Baju(
                    kode, nama, harga, stok, ukuran, detail);
        } else if ("Celana".equals(jenis)) {
            daftarProduk[jumlahProduk++] = new Celana(
                    kode, nama, harga, stok, ukuran, detail);
        } else {
            daftarProduk[jumlahProduk++] = new Dress(
                    kode, nama, harga, stok, ukuran, detail);
        }

        ManajemenFile.catatLog("TAMBAH PRODUK - " + jenis + ": "
                + kode + " - " + nama);

        fieldKode.clear();
        fieldNama.clear();
        fieldHarga.clear();
        fieldStok.clear();
        fieldUkuran.clear();
        fieldDetail.clear();

        fieldCari.clear();
        segarkanList("");
        setStatus("Data " + jenis.toLowerCase() + " berhasil ditambahkan!");
    }

    private void aksiDiskon() {
        Produk p = listProduk.getSelectionModel().getSelectedItem();
        if (p == null) {
            setStatus("Pilih produk di daftar terlebih dahulu.");
            return;
        }

        // instanceof sebelum memakai interface
        if (p instanceof DapatDiskon) {
            double diskon = ((DapatDiskon) p).hitungDiskon();
            areaDetail.setText("--- INFORMASI DISKON ---\n"
                    + "Nama produk : " + p.getNamaProduk() + "\n"
                    + "Harga awal  : Rp" + p.getHarga() + "\n"
                    + "Diskon      : Rp" + diskon + "\n"
                    + "Harga akhir : Rp" + (p.getHarga() - diskon));
            ManajemenFile.catatLog("HITUNG DISKON - " + p.getNamaProduk()
                    + " (diskon Rp" + diskon + ")");
            setStatus("Diskon berhasil dihitung.");
        } else {
            areaDetail.setText("Produk ini tidak memiliki fitur diskon.");
            setStatus("Produk tidak mendukung diskon.");
        }
    }

    private void aksiPenukaran() {
        Produk p = listProduk.getSelectionModel().getSelectedItem();
        if (p == null) {
            setStatus("Pilih produk di daftar terlebih dahulu.");
            return;
        }

        if (p instanceof DapatDitukar) {
            ((DapatDitukar) p).prosesPenukaran();
            areaDetail.setText("Penukaran produk dapat diproses.\n"
                    + "Produk: " + p.getNamaProduk() + "\n"
                    + "Silakan ikuti ketentuan penukaran toko.");
            ManajemenFile.catatLog("PENUKARAN PRODUK - " + p.getNamaProduk());
            setStatus("Penukaran diproses.");
        } else {
            areaDetail.setText("Produk ini tidak memiliki fitur penukaran.");
            setStatus("Produk tidak mendukung penukaran.");
        }
    }

    private void aksiSimpan() {
        if (ManajemenFile.simpanDataKeFile(daftarProduk, jumlahProduk)) {
            ManajemenFile.catatLog("SIMPAN DATA - " + jumlahProduk
                    + " produk disimpan ke " + ManajemenFile.FILE_DATA);
            areaDetail.setText("Sukses menyimpan " + jumlahProduk
                    + " produk ke file " + ManajemenFile.FILE_DATA);
            setStatus("Data berhasil disimpan.");
        } else {
            setStatus("Gagal menyimpan data!");
        }
    }

    private void aksiMuat() {
        int dimuat = ManajemenFile.muatDataDariFile(daftarProduk);
        if (dimuat >= 0) {
            jumlahProduk = dimuat;
            ManajemenFile.catatLog("MUAT DATA - " + dimuat
                    + " produk dimuat dari " + ManajemenFile.FILE_DATA);
            fieldCari.clear();
            segarkanList("");
            areaDetail.setText("Sukses memuat " + dimuat
                    + " produk dari file " + ManajemenFile.FILE_DATA);
            setStatus("Data berhasil dimuat.");
        } else {
            setStatus("File data belum ada atau gagal dimuat.");
        }
    }

    private void prosesLogout() {
        ManajemenFile.catatLog("LOGOUT - petugas keluar dari dashboard");
        fieldUsername.clear();
        fieldPassword.clear();
        labelPesanLogin.setText("");
        tampilkanLogin();
    }

    // =====================================================
    // METODE BANTU
    // =====================================================
    private void segarkanList(String kataKunci) {
        ObservableList<Produk> item = FXCollections.observableArrayList();
        for (int i = 0; i < jumlahProduk; i++) {
            if (kataKunci.isEmpty() || daftarProduk[i].cariProduk(kataKunci)) {
                item.add(daftarProduk[i]);
            }
        }
        listProduk.setItems(item);
        labelJumlah.setText("Ditampilkan: " + item.size()
                + " dari " + jumlahProduk + " produk");
    }

    private void setStatus(String pesan) {
        labelStatus.setText(pesan);
    }

    // Menyusun detail produk sebagai teks (class model tidak diubah,
    // jadi jenis produk dikenali dengan instanceof)
    private String buatInfoTeks(Produk p) {
        String teks = "Kode Produk : " + p.getKodeProduk() + "\n"
                + "Nama Produk : " + p.getNamaProduk() + "\n"
                + "Harga       : Rp" + p.getHarga() + "\n"
                + "Stok        : " + p.getStok() + "\n";

        if (p instanceof Baju) {
            Baju b = (Baju) p;
            teks += "Jenis Produk: Baju\n"
                    + "Ukuran      : " + b.getUkuran() + "\n"
                    + "Jenis Baju  : " + b.getJenisBaju() + "\n";
        } else if (p instanceof Celana) {
            Celana c = (Celana) p;
            teks += "Jenis Produk: Celana\n"
                    + "Ukuran      : " + c.getUkuran() + "\n"
                    + "Jenis Celana: " + c.getJenisCelana() + "\n";
        } else if (p instanceof Dress) {
            Dress d = (Dress) p;
            teks += "Jenis Produk: Dress\n"
                    + "Ukuran      : " + d.getUkuran() + "\n"
                    + "Model Dress : " + d.getModelDress() + "\n";
        }
        return teks;
    }

    // Membaca log transaksi sebagai teks (File & Scanner)
    private String bacaLogTeks() {
        StringBuilder hasil = new StringBuilder();
        try {
            Scanner mesinBaca = new Scanner(new File(ManajemenFile.FILE_LOG));
            while (mesinBaca.hasNextLine()) {
                hasil.append(mesinBaca.nextLine()).append("\n");
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            return "Belum ada log transaksi.";
        }
        if (hasil.length() == 0) {
            return "Log masih kosong.";
        }
        return hasil.toString();
    }

    // Pertemuan 14: membuka formulir FXML (dibungkus error handling)
    private void bukaFormFxml() {
        try {
            java.net.URL lokasi = SmartFashionGUI.class
                    .getResource("FormProdukView.fxml");
            if (lokasi == null) {
                throw new IOException("File FormProdukView.fxml tidak ditemukan.");
            }

            FXMLLoader loader = new FXMLLoader(lokasi);
            Parent isi = loader.load();
            FormProdukController controller = loader.getController();

            Stage formStage = new Stage();
            formStage.setTitle("SmartFashion - Form Tambah Produk (FXML)");
            formStage.initOwner(stage);
            formStage.initModality(Modality.APPLICATION_MODAL);
            formStage.setScene(new Scene(isi, 540, 560));

            controller.setPenghubung(formStage,
                    kode -> kodeSudahAda(kode),
                    produk -> tambahDariForm(produk));
            formStage.showAndWait();

            fieldCari.clear();
            segarkanList("");
            setStatus("Form FXML ditutup. Total produk: " + jumlahProduk);

        } catch (IOException | RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(stage);
            alert.setTitle("Gagal Membuka Form");
            alert.setHeaderText(null);
            alert.setContentText("Formulir FXML tidak dapat dimuat: "
                    + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    private boolean kodeSudahAda(String kode) {
        for (int i = 0; i < jumlahProduk; i++) {
            if (daftarProduk[i].getKodeProduk().equalsIgnoreCase(kode)) {
                return true;
            }
        }
        return false;
    }

    private boolean tambahDariForm(Produk produk) {
        if (jumlahProduk >= daftarProduk.length) {
            return false;
        }
        daftarProduk[jumlahProduk++] = produk;
        return true;
    }

    private void muatAtauSiapkanData() {
        int hasilMuat = ManajemenFile.muatDataDariFile(daftarProduk);

        if (hasilMuat >= 0) {
            jumlahProduk = hasilMuat;
            ManajemenFile.catatLog("PROGRAM DIMULAI (GUI) - " + hasilMuat
                    + " produk dimuat dari file");
        } else {
            daftarProduk[jumlahProduk++] = new Baju(
                    "BJ001", "Kaos Oversize", 85000, 10, "L", "Kaos");
            daftarProduk[jumlahProduk++] = new Baju(
                    "BJ002", "Kemeja Linen", 150000, 8, "M", "Kemeja");
            daftarProduk[jumlahProduk++] = new Baju(
                    "BJ003", "Hoodie Basic", 180000, 6, "XL", "Hoodie");
            daftarProduk[jumlahProduk++] = new Celana(
                    "CL001", "Jeans Regular", 220000, 7, "32", "Jeans");
            daftarProduk[jumlahProduk++] = new Celana(
                    "CL002", "Cargo Pants", 195000, 5, "30", "Cargo");
            daftarProduk[jumlahProduk++] = new Dress(
                    "DR001", "Dress Floral", 275000, 6, "M", "Floral");

            ManajemenFile.catatLog("PROGRAM DIMULAI (GUI) - data awal ("
                    + jumlahProduk + " produk)");
        }
    }
}