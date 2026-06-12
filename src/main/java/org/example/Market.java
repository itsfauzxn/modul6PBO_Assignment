package org.example;

public class Market extends Building {
    private double revenue;

    public Market(String name, String address, int floors, BuildingStatus status, double revenue) throws InvalidDataException {
        super(name, address, floors, status);
        this.revenue = revenue;
    }
    public double getRevenue() { return revenue; }
}