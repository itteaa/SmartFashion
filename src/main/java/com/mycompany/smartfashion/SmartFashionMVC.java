
package com.mycompany.smartfashion;

import com.mycompany.smartfashion.controller.SmartFashionController;
import com.mycompany.smartfashion.model.SmartFashionModel;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SmartFashionMVC extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        SmartFashionModel model = new SmartFashionModel();

        try {
            model.muatData();
        } catch (ClassNotFoundException e) {
            throw new IOException("Data produk tidak dapat dibaca.", e);
        }

        // Data contoh hanya ditambahkan jika file masih kosong.
        if (model.getJumlahProduk() == 0) {
            model.tambahProduk(
                new Baju("BJ001", "Kaos Oversize", 85000, 10, "L", "Kaos")
            );
            model.tambahProduk(
                new Baju("BJ002", "Kemeja Linen", 150000, 8, "M", "Kemeja")
            );
            model.tambahProduk(
                new Baju("BJ003", "Hoodie Basic", 180000, 6, "XL", "Hoodie")
            );
            model.tambahProduk(
                new Celana("CL001", "Jeans Regular", 220000, 7, "32", "Jeans")
            );
            model.tambahProduk(
                new Celana("CL002", "Cargo Pants", 195000, 5, "30", "Cargo")
            );
            model.tambahProduk(
                new Dress("DR001", "Dress Floral", 275000, 6, "M", "Floral")
            );
        }

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource(
                "/com/mycompany/smartfashion/view/SmartFashionView.fxml"
            )
        );

        Parent root = loader.load();

        SmartFashionController controller = loader.getController();
        controller.setModel(model);

        stage.setTitle("SmartFashion - MVC Pertemuan 15");
        stage.setScene(new Scene(root, 1050, 720));
        stage.setMinWidth(900);
        stage.setMinHeight(620);

        stage.setOnCloseRequest(event -> {
            try {
                model.simpanData();
            } catch (IOException e) {
                event.consume();
                e.printStackTrace();
            }
        });

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
