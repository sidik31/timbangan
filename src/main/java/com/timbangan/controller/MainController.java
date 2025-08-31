package com.timbangan.ui;

import com.timbangan.serial.SerialReader;
import com.timbangan.db.DatabaseHelper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.application.Platform;

import java.util.List;

public class MainController {

    @FXML
    private ComboBox<String> txtNamaBarang;  // ComboBox untuk nama barang

    @FXML
    private Label lblBerat;

    private SerialReader reader;

    public MainController() {
        // default COM4 (ubah sesuai port timbanganmu)
        reader = new SerialReader("COM4");
    }

    @FXML
    private void initialize() {
        // isi combobox dengan nama barang dari database
        
        List<String> items = DatabaseHelper.loadNamaBarang();
        if (items != null && !items.isEmpty()) {
            txtNamaBarang.getItems().addAll(items);
            txtNamaBarang.getSelectionModel().selectFirst(); // pilih default item pertama
        }

        // auto update berat tiap 1 detik
        Thread t = new Thread(() -> {
            while (true) {
                String weight = reader.readWeight();
                if (weight != null && !weight.isEmpty()) {
                    Platform.runLater(() -> lblBerat.setText(weight + " kg"));
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }

    @FXML
    private void handleNext() {
        lblBerat.setText("0.00 kg");
    }

    @FXML
    private void handleSave() {
        String nama = txtNamaBarang.getValue();
        if (nama == null || nama.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Silakan pilih nama barang").showAndWait();
            return;
        }

        String beratText = lblBerat.getText().replace(" kg", "").trim();
        try {
            double berat = Double.parseDouble(beratText);
            DatabaseHelper.saveTimbangan(nama, berat);
            new Alert(Alert.AlertType.INFORMATION, "Data berhasil disimpan").showAndWait();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Berat tidak valid").showAndWait();
        }
    }

    @FXML
    private void handleView() {
        String nama = txtNamaBarang.getValue();
        if (nama == null || nama.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Silakan pilih nama barang").showAndWait();
            return;
        }

        // contoh load semua data tahun 2025
        var data = DatabaseHelper.loadData(nama, "2025-01-01", "2025-12-31");
        if (data == null || data.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "Tidak ada data timbangan.").showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, String.join("\n", data));
            alert.setHeaderText("Data Timbangan");
            alert.showAndWait();
        }
    }
}
