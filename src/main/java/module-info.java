module ninguno.trabajo_revelo {
    requires javafx.controls;
    requires javafx.fxml;

    // FXMLLoader necesita acceso reflexivo a los campos @FXML del controlador.
    opens controller to javafx.fxml;
    // JavaFX necesita poder crear HangmanApplication.
    exports app;
}
