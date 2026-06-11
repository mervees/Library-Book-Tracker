package library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Core service of the application.
 * Manages the book collection and enforces the business rules.
 */
public class Library {

    /** Default loan period in days. */
    public static final int LOAN_DAYS = 14;

    private final List<Book> books = new ArrayList<>();
    private int nextId = 1;

    /** Adds a new book and assigns it the next free id. */
    public Book addBook(String title, String author, String isbn, int year) {
        Book book = new Book(nextId++, title, author, isbn, year);
        books.add(book);
        return book;
    }

    /** Removes a book by id. Returns {@code true} if a book was removed. */
    public boolean removeBook(int id) {
        return books.removeIf(b -> b.getId() == id);
    }

    public Optional<Book> findById(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst();
    }

    /** Case-insensitive search across title, author and ISBN. */
    public List<Book> search(String query) {
        String q = query.toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q)
                        || b.getAuthor().toLowerCase().contains(q)
                        || b.getIsbn().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    /**
     * Borrows an available book for the given member.
     * @return {@code true} on success, {@code false} if the book
     *         does not exist or is already borrowed.
     */
    public boolean borrowBook(int id, String memberName) {
        Optional<Book> book = findById(id);
        if (book.isEmpty() || book.get().getStatus() != BookStatus.AVAILABLE) {
            return false;
        }
        book.get().borrow(memberName, LOAN_DAYS);
        return true;
    }

    /**
     * Returns a borrowed book.
     * @return {@code true} on success, {@code false} if the book
     *         does not exist or is not currently borrowed.
     */
    public boolean returnBook(int id) {
        Optional<Book> book = findById(id);
        if (book.isEmpty() || book.get().getStatus() != BookStatus.BORROWED) {
            return false;
        }
        book.get().giveBack();
        return true;
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Book> getOverdueBooks() {
        return books.stream().filter(Book::isOverdue).collect(Collectors.toList());
    }

    public long countByStatus(BookStatus status) {
        return books.stream().filter(b -> b.getStatus() == status).count();
    }

    /** Replaces the collection with books loaded from storage. */
    void loadBooks(List<Book> loaded) {
        books.clear();
        books.addAll(loaded);
        nextId = books.stream().mapToInt(Book::getId).max().orElse(0) + 1;
    }
}
