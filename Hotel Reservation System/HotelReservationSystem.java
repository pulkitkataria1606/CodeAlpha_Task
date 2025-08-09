import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

class Room {
    String roomNumber, category;
    boolean booked;

    public Room(String roomNumber, String category) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.booked = false;
    }

    @Override
    public String toString() {
        return roomNumber + " (" + category + ") - " + (booked ? "Booked" : "Available");
    }
}

class Reservation {
    String name, roomNumber, category;

    public Reservation(String name, String roomNumber, String category) {
        this.name = name;
        this.roomNumber = roomNumber;
        this.category = category;
    }

    @Override
    public String toString() {
        return "Name: " + name + ", Room: " + roomNumber + " (" + category + ")";
    }
}

public class HotelReservationSystem extends JFrame {
    private java.util.List<Room> rooms = new ArrayList<>();
    private java.util.List<Reservation> reservations = new ArrayList<>();
    private DefaultListModel<String> roomListModel = new DefaultListModel<>();
    private JList<String> roomList = new JList<>(roomListModel);
    private JComboBox<String> categoryBox = new JComboBox<>(new String[]{"All", "Standard", "Deluxe", "Suite"});

    public HotelReservationSystem() {
        setTitle("Hotel Reservation System");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        loadRooms();
        loadReservations();
        refreshRoomList("All");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Category:"));
        topPanel.add(categoryBox);
        JButton searchBtn = new JButton("Search");
        topPanel.add(searchBtn);
        JButton bookBtn = new JButton("Book");
        topPanel.add(bookBtn);
        JButton cancelBtn = new JButton("Cancel");
        topPanel.add(cancelBtn);
        JButton viewBtn = new JButton("View Bookings");
        topPanel.add(viewBtn);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(roomList), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> refreshRoomList((String) categoryBox.getSelectedItem()));
        bookBtn.addActionListener(e -> bookRoom());
        cancelBtn.addActionListener(e -> cancelBooking());
        viewBtn.addActionListener(e -> viewBookings());
    }

    private void loadRooms() {
        rooms.add(new Room("101", "Standard"));
        rooms.add(new Room("102", "Standard"));
        rooms.add(new Room("201", "Deluxe"));
        rooms.add(new Room("202", "Deluxe"));
        rooms.add(new Room("301", "Suite"));
        rooms.add(new Room("302", "Suite"));
    }

    private void loadReservations() {
        try (BufferedReader br = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                reservations.add(new Reservation(parts[0], parts[1], parts[2]));
                for (Room r : rooms) {
                    if (r.roomNumber.equals(parts[1])) r.booked = true;
                }
            }
        } catch (IOException ignored) {}
    }

    private void saveReservations() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("reservations.txt"))) {
            for (Reservation res : reservations) {
                pw.println(res.name + "," + res.roomNumber + "," + res.category);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving reservations");
        }
    }

    private void refreshRoomList(String category) {
        roomListModel.clear();
        for (Room r : rooms) {
            if (category.equals("All") || r.category.equals(category)) {
                roomListModel.addElement(r.toString());
            }
        }
    }

    private void bookRoom() {
        String selected = roomList.getSelectedValue();
        if (selected == null || selected.contains("Booked")) {
            JOptionPane.showMessageDialog(this, "Select an available room");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter your name:");
        if (name == null || name.isEmpty()) return;

        for (Room r : rooms) {
            if (selected.startsWith(r.roomNumber)) {
                r.booked = true;
                reservations.add(new Reservation(name, r.roomNumber, r.category));
                saveReservations();
                refreshRoomList((String) categoryBox.getSelectedItem());
                JOptionPane.showMessageDialog(this, "Room booked successfully!");
                return;
            }
        }
    }

    private void cancelBooking() {
        String roomNum = JOptionPane.showInputDialog(this, "Enter room number to cancel:");
        if (roomNum == null || roomNum.isEmpty()) return;

        Iterator<Reservation> it = reservations.iterator();
        boolean found = false;
        while (it.hasNext()) {
            Reservation res = it.next();
            if (res.roomNumber.equals(roomNum)) {
                it.remove();
                found = true;
                for (Room r : rooms) {
                    if (r.roomNumber.equals(roomNum)) r.booked = false;
                }
                break;
            }
        }

        if (found) {
            saveReservations();
            refreshRoomList((String) categoryBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Booking cancelled successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "No booking found for that room");
        }
    }

    private void viewBookings() {
        StringBuilder sb = new StringBuilder();
        for (Reservation res : reservations) {
            sb.append(res).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.length() == 0 ? "No bookings" : sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelReservationSystem().setVisible(true));
    }
}
