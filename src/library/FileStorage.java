package library;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists the library to a semicolon-separated CSV file,
 * so the data survives application restarts.
 */
public class FileStorage {

    private static final String HEADER = "id;title;author;isbn;year;status;borrowedBy;dueDate";

    private final Path file;

    public FileStorage(String path) {
        this.file = Paths.get(path);
    }

    /** Writes all books to disk (creates parent directories if needed). */
    public void save(List<Book> books) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            List<String> lines = new ArrayList<>();
            lines.add(HEADER);
            for (Book b : books) {
                lines.add(b.toCsv());
            }
            Files.write(file, lines);
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    /** Reads all books from disk. Returns an empty list if the file does not exist. */
    public List<Book> load() {
        List<Book> books = new ArrayList<>();
        if (!Files.exists(file)) {
            return books;
        }
        try {
            List<String> lines = Files.readAllLines(file);
            for (int i = 1; i < lines.size(); i++) {   // skip header
                String line = lines.get(i).trim();
                if (!line.isEmpty()) {
                    books.add(Book.fromCsv(line));
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load data: " + e.getMessage());
        }
        return books;
    }
}
