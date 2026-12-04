package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HangmanGameTest {

    @Test
    void revealsEveryPositionOfARepeatedLetter() {
        HangmanGame game = new HangmanGame("palabra");
        assertEquals(GuessResult.HIT, game.guess('a'));
        assertArrayEquals("_a_a__a".toCharArray(), game.getRevealed());
        assertEquals(3, game.countOccurrences('a'));
        assertEquals(6, game.getRemainingAttempts());
    }

    @Test
    void uppercaseCountsAsTheSameLetter() {
        HangmanGame game = new HangmanGame("palabra");
        assertEquals(GuessResult.HIT, game.guess('A'));
        assertEquals(GuessResult.REPEATED, game.guess('a'));
    }

    @Test
    void wrongLetterCostsOneAttemptOnlyTheFirstTime() {
        HangmanGame game = new HangmanGame("palabra");
        assertEquals(GuessResult.MISS, game.guess('x'));
        assertEquals(5, game.getRemainingAttempts());
        assertEquals(GuessResult.REPEATED, game.guess('x'));
        assertEquals(5, game.getRemainingAttempts());
    }

    @Test
    void invalidInputKeepsAttempts() {
        HangmanGame game = new HangmanGame("palabra");
        assertEquals(GuessResult.INVALID, game.guess('5'));
        assertEquals(GuessResult.INVALID, game.guess('á'));
        assertEquals(GuessResult.INVALID, game.guess(' '));
        assertEquals(6, game.getRemainingAttempts());
        assertTrue(game.getTriedLetters().isEmpty());
    }

    @Test
    void winIsReturnedOnceAndThenGameIsFrozen() {
        HangmanGame game = new HangmanGame("ala");
        assertEquals(GuessResult.HIT, game.guess('a'));
        assertEquals(GuessResult.WIN, game.guess('l'));
        assertEquals(GameState.WON, game.getState());
        assertEquals(GuessResult.GAME_OVER, game.guess('z'));
        assertEquals(GuessResult.GAME_OVER, game.guess('a'));
        assertEquals(0, game.getErrors());
    }

    @Test
    void lossOnSixthErrorAndThenGameIsFrozen() {
        HangmanGame game = new HangmanGame("sol");
        for (char c : "abcde".toCharArray()) {
            assertEquals(GuessResult.MISS, game.guess(c));
        }
        assertEquals(GuessResult.LOSS, game.guess('f'));
        assertEquals(0, game.getRemainingAttempts());
        assertEquals(GuessResult.GAME_OVER, game.guess('s'));
        assertEquals(6, game.getErrors());
        assertArrayEquals("___".toCharArray(), game.getRevealed());
    }

    @Test
    void rejectsInvalidSecretWords() {
        assertThrows(IllegalArgumentException.class, () -> new HangmanGame(""));
        assertThrows(IllegalArgumentException.class, () -> new HangmanGame("canción"));
        assertThrows(IllegalArgumentException.class, () -> new HangmanGame("Hola"));
    }
}
