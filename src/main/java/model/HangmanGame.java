package model;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Lógica de una partida de ahorcado. No conoce nada de JavaFX.
 *
 * <ul>
 *     <li>La palabra secreta se guarda como {@code String}.</li>
 *     <li>Las casillas son un {@code char[]} con {@link #HIDDEN} en las letras no descubiertas.</li>
 *     <li>Las letras probadas son un {@code Set<Character>}, así detectar repetidas es inmediato.</li>
 *     <li>Los intentos se calculan como {@code MAX_ERRORS - errors}.</li>
 * </ul>
 */
public class HangmanGame {

    public static final int MAX_ERRORS = 6;
    public static final char HIDDEN = '_';

    private final String secretWord;
    private final char[] revealed;
    private final Set<Character> triedLetters = new LinkedHashSet<>();
    private int errors;
    private GameState state = GameState.IN_PROGRESS;

    /**
     * @param secretWord palabra en minúsculas, solo letras (a-z o ñ)
     * @throws IllegalArgumentException si la palabra está vacía o tiene caracteres no válidos
     */
    public HangmanGame(String secretWord) {
        if (secretWord == null || secretWord.isEmpty()) {
            throw new IllegalArgumentException("La palabra secreta no puede estar vacía");
        }
        for (char c : secretWord.toCharArray()) {
            if (!isValidLetter(c) || Character.isUpperCase(c)) {
                throw new IllegalArgumentException("Palabra secreta no válida: " + secretWord);
            }
        }
        this.secretWord = secretWord;
        this.revealed = new char[secretWord.length()];
        Arrays.fill(revealed, HIDDEN);
    }

    /**
     * Procesa una tecla.
     * WIN o LOSS se devuelven una sola vez (en la jugada que termina la partida);
     * después cualquier tecla devuelve GAME_OVER sin cambiar nada.
     */
    public GuessResult guess(char input) {
        if (state != GameState.IN_PROGRESS) {
            return GuessResult.GAME_OVER;
        }
        if (!isValidLetter(input)) {
            return GuessResult.INVALID;
        }
        char letter = Character.toLowerCase(input);
        if (!triedLetters.add(letter)) {
            return GuessResult.REPEATED;
        }

        if (secretWord.indexOf(letter) < 0) {
            errors++;
            if (errors >= MAX_ERRORS) {
                state = GameState.LOST;
                return GuessResult.LOSS;
            }
            return GuessResult.MISS;
        }

        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) == letter) {
                revealed[i] = letter;
            }
        }
        if (isWordRevealed()) {
            state = GameState.WON;
            return GuessResult.WIN;
        }
        return GuessResult.HIT;
    }

    /** Letras válidas: a-z y ñ, en mayúscula o minúscula. */
    public static boolean isValidLetter(char c) {
        char lower = Character.toLowerCase(c);
        return (lower >= 'a' && lower <= 'z') || lower == 'ñ';
    }

    /** Cuántas veces aparece la letra en la palabra secreta. */
    public int countOccurrences(char input) {
        char letter = Character.toLowerCase(input);
        int count = 0;
        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) == letter) {
                count++;
            }
        }
        return count;
    }

    private boolean isWordRevealed() {
        for (char c : revealed) {
            if (c == HIDDEN) {
                return false;
            }
        }
        return true;
    }

    public String getSecretWord() {
        return secretWord;
    }

    /** Copia de las casillas: letra descubierta o {@link #HIDDEN}. */
    public char[] getRevealed() {
        return revealed.clone();
    }

    public Set<Character> getTriedLetters() {
        return Collections.unmodifiableSet(triedLetters);
    }

    public int getErrors() {
        return errors;
    }

    public int getRemainingAttempts() {
        return MAX_ERRORS - errors;
    }

    public GameState getState() {
        return state;
    }

    public boolean isFinished() {
        return state != GameState.IN_PROGRESS;
    }
}
