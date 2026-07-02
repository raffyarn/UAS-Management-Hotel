package com.hotel.model;

public class Guest {
    private String name;

    public Guest() {
    }

    public Guest(String name) {
        this.name = name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() { 
        return name; 
    }
    
    public String getDisplayName() { 
        return "Mr. " + name; 
    }
}