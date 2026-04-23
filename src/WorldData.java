import java.util.ArrayList;

public class WorldData {

    private final ArrayList<Room> rooms;
    private final Room startRoom;

    public WorldData(ArrayList<Room> rooms, Room startRoom) {
        this.rooms = new ArrayList<>(rooms);
        this.startRoom = startRoom;
    }

    public ArrayList<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public Room getStartRoom() {
        return startRoom;
    }
}
