package pbo;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import pbo.MahasiswaModel;

import java.util.LinkedList;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class PBOController {

    @FXML
    private ImageView profileImageView;

    @FXML
    private Button btnChooseFoto;

    @FXML
    private TextField txtNim;

    @FXML
    private TextField txtNama;

    @FXML
    private TextField txtJurusan;

    @FXML
    private TextField txtEmail;

    @FXML
    private Button btnTambah;

    @FXML
    private Button btnUpdate;

    @FXML
    private Button btnClear;

    @FXML
    private TextField txtSearch;

    @FXML
    private TableView<MahasiswaModel> tableMahasiswa;

    @FXML
    private TableColumn<MahasiswaModel, String> colNim;

    @FXML
    private TableColumn<MahasiswaModel, String> colNama;

    @FXML
    private TableColumn<MahasiswaModel, String> colJurusan;

    @FXML
    private TableColumn<MahasiswaModel, String> colEmail;

    @FXML
    private Button btnHapus;

    // custom list (memory cache)
    private LinkedList<MahasiswaModel> customList = new LinkedList<MahasiswaModel>();

    // observable list (gui binding)
    private final ObservableList<MahasiswaModel> observableList = FXCollections.observableArrayList();

    private File selectedFotoFile = null;
    private int selectedMahasiswaId = -1;

    @FXML
    public void initialize() {
        // Rounding the image view with circular clip
        Circle clip = new Circle(58, 58, 58);
        profileImageView.setClip(clip);

        // Bind table columns
        colNim.setCellValueFactory(cellData -> cellData.getValue().nimProperty());
        colNama.setCellValueFactory(cellData -> cellData.getValue().namaProperty());
        colJurusan.setCellValueFactory(cellData -> cellData.getValue().jurusanProperty());
        colEmail.setCellValueFactory(cellData -> cellData.getValue().emailProperty());

        tableMahasiswa.setItems(observableList);

        // Load data from SQLite
        loadDataFromDatabase();

        // Bind table selection listener
        tableMahasiswa.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                showMahasiswaDetails(newSelection);
            }
        });

        // Search text change listener
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            handleSearch(newVal);
        });

        // Set default profile image
        loadProfileImage(null);
    }

    private void loadDataFromDatabase() {
        customList = DatabaseHandler.getAllMahasiswa();
        syncObservableList();
    }

    private void syncObservableList() {
        observableList.clear();
        for (int i = 0; i < customList.size(); i++) {
            observableList.add(customList.get(i));
        }
    }

    private void showMahasiswaDetails(MahasiswaModel m) {
        selectedMahasiswaId = m.getId();
        txtNim.setText(m.getNim());
        txtNama.setText(m.getNama());
        txtJurusan.setText(m.getJurusan());
        txtEmail.setText(m.getEmail());
        loadProfileImage(m.getFotoPath());
        selectedFotoFile = null; // reset dynamic file selection since we loaded saved photo
    }

    private void loadProfileImage(String path) {
        if (path == null || path.trim().isEmpty()) {
            path = "src/database/default_avatar.png";
        }
        File file = new File(path);
        if (!file.exists()) {
            file = new File("src/database/default_avatar.png");
        }
        try {
            Image image = new Image(file.toURI().toString());
            profileImageView.setImage(image);
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar: " + e.getMessage());
        }
    }

    @FXML
    private void handleChooseFoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Foto Profile");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        Stage stage = (Stage) btnChooseFoto.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            selectedFotoFile = file;
            try {
                Image image = new Image(file.toURI().toString());
                profileImageView.setImage(image);
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat preview gambar.");
            }
        }
    }

    @FXML
    private void handleTambah() {
        String nim = txtNim.getText().trim();
        String nama = txtNama.getText().trim();
        String jurusan = txtJurusan.getText().trim();
        String email = txtEmail.getText().trim();

        if (validateInputs(nim, nama, jurusan, email, -1)) {
            String savedFotoPath = saveProfileImage(nim);
            try {
                // SQLite insert
                int id = DatabaseHandler.insertMahasiswa(nim, nama, jurusan, email, savedFotoPath);
                if (id != -1) {
                    // Memory linked list insert
                    customList.add(new MahasiswaModel(id, nim, nama, jurusan, email, savedFotoPath));
                    syncObservableList();
                    handleClear();
                    showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data mahasiswa berhasil ditambahkan.");
                }
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Database Error",
                        "Gagal menambahkan mahasiswa ke database: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedMahasiswaId == -1) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Silakan pilih data mahasiswa dari tabel terlebih dahulu.");
            return;
        }

        String nim = txtNim.getText().trim();
        String nama = txtNama.getText().trim();
        String jurusan = txtJurusan.getText().trim();
        String email = txtEmail.getText().trim();

        if (validateInputs(nim, nama, jurusan, email, selectedMahasiswaId)) {
            // Find existing model
            MahasiswaModel existingModel = findModelInCache(selectedMahasiswaId);
            String savedFotoPath = existingModel.getFotoPath();

            if (selectedFotoFile != null) {
                savedFotoPath = saveProfileImage(nim);
            }

            try {
                // SQLite update
                DatabaseHandler.updateMahasiswa(selectedMahasiswaId, nim, nama, jurusan, email, savedFotoPath);

                // Memory update
                existingModel.setNim(nim);
                existingModel.setNama(nama);
                existingModel.setJurusan(jurusan);
                existingModel.setEmail(email);
                existingModel.setFotoPath(savedFotoPath);

                syncObservableList();
                handleClear();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data mahasiswa berhasil diupdate.");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Database Error",
                        "Gagal mengupdate mahasiswa di database: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleHapus() {
        MahasiswaModel selected = tableMahasiswa.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Silakan pilih data mahasiswa dari tabel terlebih dahulu.");
            return;
        }

        try {
            // SQLite delete
            DatabaseHandler.deleteMahasiswa(selected.getId());

            // Memory linked list delete
            customList.remove(selected);

            syncObservableList();
            handleClear();
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data mahasiswa berhasil dihapus.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Gagal menghapus mahasiswa dari database: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        selectedMahasiswaId = -1;
        txtNim.clear();
        txtNama.clear();
        txtJurusan.clear();
        txtEmail.clear();
        selectedFotoFile = null;
        loadProfileImage(null);
        tableMahasiswa.getSelectionModel().clearSelection();
    }

    private void handleSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            syncObservableList();
            return;
        }
        String lowerQuery = query.toLowerCase().trim();
        observableList.clear();
        for (int i = 0; i < customList.size(); i++) {
            MahasiswaModel m = customList.get(i);
            if (m.getNama().toLowerCase().contains(lowerQuery) ||
                    m.getNim().toLowerCase().contains(lowerQuery) ||
                    m.getJurusan().toLowerCase().contains(lowerQuery)) {
                observableList.add(m);
            }
        }
    }

    private String saveProfileImage(String nim) {
        if (selectedFotoFile == null) {
            // If updating, return the existing path
            if (selectedMahasiswaId != -1) {
                MahasiswaModel existing = findModelInCache(selectedMahasiswaId);
                if (existing != null)
                    return existing.getFotoPath();
            }
            return "src/database/default_avatar.png";
        }

        // Create unique photo name inside src/database/images/
        String extension = "";
        String fileName = selectedFotoFile.getName();
        int i = fileName.lastIndexOf('.');
        if (i > 0) {
            extension = fileName.substring(i);
        }

        File destDir = new File("src/database/images");
        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        String savedName = nim + "_" + System.currentTimeMillis() + extension;
        File destFile = new File(destDir, savedName);

        try {
            Files.copy(selectedFotoFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return destFile.getPath();
        } catch (IOException e) {
            System.err.println("Gagal menyimpan file gambar: " + e.getMessage());
            return "src/database/default_avatar.png";
        }
    }

    private MahasiswaModel findModelInCache(int id) {
        for (int i = 0; i < customList.size(); i++) {
            MahasiswaModel m = customList.get(i);
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    private boolean validateInputs(String nim, String nama, String jurusan, String email, int excludeId) {
        if (nim.isEmpty() || nama.isEmpty() || jurusan.isEmpty() || email.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validasi Gagal", "Semua kolom form harus diisi!");
            return false;
        }

        // Check unique NIM
        for (int i = 0; i < customList.size(); i++) {
            MahasiswaModel m = customList.get(i);
            if (m.getId() != excludeId && m.getNim().equals(nim)) {
                showAlert(Alert.AlertType.ERROR, "Validasi Gagal", "NIM " + nim + " sudah terdaftar!");
                return false;
            }
        }

        // Simple Email regex
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showAlert(Alert.AlertType.ERROR, "Validasi Gagal", "Format email tidak valid!");
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
