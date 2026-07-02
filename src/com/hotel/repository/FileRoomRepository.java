package com.hotel.repository;

import com.hotel.model.Guest;
import com.hotel.model.Room;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FileRoomRepository {

    private final List<Room> allRooms = new ArrayList<>();

    public FileRoomRepository() {
        loadDataFromDB();
    }

    public List<Room> getAllRooms() {
        return this.allRooms;
    }

    public void updateRoom(Room room) {
        try {
            save(this.allRooms);
            System.out.println("Database berhasil disinkronkan untuk seluruh kamar.");
        } catch (SQLException e) {
            System.out.println("Gagal mengupdate kamar ke database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void loadDataFromDB() {
        String query = "SELECT room_number, guest_name FROM rooms ORDER BY room_number ASC";
        this.allRooms.clear(); 

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int roomNum = rs.getInt("room_number");
                String guestName = rs.getString("guest_name");

                Room room = new Room(roomNum, "Standard", "1st Floor", 500000);
                
                if (guestName != null && !guestName.trim().isEmpty()) {
                    room.checkIn(new Guest(guestName));
                }

                this.allRooms.add(room);
            }
            System.out.println("Berhasil memuat data kamar! Total kamar: " + this.allRooms.size());
        } catch (SQLException e) {
            System.out.println("Gagal memuat data kamar: " + e.getMessage());
        }
    }

    public void save(List<Room> rooms) throws SQLException {
        String query = "UPDATE rooms SET guest_name = ? WHERE room_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            for (Room room : rooms) {
                if (room.isOccupied() && room.getGuest() != null) {
                    stmt.setString(1, room.getGuest().getName());
                } else {
                    stmt.setNull(1, Types.VARCHAR);
                }
                stmt.setInt(2, room.getRoomNumber());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    public void load(List<Room> rooms) throws SQLException {
        String query = "SELECT room_number, guest_name FROM rooms ORDER BY room_number ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int roomNum = rs.getInt("room_number");
                String guestName = rs.getString("guest_name");
                
                for (Room room : rooms) {
                    if (room.getRoomNumber() == roomNum) {
                        if (guestName == null || guestName.trim().isEmpty()) {
                            room.checkOut();
                        } else {
                            room.checkIn(new Guest(guestName));
                        }
                        break;
                    }
                }
            }
        }
    }
}