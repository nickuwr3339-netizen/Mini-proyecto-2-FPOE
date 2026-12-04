package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilesTest {

    @TempDir
    Path dir;

    // ------------------------------------------------------------ palabras.txt

    @Test
    void loadsWordsIgnoringBlankAndInvalidLines() throws IOException {
        Path file = dir.resolve("palabras.txt");
        Files.writeString(file, "palabra\n\n  casa  \ncanción\n123\n", StandardCharsets.UTF_8);
        assertEquals(List.of("palabra", "casa"), new WordRepository(file).loadWords());
    }

    @Test
    void missingWordsFileGivesMessage() {
        IOException e = assertThrows(IOException.class,
                () -> new WordRepository(dir.resolve("palabras.txt")).pickRandomWord());
        assertTrue(e.getMessage().contains("No se encontró"));
    }

    @Test
    void emptyWordsFileGivesMessage() throws IOException {
        Path file = dir.resolve("palabras.txt");
        Files.writeString(file, "\n  \n");
        IOException e = assertThrows(IOException.class, () -> new WordRepository(file).pickRandomWord());
        assertTrue(e.getMessage().contains("vacío"));
    }

    // ------------------------------------------------------------ historial.txt

    @Test
    void historyThatDoesNotExistIsEmpty() throws IOException {
        HistoryRepository repo = new HistoryRepository(dir.resolve("historial.txt"));
        assertFalse(repo.exists());
        assertTrue(repo.readAll().isEmpty());
    }

    @Test
    void appendKeepsPreviousLines() throws IOException {
        HistoryRepository repo = new HistoryRepository(dir.resolve("historial.txt"));
        repo.append(new GameRecord("Sara", "palabra", "Victoria", 2));
        repo.append(new GameRecord("Luis", "casa", "Derrota", 6));
        assertEquals(List.of("Sara,palabra,Victoria,2", "Luis,casa,Derrota,6"), repo.readAll());
    }

    @Test
    void appendDoesNotGlueToAnUnfinishedLastLine() throws IOException {
        Path file = dir.resolve("historial.txt");
        Files.writeString(file, "Ana,sol,Victoria,0");
        new HistoryRepository(file).append(new GameRecord("Sara", "palabra", "Victoria", 2));
        assertEquals(List.of("Ana,sol,Victoria,0", "Sara,palabra,Victoria,2"), new HistoryRepository(file).readAll());
    }

    @Test
    void recordFromFinishedGame() {
        HangmanGame game = new HangmanGame("ala");
        game.guess('x');
        game.guess('a');
        game.guess('l');
        assertEquals("Sara,ala,Victoria,1", GameRecord.fromGame("Sara", game).toLine());
    }

    // ------------------------------------------------------------ nombre

    @Test
    void validatesPlayerName() {
        assertNull(PlayerValidator.validate("Sara"));
        assertNotNull(PlayerValidator.validate(""));
        assertNotNull(PlayerValidator.validate("   "));
        assertNotNull(PlayerValidator.validate("Sara,Luis"));
    }
}
