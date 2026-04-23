import java.util.ArrayList;
import java.util.Scanner;

public class Game {

    private static final String WORLD_FILE = "assets/campus.csv";

    private final Player player;
    private final CommandProcessor commandProcessor;
    private final WorldLoader worldLoader;
    private boolean running;
    private ArrayList<Room> rooms;

    public Game() {
        rooms = new ArrayList<>();
        rooms.add(new Room("Startraum", "Du bist in einem vorläufigen Startraum."));
        player = new Player(rooms.get(0));
        commandProcessor = new CommandProcessor();
        worldLoader = new WorldLoader(WORLD_FILE);
    }

    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }

    public void start() {
        setupWorld();

        running = true;

        System.out.println("Willkommen bei EscapeCampus!");
        System.out.println("Tippe 'hilfe' für Befehle.");
        System.out.println(player.getCurrentRoom().getDescription());

        try (Scanner scanner = new Scanner(System.in)) {
            while (running) {
                System.out.print("> ");
                String command = scanner.nextLine();
                handleCommand(command);
            }
        }
    }

    private void handleCommand(String command) {
        CommandProcessor.CommandResult result = commandProcessor.process(command, player);
        String outputMessage = result.getOutputMessage();

        if (outputMessage != null && !outputMessage.isEmpty()) {
            System.out.println(outputMessage);
        }

        running = result.shouldContinueGame();
    }

    /**
     * Baut die Spielwelt aus einer CSV-Datei auf.
     */
    private void setupWorld() {
        WorldData loadedWorld = worldLoader.loadWorld();

        if (loadedWorld == null) {
            for (String message : worldLoader.getLastMessages()) {
                System.out.println(message);
            }
            return;
        }
        rooms = loadedWorld.getRooms();
        player.setCurrentRoom(loadedWorld.getStartRoom());
    }
}