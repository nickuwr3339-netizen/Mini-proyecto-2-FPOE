package model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lee palabras.txt (una palabra por línea, en minúsculas y sin tildes).
 * Se vuelve a leer en cada partida, así los cambios al archivo se notan sin reiniciar la aplicación.
 */
public class WordRepository {

    private final Path file;
    private final Random random;

    public WordRepository(Path file) {
        this(file, new Random());
    }

    public WordRepository(Path file, Random random) {
        this.file = file;
        this.random = random;
    }

    /**
     * Lee todas las palabras válidas del archivo.
     * Se ignoran las líneas en blanco y las que tengan caracteres distintos de a-z o ñ.
     *
     * @throws IOException con un mensaje para el usuario si el archivo falta, no se puede leer
     *                     o no tiene palabras válidas
     */
    public List<String> loadWords() throws IOException {
        String fileName = file.getFileName().toString();
        // Files.exists() devuelve false también cuando no hay permiso para consultar el archivo.
        // Files.notExists() solo es true si es seguro que el archivo no existe.
        if (Files.notExists(file)) {
            Path folder = file.toAbsolutePath().getParent().getFileName();
            throw new IOException("No se encontró " + fileName + " en la carpeta «" + folder + "».");
        }

        List<String> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim().toLowerCase();
                if (!word.isEmpty() && isValidWord(word)) {
                    words.add(word);
                }
            }
        } catch (AccessDeniedException e) {
            throw new IOException("No se pudo leer " + fileName + ": acceso denegado.", e);
        } catch (IOException e) {
            throw new IOException("No se pudo leer " + fileName + ": " + e.getMessage(), e);
        }

        if (words.isEmpty()) {
            throw new IOException(fileName + " está vacío o no tiene palabras válidas.");
        }
        return words;
    }

    /** Lee el archivo y devuelve una palabra al azar. */
    public String pickRandomWord() throws IOException {
        List<String> words = loadWords();
        return words.get(random.nextInt(words.size()));
    }

    private static boolean isValidWord(String word) {
        for (char c : word.toCharArray()) {
            if (!HangmanGame.isValidLetter(c)) {
                return false;
            }
        }
        return true;
    }
}
