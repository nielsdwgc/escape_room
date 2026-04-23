import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Room {

    private static final String NORTH = "n";
    private static final String SOUTH = "s";
    private static final String EAST = "o";
    private static final String WEST = "w";

    // Name des Raums
    private String name;

    // Beschreibung des Raums
    private String description;

    // Nachbarräume nach Richtungs-Kürzel (n/s/o/w)
    private Map<String, Room> exits;

    /**
     * Konstruktor:
     * Ein Raum besitzt einen Namen und eine Beschreibung.
     */
    public Room(String name, String description) {
        this.name = name;
        this.description = description;
        this.exits = new HashMap<>();
    }

    /**
     * Gibt den Namen des Raums zurück.
     */
    public String getName() {
        return name;
    }

    /**
     * Gibt die Beschreibung des Raums zurück.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Setzt alle Ausgänge auf einmal.
     * Diese Methode kann später nützlich sein.
     */
    public void setExits(Room north, Room south, Room east, Room west) {
        setExit(NORTH, north);
        setExit(SOUTH, south);
        setExit(EAST, east);
        setExit(WEST, west);
    }

    /**
     * Setzt genau einen Ausgang in einer Richtung.
     */
    public void setExit(String direction, Room room) {
        String normalizedDirection = normalizeDirection(direction);
        if (normalizedDirection != null) {
            exits.put(normalizedDirection, room);
        }
    }

    /**
     * Gibt den Nachbarraum in einer Richtung zurück.
     * Falls es dort keinen Ausgang gibt, wird null zurückgegeben.
     */
    public Room getExit(String direction) {
        String normalizedDirection = normalizeDirection(direction);
        if (normalizedDirection == null) {
            return null;
        }
        return exits.get(normalizedDirection);
    }

    public ArrayList<Room> getNeighbors() {
        ArrayList<Room> neighbors = new ArrayList<>();
        String[] orderedDirections = {NORTH, SOUTH, EAST, WEST};

        for (String direction : orderedDirections) {
            Room neighbor = exits.get(direction);
            if (neighbor != null) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }

    private String normalizeDirection(String direction) {
        if (direction == null) {
            return null;
        }

        String normalized = direction.trim().toLowerCase();

        if (normalized.equals(NORTH) || normalized.equals(SOUTH) || normalized.equals(EAST) || normalized.equals(WEST)) {
            return normalized;
        }

        return null;
    }
}