public class CommandProcessor {

    public CommandResult process(String rawCommand, Player player) {
        String command = rawCommand == null ? "" : rawCommand.trim();

        if (command.equals("hilfe")) {
            return CommandResult.continueWith("Befehle: hilfe, schau, gehe n|s|o|w, ende");
        }

        if (command.equals("schau")) {
            return CommandResult.continueWith(player.getCurrentRoom().getDescription());
        }

        if (command.startsWith("gehe ")) {
            String direction = command.substring(5).trim().toLowerCase();
            Room nextRoom = player.getCurrentRoom().getExit(direction);

            if (nextRoom == null) {
                return CommandResult.continueWith("Dort ist kein Ausgang.");
            }

            player.setCurrentRoom(nextRoom);
            return CommandResult.continueWith(player.getCurrentRoom().getDescription());
        }

        if (command.equals("ende")) {
            return CommandResult.stop();
        }

        return CommandResult.continueWith("Unbekannter Befehl. Tippe 'hilfe'.");
    }

    public static class CommandResult {
        private final boolean continueGame;
        private final String outputMessage;

        private CommandResult(boolean continueGame, String outputMessage) {
            this.continueGame = continueGame;
            this.outputMessage = outputMessage;
        }

        public static CommandResult continueWith(String outputMessage) {
            return new CommandResult(true, outputMessage);
        }

        public static CommandResult stop() {
            return new CommandResult(false, null);
        }

        public boolean shouldContinueGame() {
            return continueGame;
        }

        public String getOutputMessage() {
            return outputMessage;
        }
    }
}
