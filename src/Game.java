import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

public class Game {

    private final Player player;
    private boolean running;
    private ArrayList<Room> rooms;

    public Game() {
        rooms = new ArrayList<>();
        rooms.add(new Room("Startraum", "Du bist in einem vorläufigen Startraum."));
        player = new Player(rooms.get(0));
    }

    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }

    public void start() {
        setupWorld();

        Scanner scanner = new Scanner(System.in);
        running = true;

        System.out.println("Willkommen bei EscapeCampus!");
        System.out.println("Tippe 'hilfe' für Befehle.");
        System.out.println(player.getCurrentRoom().getDescription());

        while (running) {
            System.out.print("> ");
            String command = scanner.nextLine();
            handleCommand(command);
        }

        scanner.close();
    }

    private void handleCommand(String command) {

        if (command.equals("hilfe")) {
            System.out.println("Befehle: hilfe, schau, gehe n|s|o|w, ende");
        }
        else if (command.equals("schau")) {
            System.out.println(player.getCurrentRoom().getDescription());
        }
        else if (command.startsWith("gehe ")) {

            String direction = command.substring(5);
            Room nextRoom = player.getCurrentRoom().getExit(direction);

            if (nextRoom == null) {
                System.out.println("Dort ist kein Ausgang.");
            }
            else {
                player.setCurrentRoom(nextRoom);
                System.out.println(player.getCurrentRoom().getDescription());
            }
        }
        else if (command.equals("ende")) {
            running = false;
        }
        else {
            System.out.println("Unbekannter Befehl. Tippe 'hilfe'.");
        }
    }

    /**
     * Baut die Spielwelt aus einer CSV-Datei auf.
     */
    private void setupWorld() {
        ArrayList<String> lines = readCsvFile();

        if (lines.isEmpty()) {
            System.out.println("Die CSV-Datei konnte nicht gelesen werden.");
            System.out.println("Die vorläufige Welt bleibt erhalten.");
            return;
        }

        ArrayList<Room> loadedRooms = new ArrayList<>();

        createRoomsFromLines(lines, loadedRooms);
        createExitsFromLines(lines, loadedRooms);

        Room startRoom = findStartRoomFromLines(lines, loadedRooms);

        if (startRoom != null) {
            if (areAllRoomsAccessible(startRoom, loadedRooms)) {
                rooms = loadedRooms;
                player.setCurrentRoom(startRoom);
            }
            else {
                System.out.println("Nicht alle Raeume sind vom Start-Raum aus erreichbar.");
                System.out.println("Die vorläufige Welt bleibt erhalten.");
            }
        }
        else {
            System.out.println("Kein gültiger Start-Raum gefunden.");
            System.out.println("Die vorläufige Welt bleibt erhalten.");
        }
    }

    /**
     * Liest die CSV-Datei vollständig ein.
     * Jede nicht-leere Zeile soll in der ArrayList gespeichert werden.
     */
    private ArrayList<String> readCsvFile() {
        ArrayList<String> lines = new ArrayList<>();

        try {
            File file = new File("assets/campus.csv");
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
            System.out.println("Datei nicht gefunden: " + "src/campus.csv");
        }

        return lines;
    }

    /**
     * Legt für jede ROOM-Zeile einen Raum an.
     */
    private void createRoomsFromLines(ArrayList<String> lines, ArrayList<Room> loadedRooms) {
        for (String line : lines) {
            String[] parts = line.split(";");

            if (parts.length >= 3 && parts[0].equals("ROOM")) {
                String name = parts[1].trim();
                StringBuilder description = new StringBuilder(parts[2].trim());
                for (int i = 3; i < parts.length; i++) {
                    description.append(";").append(parts[i]);
                }
                loadedRooms.add(new Room(name, description.toString()));
            }
        }
    }

    /**
     * Legt für jede EXIT-Zeile einen Ausgang an.
     */
    private void createExitsFromLines(ArrayList<String> lines, ArrayList<Room> loadedRooms) {

        for (String line : lines) {
            String[] parts = line.split(";");

            if (parts.length >= 4 && parts[0].equals("EXIT")) {
                String fromName = parts[1].trim();
                String direction = parts[2].trim().toLowerCase();
                String toName = parts[3].trim();

                Room fromRoom = findRoom(loadedRooms, fromName);
                Room toRoom = findRoom(loadedRooms, toName);

                if (fromRoom != null && toRoom != null) {
                    fromRoom.setExit(direction, toRoom);
                }
            }
        }
    }

    /**
     * Sucht die START ROOM Zeile und liefert den passenden Raum zurück.
     */
    private Room findStartRoomFromLines(ArrayList<String> lines, ArrayList<Room> loadedRooms) {

        for (String line : lines) {
            String[] parts = line.split(";");

            if (parts.length >= 2 && parts[0].equals("STARTROOM")) {
                String startName = parts[1].trim();
                return findRoom(loadedRooms, startName);
            }
        }

        return null;
    }

    /**
     * Sucht einen Raum mit einem bestimmten Namen in einer Raumliste.
     */
    private Room findRoom(ArrayList<Room> roomList, String name) {
        for (Room room : roomList) {
            if (room.getName().equals(name)) {
                return room;
            }
        }

        return null;
    }

    private boolean areAllRoomsAccessible(Room start, ArrayList<Room> list) {
        ArrayDeque<Room> queue = new ArrayDeque<>();
        Set<Room> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Room current = queue.poll();

            for (Room child : current.getNeighbors()) {
                if (!visited.contains(child)) {
                    queue.add(child);
                    visited.add(child);
                }
            }
        }

        return list.size() == visited.size();
    }
}