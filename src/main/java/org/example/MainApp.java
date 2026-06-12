package org.example;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MainApp extends Application {

    // Menggunakan ObservableList (Versi canggih ArrayList untuk JavaFX)
    private ObservableList<Building> buildingList = FXCollections.observableArrayList();

    @Override
    public void start(Stage primaryStage) {
        // --- 1. HEADER (TOP) ---
        Label headerLabel = new Label("🏙️ Sistem Administrasi Smart City 2026");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        headerLabel.setTextFill(Color.WHITE);

        HBox headerBox = new HBox(headerLabel);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(15));
        headerBox.setStyle("-fx-background-color: #2c3e50; -fx-border-color: #1a252f; -fx-border-width: 0 0 4 0;");

        // --- 2. TABLE VIEW (CENTER/LEFT) ---
        TableView<Building> table = new TableView<>();
        table.setItems(buildingList);

        TableColumn<Building, String> nameCol = new TableColumn<>("Nama Gedung");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(120);

        TableColumn<Building, String> addressCol = new TableColumn<>("Alamat");
        addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        addressCol.setPrefWidth(150);

        TableColumn<Building, Integer> floorsCol = new TableColumn<>("Lantai");
        floorsCol.setCellValueFactory(new PropertyValueFactory<>("floors"));
        floorsCol.setPrefWidth(60);

        TableColumn<Building, BuildingStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<Building, String> typeCol = new TableColumn<>("Tipe (Detail)");
        // Logika custom untuk membaca nama Class (Hospital/Market) sesuai modul halaman 57
        typeCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getClass().getSimpleName())
        );
        typeCol.setPrefWidth(100);

        table.getColumns().addAll(nameCol, addressCol, floorsCol, statusCol, typeCol);
        VBox tableBox = new VBox(table);
        tableBox.setPadding(new Insets(10));
        tableBox.setHgrow(table, Priority.ALWAYS); // Tabel akan melebar otomatis

        // --- 3. FORM INPUT (RIGHT) ---
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(15);
        formGrid.setPadding(new Insets(20));
        formGrid.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 5;");

        // Komponen Form
        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("Hospital", "Market"));
        typeCombo.setValue("Hospital");

        TextField nameField = new TextField();
        nameField.setPromptText("Masukkan nama...");

        TextField addressField = new TextField();
        addressField.setPromptText("Masukkan alamat...");

        TextField floorField = new TextField();
        floorField.setPromptText("Angka lantai...");

        ComboBox<BuildingStatus> statusCombo = new ComboBox<>(FXCollections.observableArrayList(BuildingStatus.values()));
        statusCombo.setValue(BuildingStatus.CONSTRUCTION);

        // Input Dinamis
        Label dynamicLabel = new Label("Jumlah Kasur:");
        TextField dynamicField = new TextField();
        dynamicField.setPromptText("Total kasur...");

        // Event Handler saat tipe bangunan diganti (Dinamis Form)
        typeCombo.setOnAction(e -> {
            if (typeCombo.getValue().equals("Hospital")) {
                dynamicLabel.setText("Jumlah Kasur:");
                dynamicField.setPromptText("Total kasur...");
            } else {
                dynamicLabel.setText("Pemasukan (Rp):");
                dynamicField.setPromptText("Total pendapatan...");
            }
        });

        // Menyusun Form ke dalam Grid
        formGrid.add(new Label("Tipe Bangunan:"), 0, 0); formGrid.add(typeCombo, 1, 0);
        formGrid.add(new Label("Nama:"), 0, 1); formGrid.add(nameField, 1, 1);
        formGrid.add(new Label("Alamat:"), 0, 2); formGrid.add(addressField, 1, 2);
        formGrid.add(new Label("Lantai:"), 0, 3); formGrid.add(floorField, 1, 3);
        formGrid.add(new Label("Status:"), 0, 4); formGrid.add(statusCombo, 1, 4);
        formGrid.add(dynamicLabel, 0, 5); formGrid.add(dynamicField, 1, 5);

        // Tombol Aksi
        Button btnAdd = new Button("➕ Tambah Data");
        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnDelete = new Button("🗑️ Hapus Terpilih");
        btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");

        HBox buttonBox = new HBox(10, btnAdd, btnDelete);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        formGrid.add(buttonBox, 0, 6, 2, 1);

        // --- 4. EVENT HANDLING LOGIC ---
        // Aksi Tambah Data
        btnAdd.setOnAction(e -> {
            try {
                String name = nameField.getText();
                String address = addressField.getText();
                int floors = Integer.parseInt(floorField.getText());
                BuildingStatus status = statusCombo.getValue();
                String type = typeCombo.getValue();

                // Pengecekan Duplikat Nama (Diadaptasi dari Modul 5)
                for (Building b : buildingList) {
                    if (b.getName().equalsIgnoreCase(name)) {
                        throw new InvalidDataException("Gedung dengan nama '" + name + "' sudah terdaftar!");
                    }
                }

                if (type.equals("Hospital")) {
                    int beds = Integer.parseInt(dynamicField.getText());
                    buildingList.add(new Hospital(name, address, floors, status, beds));
                } else {
                    double revenue = Double.parseDouble(dynamicField.getText());
                    buildingList.add(new Market(name, address, floors, status, revenue));
                }

                // Reset Form jika sukses
                nameField.clear(); addressField.clear(); floorField.clear(); dynamicField.clear();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data bangunan berhasil ditambahkan!");

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Lantai, Kasur, atau Pemasukan wajib diisi angka!");
            } catch (InvalidDataException ex) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", ex.getMessage());
            }
        });

        // Aksi Hapus Data
        btnDelete.setOnAction(e -> {
            Building selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                buildingList.remove(selected);
            } else {
                showAlert(Alert.AlertType.WARNING, "Hapus Error", "Silakan klik data di tabel terlebih dahulu!");
            }
        });

        // --- 5. MERAKIT BORDERPANE ---
        BorderPane mainLayout = new BorderPane();
        mainLayout.setTop(headerBox);
        mainLayout.setCenter(tableBox);
        mainLayout.setRight(formGrid);

        Scene scene = new Scene(mainLayout, 900, 500);
        primaryStage.setTitle("Smart City Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Method pembantu untuk menampilkan Popup Alert dengan mudah
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}