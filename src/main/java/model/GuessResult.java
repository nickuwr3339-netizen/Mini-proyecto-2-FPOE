package model;

/**
 * Resultado de procesar una tecla en {@link HangmanGame#guess(char)}.
 */
public enum GuessResult {
    /** La letra está en la palabra y la partida sigue. */
    HIT,
    /** La letra no está en la palabra: se descontó un intento. */
    MISS,
    /** La letra ya se había probado: no cambia nada. */
    REPEATED,
    /** El carácter no es una letra válida: no cambia nada. */
    INVALID,
    /** Esta jugada reveló toda la palabra. Solo se devuelve una vez. */
    WIN,
    /** Esta jugada fue el sexto error. Solo se devuelve una vez. */
    LOSS,
    /** La partida ya había terminado: la jugada se ignora. */
    GAME_OVER
}
