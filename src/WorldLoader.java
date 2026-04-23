import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.io.File;
import java.io.FileNotFoundException;

public class WorldLoader {

    private final String csvPath;
    private final ArrayList<String> lastMessages;

    public WorldLoader(String csvPath) {
        this.csvPath = csvPath;
        this.lastMessages = new ArrayList<>();
    }

    public WorldData loadWorld() {
        lastMessages.clear();

        ArrayList<String> lines = readCsvFile();

        if (lines.isEmpty()) {
            lastMessages.add("Die CSV-Datei konnte nicht gelesen werden.");
            lastMessages.add("Die vorläufige Welt bleibt erhalten.");
            return null;
        }

        Map<String, Room> roomByName = new HashMap<>();
        ArrayList<Room> loadedRooms = createRoomsFromLines(lines, roomByName);
        createExitsFromLines(lines, roomByName);

        Room startRoom = findStartRoomFromLines(lines, roomByName);

        if (startRoom == null) {
            lastMessages.add("Kein gültiger Start-Raum gefunden.");
            lastMessages.add("Die vorläufige Welt bleibt erhalten.");
            return null;
        }

        if (!areAllRoomsAccessible(startRoom, loadedRooms)) {
            lastMessages.add("Nicht alle Raeume sind vom Start-Raum aus erreichbar.");
            lastMessages.add("Die vorläufige Welt bleibt erhalten.");
            return null;
        }

        return new WorldData(loadedRooms, startRoom);
    }

    public ArrayList<String> getLastMessages() {
        return new ArrayList<>(lastMessages);
    }

    private ArrayList<String> readCsvFile() {
        ArrayList<String> lines = new ArrayList<>();

        try {
            File file = new File(csvPath);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }

            scanner.close();
        }
        catch (FileNotFoundException e) {
            lastMessages.add("Datei nicht gefunden: " + csvPath);
        }

        return lines;
    }

    private ArrayList<Room> createRoomsFromLines(ArrayList<String> lines, Map<String, Room> roomByName) {
        ArrayList<Room> loadedRooms = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split(";");

            if (parts.length >= 3 && parts[0].equals("ROOM")) {
                String name = parts[1].trim();
                StringBuilder description = new StringBuilder(parts[2].trim());
                for (int i = 3; i < parts.length; i++) {
                    description.append(";").append(parts[i]);
                }

                Room room = new Room(name, description.toString());
                loadedRooms.add(room);
                roomByName.put(name, room);
            }
        }

        return loadedRooms;
    }

    private void createExitsFromLines(ArrayList<String> lines, Map<String, Room> roomByName) {
        for (String line : lines) {
            String[] parts = line.split(";");

            if (parts.length >= 4 && parts[0].equals("EXIT")) {
                String fromName = parts[1].trim();
                String direction = parts[2].trim().toLowerCase();
                String toName = parts[3].trim();

                Room fromRoom = roomByName.get(fromName);
                Room toRoom = roomByName.get(toName);

                if (fromRoom != null && toRoom != null) {
                    fromRoom.setExit(direction, toRoom);
                }
            }
        }
    }

    private Room findStartRoomFromLines(ArrayList<String> lines, Map<String, Room> roomByName) {
        for (String line : lines) {
            String[] parts = line.split(";");

            if (parts.length >= 2 && parts[0].equals("STARTROOM")) {
                String startName = parts[1].trim();
                return roomByName.get(startName);
            }
        }

        return null;
    }

    private boolean areAllRoomsAccessible(Room startRoom, ArrayList<Room> rooms) {
        ArrayDeque<Room> queue = new ArrayDeque<>();
        Set<Room> visited = new HashSet<>();

        queue.add(startRoom);
        visited.add(startRoom);

        while (!queue.isEmpty()) {
            Room current = queue.poll();

            for (Room neighbor : current.getNeighbors()) {
                if (!visited.contains(neighbor)) {
                    queue.add(neighbor);
                    visited.add(neighbor);
                }
            }
        }

        return rooms.size() == visited.size();
    }
}
