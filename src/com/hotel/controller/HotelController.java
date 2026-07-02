package com.hotel.controller;

import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.model.Transaction;
import com.hotel.repository.FileRoomRepository;
import com.hotel.repository.TransactionRepository;
import java.util.*;

public class HotelController {
    private final FileRoomRepository roomRepo;
    private final TransactionRepository transRepo;
    private final List<Guest> currentGuests;

    public HotelController(FileRoomRepository roomRepo, TransactionRepository transRepo) {
        this.roomRepo = roomRepo;
        this.transRepo = transRepo; 
        this.currentGuests = new ArrayList<>();
    }

    public List<Room> getAllRooms() { 
        return roomRepo.getAllRooms(); 
    }
    
    public int getRoomCount() { 
        if (roomRepo.getAllRooms() == null) return 0;
        return roomRepo.getAllRooms().size(); 
    }

    public List<Room> selectRoom(String roomType, String preferredLocation) {
        List<Room> filteredRooms = new ArrayList<>();
        for (Room r : roomRepo.getAllRooms()) { 
            if (r.getRoomType().equalsIgnoreCase(roomType) && r.getLocation().equalsIgnoreCase(preferredLocation)) {
                filteredRooms.add(r);
            }
        }
        return filteredRooms;
    }

    public boolean checkInGuest(Guest guest, int roomNumber) {
        for (Room r : roomRepo.getAllRooms()) {
            if (r.getRoomNumber() == roomNumber && !r.isOccupied()) {
                r.setOccupied(true);
                r.setGuest(guest); 
                roomRepo.updateRoom(r); 
                currentGuests.add(guest);
                return true;
            }
        }
        return false;
    }

    public Transaction processTransaction(Guest guest, Room room, int days) {
        Transaction trans = new Transaction();
        
        trans.setGuestId(guest.getName()); 
        trans.setRoomNumber(String.valueOf(room.getRoomNumber()));
        
        double roomPrice = room.getPrice(); 
        trans.calculateTotal(days, roomPrice);
        
        if (transRepo != null) {
            transRepo.saveTransaction(trans);
        }
        
        return trans;
    }

    public boolean checkOutGuest(String roomNumber) {
        try {
            int rNum = Integer.parseInt(roomNumber);
            for (Room r : roomRepo.getAllRooms()) {
                if (r.getRoomNumber() == rNum && r.isOccupied()) {
                    r.setOccupied(false);
                    r.setGuest(null);
                    roomRepo.updateRoom(r); 
                    return true;
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Nomor kamar tidak valid: " + roomNumber);
        }
        return false;
    }
}