package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Carga la vista (FXML + CSS) y muestra la ventana del juego.
 */
public class HangmanApplication extends Application {

    private static final String VIEW = "/ninguno/trabajo_revelo/view/hangman-view.fxml";
    private static final String STYLES = "/ninguno/trabajo_revelo/view/hangman.css";

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(HangmanApplication.class.getResource(VIEW));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(HangmanApplication.class.getResource(STYLES).toExternalForm());

        stage.setTitle("Hangman · El ahorcado");
        stage.setScene(scene);
        stage.setMinWidth(460);
        stage.show();
    }
}
