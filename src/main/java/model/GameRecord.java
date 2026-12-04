package model;

/**
 * Una línea de historial.txt: nombre,palabra,resultado,errores.
 * Ejemplo: {@code Sara,palabra,Victoria,2}
 */
public class GameRecord {

    public static final String VICTORY = "Victoria";
    public static final String DEFEAT = "Derrota";

    private final String playerName;
    private final String secretWord;
    private final String result;
    private final int errors;

    public GameRecord(String playerName, String secretWord, String result, int errors) {
        this.playerName = playerName;
        this.secretWord = secretWord;
        this.result = result;
        this.errors = errors;
    }

    /** Crea el registro a partir de una partida terminada. */
    public static GameRecord fromGame(String playerName, HangmanGame game) {
        String result = game.getState() == GameState.WON ? VICTORY : DEFEAT;
        return new GameRecord(playerName, game.getSecretWord(), result, game.getErrors());
    }

    /**
     * Convierte una línea del archivo en registro.
     *
     * @return el registro, o {@code null} si la línea no tiene el formato esperado
     */
    public static GameRecord parse(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            return null;
        }
        try {
            return new GameRecord(parts[0].trim(), parts[1].trim(), parts[2].trim(),
                    Integer.parseInt(parts[3].trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Línea que se escribe en historial.txt, en el orden pedido. */
    public String toLine() {
        return playerName + "," + secretWord + "," + result + "," + errors;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getSecretWord() {
        return secretWord;
    }

    public String getResult() {
        return result;
    }

    public int getErrors() {
        return errors;
    }
}
