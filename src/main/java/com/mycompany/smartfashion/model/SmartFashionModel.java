package com.mycompany.smartfashion.model;

import com.mycompany.smartfashion.Baju;
import com.mycompany.smartfashion.Celana;
import com.mycompany.smartfashion.DapatDiskon;
import com.mycompany.smartfashion.DapatDitukar;
import com.mycompany.smartfashion.Dress;
import com.mycompany.smartfashion.Produk;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class SmartFashionModel {

    private static final int KAPASITAS_DEFAULT = 20;

    private static final DateTimeFormatter FORMAT_WAKTU
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<Produk> daftarProduk = new ArrayList<>();

    private final String fileData;
    private final String fileLog;
    private final int kapasitas;

    public SmartFashionModel() {
        this("data_produk.dat", "log_transaksi.txt",
                KAPASITAS_DEFAULT);
    }

    public SmartFashionModel(
            String fileData,
            String fileLog,
            int kapasitas) {

        this.fileData = Objects.requireNonNull(fileData);
        this.fileLog = Objects.requireNonNull(fileLog);

        if (kapasitas < 1) {
            throw new IllegalArgumentException(
                    "Kapasitas harus lebih dari nol."
            );
        }

        this.kapasitas = kapasitas;
    }

    // Mengambil daftar produk secara read-only.
    public List<Produk> getDaftarProduk() {
        return Collections.unmodifiableList(
                new ArrayList<>(daftarProduk)
        );
    }

    public int getJumlahProduk() {
        return daftarProduk.size();
    }

    // Menambahkan produk dengan validasi.
    public void tambahProduk(Produk produk) {

        Objects.requireNonNull(
                produk, "Produk tidak boleh kosong."
        );

        if (daftarProduk.size() >= kapasitas) {
            throw new IllegalStateException(
                    "Kapasitas produk sudah penuh."
            );
        }

        if (produk.getKodeProduk() == null
                || produk.getKodeProduk().isBlank()
                || produk.getNamaProduk() == null
                || produk.getNamaProduk().isBlank()) {

            throw new IllegalArgumentException(
                    "Kode dan nama produk wajib diisi."
            );
        }

        if (produk.getHarga() < 0 || produk.getStok() < 0) {
            throw new IllegalArgumentException(
                    "Harga dan stok tidak boleh negatif."
            );
        }

        if (cariBerdasarkanKode(produk.getKodeProduk()) != null) {
            throw new IllegalArgumentException(
                    "Kode produk sudah terdaftar."
            );
        }

        daftarProduk.add(produk);

        catatLog(
                "TAMBAH PRODUK - "
                + produk.getKodeProduk()
                + " - "
                + produk.getNamaProduk()
        );
    }

    // Menghapus produk berdasarkan kode.
    public void hapusProduk(String kode) {

        boolean dihapus = daftarProduk.removeIf(
                p -> p.getKodeProduk().equalsIgnoreCase(kode)
        );

        if (!dihapus) {
            throw new IllegalArgumentException(
                    "Produk tidak ditemukan."
            );
        }

        catatLog("HAPUS PRODUK - " + kode);
    }

    // Mencari produk berdasarkan kode atau nama.
    public List<Produk> cariProduk(String kataKunci) {

        String kata = kataKunci == null
                ? ""
                : kataKunci.trim().toLowerCase(Locale.ROOT);

        List<Produk> hasil = new ArrayList<>();

        for (Produk produk : daftarProduk) {

            if (kata.isEmpty()
                    || produk.cariProduk(kata)
                    || produk.getKodeProduk()
                            .toLowerCase(Locale.ROOT)
                            .contains(kata)) {

                hasil.add(produk);
            }
        }

        return Collections.unmodifiableList(hasil);
    }

    public Produk cariBerdasarkanKode(String kode) {

        for (Produk produk : daftarProduk) {

            if (produk.getKodeProduk()
                    .equalsIgnoreCase(kode)) {

                return produk;
            }
        }

        return null;
    }

    // Menampilkan detail produk.
    public String detailProduk(Produk produk) {

        StringBuilder teks = new StringBuilder();

        teks.append("Kode Produk : ")
                .append(produk.getKodeProduk()).append('\n');

        teks.append("Nama Produk : ")
                .append(produk.getNamaProduk()).append('\n');

        teks.append("Harga       : Rp")
                .append(produk.getHarga()).append('\n');

        teks.append("Stok        : ")
                .append(produk.getStok()).append('\n');

        if (produk instanceof Baju) {

            Baju baju = (Baju) produk;

            teks.append("Jenis       : Baju\n");
            teks.append("Ukuran      : ")
                    .append(baju.getUkuran()).append('\n');
            teks.append("Jenis Baju  : ")
                    .append(baju.getJenisBaju());

        } else if (produk instanceof Celana) {

            Celana celana = (Celana) produk;

            teks.append("Jenis       : Celana\n");
            teks.append("Ukuran      : ")
                    .append(celana.getUkuran()).append('\n');
            teks.append("Jenis Celana: ")
                    .append(celana.getJenisCelana());

        } else if (produk instanceof Dress) {

            Dress dress = (Dress) produk;

            teks.append("Jenis       : Dress\n");
            teks.append("Ukuran      : ")
                    .append(dress.getUkuran()).append('\n');
            teks.append("Model Dress : ")
                    .append(dress.getModelDress());
        }

        return teks.toString();
    }

    // Menghitung diskon melalui interface.
    public String hitungDiskon(Produk produk) {

        if (!(produk instanceof DapatDiskon)) {
            return "Produk ini tidak memiliki fitur diskon.";
        }

        DapatDiskon diskon = (DapatDiskon) produk;

        double nilaiDiskon = diskon.hitungDiskon();
        double hargaAkhir = produk.getHarga() - nilaiDiskon;

        catatLog(
                "HITUNG DISKON - " + produk.getNamaProduk()
        );

        return "Nama produk : " + produk.getNamaProduk()
                + "\nHarga awal  : Rp" + produk.getHarga()
                + "\nDiskon      : Rp" + nilaiDiskon
                + "\nHarga akhir : Rp" + hargaAkhir;
    }

    // Memproses penukaran melalui interface.
    public String prosesPenukaran(Produk produk) {

        if (!(produk instanceof DapatDitukar)) {
            return "Produk ini tidak memiliki fitur penukaran.";
        }

        catatLog(
                "PENUKARAN PRODUK - " + produk.getNamaProduk()
        );

        return "Penukaran produk dapat diproses."
                + "\nProduk: " + produk.getNamaProduk()
                + "\nSilakan ikuti ketentuan penukaran toko.";
    }

    // Menyimpan data menggunakan Object Serialization.
    public void simpanData() throws IOException {

        try (ObjectOutputStream out
                = new ObjectOutputStream(
                        new FileOutputStream(fileData))) {

            out.writeObject(new ArrayList<>(daftarProduk));
        }

        catatLog(
                "SIMPAN DATA - "
                + daftarProduk.size()
                + " produk"
        );
    }

    // Memuat data dari file.
    public void muatData()
            throws IOException, ClassNotFoundException {

        File file = new File(fileData);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in
                = new ObjectInputStream(
                        new FileInputStream(file))) {

            Object data = in.readObject();

            if (!(data instanceof List<?>)) {
                throw new IOException(
                        "Format file data produk tidak dikenali."
                );
            }

            List<?> list = (List<?>) data;
            List<Produk> hasil = new ArrayList<>();

            for (Object item : list) {

                if (!(item instanceof Produk)) {
                    throw new IOException(
                            "File berisi objek yang bukan Produk."
                    );
                }

                hasil.add((Produk) item);
            }

            if (hasil.size() > kapasitas) {
                throw new IOException(
                        "Jumlah produk melebihi kapasitas."
                );
            }

            daftarProduk.clear();
            daftarProduk.addAll(hasil);

            Produk.setTotalProduk(hasil.size());
        }
    }

    // Membaca log transaksi.
    public String bacaLog() throws IOException {

        File file = new File(fileLog);

        if (!file.exists()) {
            return "Belum ada log transaksi.";
        }

        return java.nio.file.Files.readString(
                file.toPath()
        );
    }

    // Mencatat aktivitas ke file teks.
    private void catatLog(String aktivitas) {

        String waktu = LocalDateTime.now()
                .format(FORMAT_WAKTU);

        try (BufferedWriter writer
                = new BufferedWriter(
                        new FileWriter(fileLog, true))) {

            writer.write(
                    "[" + waktu + "] " + aktivitas
            );

            writer.newLine();

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Gagal mencatat log transaksi.", e
            );
        }
    }
}
