package com.hotel.model;

public class Room {
    private final int roomNumber;
    private Guest guest; 
    private String roomType;
    private String location;
    private double price;

    public Room(int roomNumber, String roomType, String location, double price) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.location = location;
        this.price = price;
        this.guest = null;
    }

    public int getRoomNumber() { return roomNumber; }
    public Guest getGuest() { return guest; }
    public String getRoomType() { return roomType; }
    public String getLocation() { return location; } 
    public double getPrice() { return price; }

    public boolean isOccupied() { return guest != null; }
    
    public void setOccupied(boolean occupied) {
        if (!occupied) this.guest = null;
    }
    
    public void setGuest(Guest guest) { 
        this.guest = guest; 
    }

    public void checkIn(Guest guest) { this.guest = guest; }
    public void checkOut() { this.guest = null; }
}