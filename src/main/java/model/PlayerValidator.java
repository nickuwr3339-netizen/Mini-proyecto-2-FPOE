package model;

/**
 * Valida el nombre del jugador antes de iniciar una partida.
 * La coma está prohibida porque es el separador de historial.txt.
 */
public final class PlayerValidator {

    private PlayerValidator() {
    }

    /**
     * @return el mensaje de error, o {@code null} si el nombre es válido
     */
    public static String validate(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Escribe el nombre del jugador.";
        }
        if (name.contains(",")) {
            return "El nombre no puede contener comas.";
        }
        return null;
    }
}
