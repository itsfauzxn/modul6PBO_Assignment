package org.example;

public class Hospital extends Building {
    private int beds;

    public Hospital(String name, String address, int floors, BuildingStatus status, int beds) throws InvalidDataException {
        super(name, address, floors, status);
        this.beds = beds;
    }
    public int getBeds() { return beds; }
}