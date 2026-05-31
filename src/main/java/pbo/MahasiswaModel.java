package pbo;

import javafx.beans.property.*;

public class MahasiswaModel {
    private final IntegerProperty id;
    private final StringProperty nim;
    private final StringProperty nama;
    private final StringProperty jurusan;
    private final StringProperty email;
    private final StringProperty fotoPath;

    public MahasiswaModel(int id, String nim, String nama, String jurusan, String email, String fotoPath) {
        this.id = new SimpleIntegerProperty(id);
        this.nim = new SimpleStringProperty(nim);
        this.nama = new SimpleStringProperty(nama);
        this.jurusan = new SimpleStringProperty(jurusan);
        this.email = new SimpleStringProperty(email);
        this.fotoPath = new SimpleStringProperty(fotoPath);
    }

    public int getId() {
        return id.get();
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public String getNim() {
        return nim.get();
    }

    public StringProperty nimProperty() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim.set(nim);
    }

    public String getNama() {
        return nama.get();
    }

    public StringProperty namaProperty() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama.set(nama);
    }

    public String getJurusan() {
        return jurusan.get();
    }

    public StringProperty jurusanProperty() {
        return jurusan;
    }

    public void setJurusan(String jurusan) {
        this.jurusan.set(jurusan);
    }

    public String getEmail() {
        return email.get();
    }

    public StringProperty emailProperty() {
        return email;
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    public String getFotoPath() {
        return fotoPath.get();
    }

    public StringProperty fotoPathProperty() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath.set(fotoPath);
    }
}
