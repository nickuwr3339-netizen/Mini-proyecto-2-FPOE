package controller;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import model.GameRecord;
import model.GuessResult;
import model.HangmanGame;
import model.HistoryRepository;
import model.PlayerValidator;
import model.WordRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Controlador: recibe los eventos de la vista, se los pasa al modelo y actualiza la vista con el resultado.
 */
public class HangmanController {

    private static final Path WORDS_FILE = Path.of("palabras.txt");
    private static final Path HISTORY_FILE = Path.of("historial.txt");

    @FXML private VBox root;
    @FXML private TextField nameField;
    @FXML private Label nameErrorLabel;
    @FXML private VBox board;
    @FXML private FlowPane lettersPane;
    @FXML private Label statusLabel;
    @FXML private Label attemptsLabel;
    @FXML private Label messageLabel;
    @FXML private Label triedLettersLabel;
    @FXML private Label saveLabel;
    @FXML private VBox historyBox;
    @FXML private Label historyTitle;
    @FXML private ListView<String> historyList;

    private final WordRepository wordRepository = new WordRepository(WORDS_FILE);
    private final HistoryRepository historyRepository = new HistoryRepository(HISTORY_FILE);
    private final List<Label> letterBoxes = new ArrayList<>();

    private HangmanGame game;
    private String playerName;

    @FXML
    private void initialize() {
        // La escena todavía no existe en initialize(); el filtro se registra cuando la vista se agrega a una.
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                registerKeyboard(newScene);
            }
        });
        showWelcome();
    }

    /**
     * Un filtro en la escena recibe cada tecla antes que cualquier control,
     * así la letra se procesa sin escribirla en un campo ni pulsar un botón.
     */
    private void registerKeyboard(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_TYPED, this::onKeyTyped);
    }

    // ---------------------------------------------------------------- Eventos

    @FXML
    private void onNewGame() {
        startNewGame();
        fitWindowHeight();
    }

    private void startNewGame() {
        hideLabel(nameErrorLabel);
        String error = PlayerValidator.validate(nameField.getText());
        if (error != null) {
            showLabel(nameErrorLabel, error);
            nameField.requestFocus();
            return;
        }

        String word;
        try {
            word = wordRepository.pickRandomWord();
        } catch (IOException e) {
            // No se puede jugar, pero "Nueva partida" sigue disponible para reintentar.
            game = null;
            clearBoard();
            setStatus("No se pudo iniciar la partida", "error-text");
            attemptsLabel.setText("");
            messageLabel.setText(e.getMessage());
            return;
        }

        playerName = nameField.getText().trim();
        game = new HangmanGame(word);
        buildLetterBoxes();
        setStatus("Pulsa una letra en el teclado", null);
        messageLabel.setText("");
        hideLabel(saveLabel);
        refreshCounters();
        board.requestFocus();
    }

    /**
     * Recorrido de una tecla: evento KEY_TYPED → este método → {@link HangmanGame#guess(char)}
     * → se actualizan las casillas, los intentos y los mensajes.
     */
    private void onKeyTyped(KeyEvent event) {
        if (nameField.isFocused()) {
            return; // El usuario está escribiendo su nombre: la tecla va al campo de texto.
        }
        String text = event.getCharacter();
        if (text.isEmpty() || Character.isISOControl(text.charAt(0))) {
            return; // Enter, retroceso, tabulador, etc.
        }
        event.consume();

        if (game == null) {
            return; // Aún no hay partida (o falló palabras.txt): se conserva el mensaje que ya se muestra.
        }

        char typed = text.charAt(0);
        GuessResult result = text.length() == 1 ? game.guess(typed) : GuessResult.INVALID;
        handleResult(result, typed);
    }

    @FXML
    private void onBoardClicked() {
        board.requestFocus();
    }

    @FXML
    private void onShowHistory() {
        historyList.getItems().clear();
        try {
            List<String> lines = historyRepository.readAll();
            if (lines.isEmpty()) {
                historyTitle.setText("No hay partidas guardadas.");
            } else {
                historyTitle.setText("Historial de partidas (" + lines.size() + ")");
                for (String line : lines) {
                    historyList.getItems().add(formatHistoryLine(line));
                }
            }
        } catch (IOException e) {
            historyTitle.setText(e.getMessage());
        }
        historyBox.setVisible(true);
        historyBox.setManaged(true);
        fitWindowHeight();
    }

    // ---------------------------------------------------------- Lógica de UI

    private void handleResult(GuessResult result, char typed) {
        String letter = String.valueOf(Character.toUpperCase(typed));
        switch (result) {
            case HIT -> {
                int times = game.countOccurrences(typed);
                messageLabel.setText("La letra " + letter + " aparece " + times + (times == 1 ? " vez." : " veces."));
            }
            case MISS -> messageLabel.setText("La letra " + letter + " no está en la palabra. Pierdes un intento.");
            case REPEATED -> messageLabel.setText("Ya probaste la letra " + letter + ". No se descuenta ningún intento.");
            case INVALID -> messageLabel.setText(describeInvalid(typed)
                    + " no es una letra válida. Usa letras de la A a la Z, sin tildes. No se descuenta ningún intento.");
            case WIN, LOSS -> finishGame(result == GuessResult.WIN);
            case GAME_OVER -> messageLabel.setText("La partida terminó. Pulsa Nueva partida para jugar otra vez.");
        }
        // Al terminar, revealSecretWord() ya pintó la palabra completa: no hay que sobrescribirla.
        if (!game.isFinished()) {
            refreshLetterBoxes();
        }
        refreshCounters();
        fitWindowHeight();
    }

    /**
     * Si el contenido ya no cabe (por ejemplo, un mensaje que ocupa dos renglones), agranda la ventana.
     * Sin esto JavaFX encoge las etiquetas a un renglón y corta el texto con "...". Nunca achica la ventana.
     */
    private void fitWindowHeight() {
        Scene scene = root.getScene();
        if (scene == null || scene.getWindow() == null) {
            return;
        }
        root.applyCss();
        double missing = root.prefHeight(scene.getWidth()) - scene.getHeight();
        if (missing > 0.5) {
            scene.getWindow().setHeight(scene.getWindow().getHeight() + Math.ceil(missing));
        }
    }

    /**
     * Solo se llega aquí cuando guess() devuelve WIN o LOSS, y el modelo los devuelve una única vez
     * por partida. Por eso cada partida agrega exactamente una línea a historial.txt.
     */
    private void finishGame(boolean won) {
        if (won) {
            setStatus("Victoria", "status-win");
        } else {
            setStatus("Derrota", "status-loss");
        }
        messageLabel.setText("La palabra secreta era: " + game.getSecretWord().toUpperCase());
        revealSecretWord();

        try {
            historyRepository.append(GameRecord.fromGame(playerName, game));
            showLabel(saveLabel, "Resultado guardado en historial.txt", "ok-text");
        } catch (IOException e) {
            // El resultado de la partida sigue visible; solo se informa el fallo.
            showLabel(saveLabel, e.getMessage(), "error-text");
        }
    }

    private void buildLetterBoxes() {
        clearBoard();
        for (int i = 0; i < game.getSecretWord().length(); i++) {
            Label box = new Label();
            box.getStyleClass().add("letter-box");
            letterBoxes.add(box);
            lettersPane.getChildren().add(box);
        }
    }

    private void refreshLetterBoxes() {
        char[] revealed = game.getRevealed();
        for (int i = 0; i < revealed.length; i++) {
            char c = revealed[i];
            letterBoxes.get(i).setText(c == HangmanGame.HIDDEN ? "" : String.valueOf(Character.toUpperCase(c)));
        }
    }

    /** Al terminar muestra la palabra completa; las letras no adivinadas quedan en rojo. */
    private void revealSecretWord() {
        char[] revealed = game.getRevealed();
        String secret = game.getSecretWord();
        for (int i = 0; i < secret.length(); i++) {
            Label box = letterBoxes.get(i);
            box.setText(String.valueOf(Character.toUpperCase(secret.charAt(i))));
            if (revealed[i] == HangmanGame.HIDDEN) {
                box.getStyleClass().add("letter-box-missed");
            }
        }
    }

    private void refreshCounters() {
        attemptsLabel.setText("Intentos restantes: " + game.getRemainingAttempts() + " de " + HangmanGame.MAX_ERRORS);
        if (game.getTriedLetters().isEmpty()) {
            triedLettersLabel.setText("");
            return;
        }
        StringJoiner joiner = new StringJoiner(", ", "Letras probadas: ", "");
        for (char c : game.getTriedLetters()) {
            joiner.add(String.valueOf(Character.toUpperCase(c)));
        }
        triedLettersLabel.setText(joiner.toString());
    }

    private void showWelcome() {
        clearBoard();
        setStatus("Escribe tu nombre y pulsa Nueva partida", null);
        attemptsLabel.setText("Intentos restantes: " + HangmanGame.MAX_ERRORS + " de " + HangmanGame.MAX_ERRORS);
        messageLabel.setText("");
    }

    private void clearBoard() {
        letterBoxes.clear();
        lettersPane.getChildren().clear();
        triedLettersLabel.setText("");
        hideLabel(saveLabel);
    }

    private void setStatus(String text, String styleClass) {
        statusLabel.setText(text);
        statusLabel.getStyleClass().removeAll("status-win", "status-loss", "error-text");
        if (styleClass != null) {
            statusLabel.getStyleClass().add(styleClass);
        }
    }

    private static String formatHistoryLine(String line) {
        GameRecord record = GameRecord.parse(line);
        if (record == null) {
            return line + "   (línea con formato no reconocido)";
        }
        return record.getPlayerName() + " · " + record.getSecretWord() + " · " + record.getResult()
                + " · " + record.getErrors() + (record.getErrors() == 1 ? " error" : " errores");
    }

    private static String describeInvalid(char c) {
        if (Character.isWhitespace(c)) {
            return "El espacio";
        }
        return "«" + c + "»";
    }

    private static void showLabel(Label label, String text) {
        label.setText(text);
        label.setVisible(true);
        label.setManaged(true);
    }

    private static void showLabel(Label label, String text, String styleClass) {
        label.getStyleClass().removeAll("ok-text", "error-text");
        label.getStyleClass().add(styleClass);
        showLabel(label, text);
    }

    private static void hideLabel(Label label) {
        label.setText("");
        label.setVisible(false);
        label.setManaged(false);
    }
}
