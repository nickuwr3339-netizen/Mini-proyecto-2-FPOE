package model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda y lee historial.txt.
 */
public class HistoryRepository {

    private final Path file;

    public HistoryRepository(Path file) {
        this.file = file;
    }

    /**
     * Agrega una línea al final del archivo.
     * {@code new FileWriter(..., true)} abre en modo "append": no borra las líneas anteriores.
     * Si el archivo no existe, lo crea.
     *
     * @throws IOException con un mensaje para el usuario si no se puede escribir
     */
    public void append(GameRecord record) throws IOException {
        try {
            boolean needsLineBreak = lastLineIsUnfinished();
            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(file.toFile(), StandardCharsets.UTF_8, true))) {
                if (needsLineBreak) {
                    writer.newLine();
                }
                writer.write(record.toLine());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IOException("No se pudo guardar en " + file.getFileName() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Lee todas las líneas no vacías.
     *
     * @return lista vacía si el archivo todavía no existe
     */
    public List<String> readAll() throws IOException {
        List<String> lines = new ArrayList<>();
        // Solo "no hay partidas" si es seguro que el archivo no existe; si existe y no se puede leer, es un error.
        if (Files.notExists(file)) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (AccessDeniedException e) {
            throw new IOException("No se pudo leer " + file.getFileName() + ": acceso denegado.", e);
        } catch (IOException e) {
            throw new IOException("No se pudo leer " + file.getFileName() + ": " + e.getMessage(), e);
        }
        return lines;
    }

    public boolean exists() {
        return Files.exists(file);
    }

    /**
     * Si alguien editó el archivo a mano y la última línea no termina en salto de línea,
     * el nuevo registro quedaría pegado a ella. Esto lo detecta.
     */
    private boolean lastLineIsUnfinished() throws IOException {
        if (Files.notExists(file) || Files.size(file) == 0) {
            return false;
        }
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
            raf.seek(raf.length() - 1);
            return raf.read() != '\n';
        }
    }
}
