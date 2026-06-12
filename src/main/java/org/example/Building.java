package org.example;

public abstract class Building {
    protected String name;
    protected String address;
    protected int floors;
    protected BuildingStatus status;

    public Building(String name, String address, int floors, BuildingStatus status) throws InvalidDataException {
        if (name == null || name.trim().isEmpty()) throw new InvalidDataException("Nama bangunan tidak boleh kosong!");
        if (floors <= 0) throw new InvalidDataException("Jumlah lantai harus lebih dari 0!");

        this.name = name;
        this.address = address;
        this.floors = floors;
        this.status = status;
    }

    // Getter wajib ada agar PropertyValueFactory JavaFX bisa membaca data untuk tabel
    public String getName() { return name; }
    public String getAddress() { return address; }
    public int getFloors() { return floors; }
    public BuildingStatus getStatus() { return status; }
}