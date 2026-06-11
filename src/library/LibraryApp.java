package library;

import java.util.List;
import java.util.Scanner;

/**
 * Console user interface for the Library Book Tracker.
 * Data is loaded on startup and auto-saved after every change.
 */
public class LibraryApp {

    private static final String DATA_FILE = "data/library_data.csv";

    private final Library library = new Library();
    private final FileStorage storage = new FileStorage(DATA_FILE);
    private final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        new LibraryApp().run();
    }

    private void run() {
        library.loadBooks(storage.load());

        System.out.println("================================================");
        System.out.println("            LIBRARY BOOK TRACKER");
        System.out.println("================================================");
        System.out.println("Loaded " + library.getAllBooks().size() + " book(s) from " + DATA_FILE);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1" -> addBook();
                case "2" -> listBooks();
                case "3" -> searchBooks();
                case "4" -> borrowBook();
                case "5" -> returnBook();
                case "6" -> deleteBook();
                case "7" -> showStats();
                case "0" -> running = false;
                default  -> System.out.println("Invalid choice, please try again.");
            }
        }
        storage.save(library.getAllBooks());
        System.out.println("Data saved. Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("------------------------------------------------");
        System.out.println(" 1) Add book          5) Return book");
        System.out.println(" 2) List all books    6) Delete book");
        System.out.println(" 3) Search            7) Statistics");
        System.out.println(" 4) Borrow book       0) Save & Exit");
        System.out.println("------------------------------------------------");
        System.out.print("Choice: ");
    }

    // ---------- Menu actions ----------

    private void addBook() {
        String title  = prompt("Title    : ");
        String author = prompt("Author   : ");
        String isbn   = prompt("ISBN     : ");
        int year      = promptInt("Year     : ");
        Book book = library.addBook(title, author, isbn, year);
        persist();
        System.out.println("Added: " + book);
    }

    private void listBooks() {
        List<Book> all = library.getAllBooks();
        if (all.isEmpty()) {
            System.out.println("The library is empty.");
            return;
        }
        System.out.println();
        System.out.println("--- ALL BOOKS (" + all.size() + ") ---");
        all.forEach(System.out::println);
    }

    private void searchBooks() {
        String query = prompt("Search (title/author/ISBN): ");
        List<Book> results = library.search(query);
        if (results.isEmpty()) {
            System.out.println("No books match \"" + query + "\".");
        } else {
            System.out.println("--- " + results.size() + " RESULT(S) ---");
            results.forEach(System.out::println);
        }
    }

    private void borrowBook() {
        int id = promptInt("Book id     : ");
        String member = prompt("Member name : ");
        if (library.borrowBook(id, member)) {
            persist();
            Book book = library.findById(id).orElseThrow();
            System.out.println("Borrowed. Due date: " + book.getDueDate()
                    + " (" + Library.LOAN_DAYS + " days)");
        } else {
            System.out.println("Cannot borrow: book not found or already borrowed.");
        }
    }

    private void returnBook() {
        int id = promptInt("Book id: ");
        boolean wasOverdue = library.findById(id).map(Book::isOverdue).orElse(false);
        if (library.returnBook(id)) {
            persist();
            System.out.println(wasOverdue
                    ? "Returned - this book was OVERDUE, please remind the member."
                    : "Returned. Thank you!");
        } else {
            System.out.println("Cannot return: book not found or not borrowed.");
        }
    }

    private void deleteBook() {
        int id = promptInt("Book id to delete: ");
        if (library.removeBook(id)) {
            persist();
            System.out.println("Book #" + id + " deleted.");
        } else {
            System.out.println("No book with id " + id + ".");
        }
    }

    private void showStats() {
        List<Book> overdue = library.getOverdueBooks();
        System.out.println();
        System.out.println("--- STATISTICS ---");
        System.out.println("Total books     : " + library.getAllBooks().size());
        System.out.println("Available       : " + library.countByStatus(BookStatus.AVAILABLE));
        System.out.println("Borrowed        : " + library.countByStatus(BookStatus.BORROWED));
        System.out.println("Overdue         : " + overdue.size());
        if (!overdue.isEmpty()) {
            System.out.println();
            System.out.println("Overdue books:");
            overdue.forEach(b -> System.out.println("  " + b));
        }
    }

    // ---------- Input helpers ----------

    private String prompt(String label) {
        System.out.print(label);
        // ';' is the CSV delimiter, so it is not allowed inside fields
        return in.nextLine().trim().replace(";", ",");
    }

    private int promptInt(String label) {
        while (true) {
            try {
                return Integer.parseInt(prompt(label));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private void persist() {
        storage.save(library.getAllBooks());
    }
}
