package com.mycompany.smartfashion;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class ManajemenFile {

    public static final String FILE_LOG = "log_transaksi.txt";
    public static final String FILE_DATA = "data_produk.dat";

    // FILE I/O TEKS: MENULIS LOG (FileWriter mode append)
    public static void catatLog(String aktivitas) {
        try {
            // true = mode append, log lama tidak dihapus
            FileWriter pipaTulis = new FileWriter(FILE_LOG, true);

            String waktu = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            pipaTulis.write("[" + waktu + "] " + aktivitas + "\n");

            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Gagal menulis log: " + e.getMessage());
        }
    }

    // FILE I/O TEKS: MEMBACA LOG (File & Scanner)
    public static void bacaLogTransaksi() {
        try {
            File fileLog = new File(FILE_LOG);
            Scanner mesinBaca = new Scanner(fileLog);

            System.out.println("\n--- LOG TRANSAKSI SMARTFASHION ---");

            boolean adaIsi = false;
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
                adaIsi = true;
            }
            mesinBaca.close();

            if (!adaIsi) {
                System.out.println("Log masih kosong.");
            }
            System.out.println("----------------------------------");

        } catch (FileNotFoundException e) {
            System.out.println("Belum ada log transaksi (file "
                    + FILE_LOG + " belum dibuat).");
        }
    }

    // SERIALIZATION: SIMPAN DATA PRODUK KE FILE BINER (.dat)
    public static boolean simpanDataKeFile(Produk[] daftarProduk,
            int jumlahProduk) {
        ArrayList<Produk> kumpulan = new ArrayList<>();
        for (int i = 0; i < jumlahProduk; i++) {
            kumpulan.add(daftarProduk[i]);
        }

        try {
            FileOutputStream fileKeluar = new FileOutputStream(FILE_DATA);
            ObjectOutputStream mesinPembeku
                    = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(kumpulan);
            mesinPembeku.close();

            System.out.println("Sukses menyimpan " + kumpulan.size()
                    + " produk ke file " + FILE_DATA);
            return true;

        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
            return false;
        }
    }

    // DESERIALIZATION: MUAT DATA PRODUK DARI FILE BINER (.dat)
    // Mengembalikan jumlah produk yang dimuat, atau -1 jika gagal
    @SuppressWarnings("unchecked")
    public static int muatDataDariFile(Produk[] daftarProduk) {
        File fileData = new File(FILE_DATA);

        if (!fileData.exists()) {
            System.out.println("File " + FILE_DATA
                    + " belum ada, tidak ada data yang dimuat.");
            return -1;
        }

        try {
            FileInputStream fileMasuk = new FileInputStream(fileData);
            ObjectInputStream mesinPembangkit
                    = new ObjectInputStream(fileMasuk);

            ArrayList<Produk> kumpulan
                    = (ArrayList<Produk>) mesinPembangkit.readObject();
            mesinPembangkit.close();

            Arrays.fill(daftarProduk, null);
            int jumlah = Math.min(kumpulan.size(), daftarProduk.length);
            for (int i = 0; i < jumlah; i++) {
                daftarProduk[i] = kumpulan.get(i);
            }

            // Field static tidak ikut diserialisasi, sinkronkan manual
            Produk.setTotalProduk(jumlah);

            System.out.println("Sukses memuat " + jumlah
                    + " produk dari file " + FILE_DATA);
            return jumlah;

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Gagal memuat data: " + e.getMessage());
            return -1;
        }
    }
}
