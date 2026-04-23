import java.util.ArrayList;

public class Room {

    // Name des Raums
    private String name;

    // Beschreibung des Raums
    private String description;

    // Nachbarräume in die vier Himmelsrichtungen
    private Room north;
    private Room south;
    private Room east;
    private Room west;

    /**
     * Konstruktor:
     * Ein Raum besitzt einen Namen und eine Beschreibung.
     */
    public Room(String name, String description) {
        this.name = name;
        this.description = description;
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
        this.north = north;
        this.south = south;
        this.east = east;
        this.west = west;
    }

    /**
     * Setzt genau einen Ausgang in einer Richtung.
     */
    public void setExit(String direction, Room room) {

        if (direction.equals("n")) {
            north = room;
        }

        if (direction.equals("s")) {
            south = room;
        }

        if (direction.equals("o")) {
            east = room;
        }

        if (direction.equals("w")) {
            west = room;
        }
    }

    /**
     * Gibt den Nachbarraum in einer Richtung zurück.
     * Falls es dort keinen Ausgang gibt, wird null zurückgegeben.
     */
    public Room getExit(String direction) {

      switch (direction) {
        case "n":
          return north;
        case "s":
          return south;
        case "o":
          return east;
        case "w":
          return west;
      }

      return null;
    }

    public ArrayList<Room> getNeighbors() {
        ArrayList<Room> neighbors = new ArrayList<>();

        if (north != null) {
            neighbors.add(north);
        }

        if (south != null) {
            neighbors.add(south);
        }

        if (east != null) {
            neighbors.add(east);
        }

        if (west != null) {
            neighbors.add(west);
        }

        return neighbors;
    }
}