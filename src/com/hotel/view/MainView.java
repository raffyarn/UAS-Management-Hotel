package com.hotel.view;

import com.hotel.model.Room;
import com.hotel.repository.FileRoomRepository;
import com.hotel.controller.HotelController;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainView extends JFrame {
    static final Color PRIMARY = new Color(30, 41, 59);
    static final Color ACCENT = new Color(231, 111, 81);
    static final Color BG = new Color(244, 241, 232);
    static final Color CARD_BG = Color.WHITE;
    static final Color OCCUPIED = new Color(231, 111, 81);
    static final Color EMPTY = new Color(96, 166, 145);
    static final Color TEXT_DARK = new Color(38, 42, 51);
    static final Color TEXT_LIGHT = new Color(248, 248, 248);

    private final HotelController hotelController;
    private final FileRoomRepository repository;

    private JPanel roomsPanel;
    private JLabel statusLabel;
    private JPanel[] roomCards;
    private JLabel[] roomTitleLabels;
    private JLabel[] roomNameLabels;

    public MainView() {
        this.repository = new FileRoomRepository();

        com.hotel.repository.TransactionRepository transRepo = new com.hotel.repository.TransactionRepository() {
            @Override
            public void saveTransaction(com.hotel.model.Transaction trans) {
                System.out.println("Transaksi berhasil disimpan via View: " + trans.getTransactionId());
            }

            @Override
            public java.util.List<com.hotel.model.Transaction> getTransactionHistory() {
                return new java.util.ArrayList<>();
            }
        }; 
        
        this.hotelController = new HotelController(this.repository, transRepo);
        
        int roomCount = hotelController.getRoomCount();
        this.roomCards = new JPanel[roomCount];
        this.roomTitleLabels = new JLabel[roomCount];
        this.roomNameLabels = new JLabel[roomCount];

        buildUI();
        refreshRoomsView();
    }

    private void buildUI() {
        setTitle("Hotel Management System (OOP Version)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 660);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        JLabel title = new JLabel("Hotel Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_LIGHT);

        JLabel subtitle = new JLabel(hotelController.getRoomCount() + " rooms  •  managed via Clean OOP");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(200, 205, 215));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        header.add(titleBox, BorderLayout.WEST);
        return header;
    }

    private JComponent buildCenter() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        roomsPanel = new JPanel(new GridLayout(2, 5, 16, 16));
        roomsPanel.setBackground(BG);

        for (int i = 0; i < hotelController.getRoomCount(); i++) {
            roomCards[i] = createRoomCard(i);
            roomsPanel.add(roomCards[i]);
        }

        JScrollPane scroll = new JScrollPane(roomsPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        center.add(scroll, BorderLayout.CENTER);
        center.add(buildActionBar(), BorderLayout.SOUTH);
        return center;
    }

    private JPanel createRoomCard(int index) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(225, 222, 214), 1, true),
                BorderFactory.createEmptyBorder(16, 14, 16, 14)));

        // Mengambil nomor kamar asli dari list kamar controller
        int actualRoomNumber = hotelController.getAllRooms().get(index).getRoomNumber();

        JLabel roomTag = new JLabel("ROOM " + actualRoomNumber);
        roomTag.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roomTag.setForeground(new Color(150, 150, 150));

        JLabel statusDot = new JLabel("●  Empty");
        statusDot.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusDot.setForeground(EMPTY);
        statusDot.setBorder(BorderFactory.createEmptyBorder(8, 0, 6, 0));

        JLabel nameLabel = new JLabel(" ");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(TEXT_DARK);

        roomTitleLabels[index] = statusDot;
        roomNameLabels[index] = nameLabel;

        card.add(roomTag);
        card.add(statusDot);
        card.add(nameLabel);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 16));
        bar.setBackground(BG);

        bar.add(makeButton("Add Customer", ACCENT, e -> handleAddCustomer()));
        bar.add(makeButton("Delete Customer", PRIMARY, e -> handleDeleteCustomer()));
        bar.add(makeButton("Process Payment", new Color(231, 111, 81), e -> handleProcessPayment()));
        bar.add(makeButton("Find Customer", PRIMARY, e -> handleFindRoom()));
        bar.add(makeButton("Sort A-Z", PRIMARY, e -> handleAlphabeticalOrder()));

        return bar;
    }

    private JButton makeButton(String text, Color bg, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);

        Color hover = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(234, 230, 220));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        statusLabel = new JLabel("Ready.");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(110, 110, 110));
        footer.add(statusLabel, BorderLayout.WEST);

        return footer;
    }

    private void refreshRoomsView() {
        List<Room> rooms = hotelController.getAllRooms();
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            if (room.isOccupied()) {
                roomTitleLabels[i].setText("●  Occupied");
                roomTitleLabels[i].setForeground(OCCUPIED);
                roomNameLabels[i].setText(room.getGuest() != null ? room.getGuest().getName() : "Unknown");
                roomCards[i].setBackground(new Color(253, 241, 235));
            } else {
                roomTitleLabels[i].setText("●  Empty");
                roomTitleLabels[i].setForeground(EMPTY);
                roomNameLabels[i].setText(" ");
                roomCards[i].setBackground(CARD_BG);
            }
        }
        roomsPanel.repaint();
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private void handleAddCustomer() {
        JComboBox<String> roomBox = new JComboBox<>();
        for (Room r : hotelController.getAllRooms()) {
            if (!r.isOccupied()) roomBox.addItem("Room " + r.getRoomNumber());
        }

        if (roomBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "All rooms are currently occupied.", "No Empty Rooms", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField nameField = new JTextField();
        Object[] message = {"Select a room:", roomBox, "Customer name:", nameField};

        int result = JOptionPane.showConfirmDialog(this, message, "Add Customer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer name cannot be empty.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String selected = (String) roomBox.getSelectedItem();
            int roomNum = Integer.parseInt(selected.replace("Room ", ""));
            
            com.hotel.model.Guest newGuest = new com.hotel.model.Guest();
            newGuest.setName(name);

            boolean success = hotelController.checkInGuest(newGuest, roomNum);
            if (success) {
                refreshRoomsView();
                setStatus("Added Mr/Ms. " + name + " to Room " + roomNum + ".");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal melakukan check-in.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDeleteCustomer() {
        List<Room> rooms = hotelController.getAllRooms();
        java.util.List<String> occupiedOptions = new java.util.ArrayList<>();
        
        for (Room r : rooms) {
            if (r.isOccupied()) occupiedOptions.add("Room " + r.getRoomNumber() + " — " + r.getGuest().getName());
        }

        if (occupiedOptions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no occupied rooms to vacate.", "No Occupied Rooms", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String choice = (String) JOptionPane.showInputDialog(this, "Select a room to vacate:",
                "Delete Customer", JOptionPane.PLAIN_MESSAGE, null, occupiedOptions.toArray(), occupiedOptions.get(0));

        if (choice != null) {
            String roomNumStr = choice.split(" ")[1];
            boolean success = hotelController.checkOutGuest(roomNumStr);
            if (success) {
                refreshRoomsView();
                setStatus("Room " + roomNumStr + " has been vacated.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mengosongkan kamar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleProcessPayment() {
        List<Room> rooms = hotelController.getAllRooms();
        java.util.List<String> occupiedOptions = new java.util.ArrayList<>();
        
        for (Room r : rooms) {
            if (r.isOccupied()) {
                occupiedOptions.add("Room " + r.getRoomNumber() + " — " + r.getGuest().getName());
            }
        }

        if (occupiedOptions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada kamar terisi untuk diproses pembayarannya.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String choice = (String) JOptionPane.showInputDialog(this, "Pilih kamar untuk proses pembayaran:",
                "Payment & Check Out", JOptionPane.PLAIN_MESSAGE, null, occupiedOptions.toArray(), occupiedOptions.get(0));

        if (choice != null) {
            int roomNum = Integer.parseInt(choice.split(" ")[1]);
            
            Room selectedRoom = null;
            for (Room r : hotelController.getAllRooms()) {
                if (r.getRoomNumber() == roomNum) {
                    selectedRoom = r;
                    break;
                }
            }
            
            if (selectedRoom == null) {
                JOptionPane.showMessageDialog(this, "Kamar tidak ditemukan.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String daysStr = JOptionPane.showInputDialog(this, "Masukkan jumlah hari menginap:", "Durasi Menginap", JOptionPane.QUESTION_MESSAGE);
            if (daysStr == null || daysStr.trim().isEmpty()) return;
            
            try {
                int days = Integer.parseInt(daysStr.trim());
                
                com.hotel.model.Transaction trans = hotelController.processTransaction(selectedRoom.getGuest(), selectedRoom, days);
                
                if (trans != null) {
                    displayTransactionSummary(trans);
                    hotelController.checkOutGuest(String.valueOf(roomNum));
                    refreshRoomsView();
                    setStatus("Transaksi sukses. Kamar " + roomNum + " telah dikosongkan.");
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Jumlah hari harus berupa angka valid!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void displayTransactionSummary(com.hotel.model.Transaction trans) {
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("         HOTEL NOTA TRANSAKSI            \n");
        sb.append("=========================================\n");
        sb.append("ID Transaksi   : ").append(trans.getTransactionId()).append("\n");
        sb.append("Tanggal        : ").append(trans.getTransactionDate()).append("\n");
        sb.append("Nama Tamu      : ").append(trans.getGuestId()).append("\n");
        sb.append("Nomor Kamar    : Room ").append(trans.getRoomNumber()).append("\n");
        sb.append("Status Bayar   : ").append(trans.getPaymentStatus()).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append("TOTAL BIAYA    : Rp ").append(String.format("%,.2f", trans.getTotalAmount())).append("\n");
        sb.append("=========================================");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        textArea.setEditable(false);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Struk Pembayaran Hotel", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleFindRoom() {
        String name = JOptionPane.showInputDialog(this, "Enter customer name to search:", "Find Customer", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        name = name.trim();

        Room foundRoom = null;
        for (Room r : hotelController.getAllRooms()) {
            if (r.isOccupied() && r.getGuest() != null && r.getGuest().getName().equalsIgnoreCase(name)) {
                foundRoom = r;
                break;
            }
        }

        if (foundRoom != null) {
            JOptionPane.showMessageDialog(this, "Mr/Ms. " + name + " is staying in Room No. " + foundRoom.getRoomNumber(), "Customer Found", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "\"" + name + "\" does not exist or room is empty.", "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleAlphabeticalOrder() {
        List<Room> rooms = hotelController.getAllRooms();
        java.util.List<Room> occupied = new java.util.ArrayList<>();
        for (Room r : rooms) {
            if (r.isOccupied() && r.getGuest() != null) occupied.add(r);
        }

        if (occupied.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no guests currently checked in.", "No Guests", JOptionPane.WARNING_MESSAGE);
            return;
        }

        occupied.sort((r1, r2) -> r1.getGuest().getName().compareToIgnoreCase(r2.getGuest().getName()));

        StringBuilder sb = new StringBuilder();
        for (Room r : occupied) {
            sb.append(r.getGuest().getName()).append("  —  Room No. ").append(r.getRoomNumber()).append("\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(360, 220));

        JOptionPane.showMessageDialog(this, scroll, "Guests (A–Z)", JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new MainView().setVisible(true));
    }
}