package library;

/**
 * Minimal self-contained test suite - no external frameworks required.
 * Run with:  java -cp out library.LibraryTest
 * Exits with code 1 if any test fails.
 */
public class LibraryTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Library lib = new Library();

        // --- adding ---
        Book b1 = lib.addBook("Test Driven Development", "Kent Beck", "978-0321146533", 2002);
        Book b2 = lib.addBook("Refactoring", "Martin Fowler", "978-0134757599", 2018);
        check("addBook assigns incremental ids", b1.getId() == 1 && b2.getId() == 2);
        check("getAllBooks returns all books", lib.getAllBooks().size() == 2);

        // --- searching ---
        check("search matches title (case-insensitive)", lib.search("refactor").size() == 1);
        check("search matches author", lib.search("kent").size() == 1);
        check("search matches ISBN", lib.search("0134757599").size() == 1);
        check("search with no match is empty", lib.search("xyz").isEmpty());

        // --- borrowing ---
        check("borrow an available book", lib.borrowBook(b1.getId(), "Alice"));
        check("status becomes BORROWED", b1.getStatus() == BookStatus.BORROWED);
        check("due date is set", b1.getDueDate() != null);
        check("borrowed book cannot be borrowed again", !lib.borrowBook(b1.getId(), "Bob"));
        check("borrow unknown id fails", !lib.borrowBook(999, "Eve"));
        check("borrowed count is 1", lib.countByStatus(BookStatus.BORROWED) == 1);

        // --- returning ---
        check("return a borrowed book", lib.returnBook(b1.getId()));
        check("status back to AVAILABLE", b1.getStatus() == BookStatus.AVAILABLE);
        check("available book cannot be returned", !lib.returnBook(b1.getId()));

        // --- persistence (CSV round-trip) ---
        Book restored = Book.fromCsv(b2.toCsv());
        check("CSV round-trip keeps title", restored.getTitle().equals("Refactoring"));
        check("CSV round-trip keeps year", restored.getYear() == 2018);

        // --- deleting ---
        check("removeBook deletes by id", lib.removeBook(b1.getId()) && lib.getAllBooks().size() == 1);
        check("remove unknown id fails", !lib.removeBook(999));

        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        System.out.println((condition ? "[PASS] " : "[FAIL] ") + name);
        if (condition) passed++; else failed++;
    }
}
