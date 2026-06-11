package library;

import java.time.LocalDate;

/**
 * Represents a single book in the library.
 * Holds bibliographic data plus loan state (borrower and due date).
 */
public class Book {

    private final int id;
    private final String title;
    private final String author;
    private final String isbn;
    private final int year;

    private BookStatus status;
    private String borrowedBy;
    private LocalDate dueDate;

    public Book(int id, String title, String author, String isbn, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.year = year;
        this.status = BookStatus.AVAILABLE;
    }

    /** Marks the book as borrowed by the given member for {@code loanDays} days. */
    public void borrow(String memberName, int loanDays) {
        this.status = BookStatus.BORROWED;
        this.borrowedBy = memberName;
        this.dueDate = LocalDate.now().plusDays(loanDays);
    }

    /** Marks the book as returned and clears loan information. */
    public void giveBack() {
        this.status = BookStatus.AVAILABLE;
        this.borrowedBy = null;
        this.dueDate = null;
    }

    /** A book is overdue if it is borrowed and today is past its due date. */
    public boolean isOverdue() {
        return status == BookStatus.BORROWED
                && dueDate != null
                && LocalDate.now().isAfter(dueDate);
    }

    // ---------- CSV persistence ----------

    /** Serializes the book to a single semicolon-separated line. */
    public String toCsv() {
        return String.join(";",
                String.valueOf(id),
                title,
                author,
                isbn,
                String.valueOf(year),
                status.name(),
                borrowedBy == null ? "" : borrowedBy,
                dueDate == null ? "" : dueDate.toString());
    }

    /** Parses a book from a line produced by {@link #toCsv()}. */
    public static Book fromCsv(String line) {
        String[] p = line.split(";", -1);
        Book book = new Book(Integer.parseInt(p[0]), p[1], p[2], p[3], Integer.parseInt(p[4]));
        book.status = BookStatus.valueOf(p[5]);
        book.borrowedBy = p[6].isEmpty() ? null : p[6];
        book.dueDate = p[7].isEmpty() ? null : LocalDate.parse(p[7]);
        return book;
    }

    // ---------- Getters ----------

    public int getId()              { return id; }
    public String getTitle()        { return title; }
    public String getAuthor()       { return author; }
    public String getIsbn()         { return isbn; }
    public int getYear()            { return year; }
    public BookStatus getStatus()   { return status; }
    public String getBorrowedBy()   { return borrowedBy; }
    public LocalDate getDueDate()   { return dueDate; }

    @Override
    public String toString() {
        String line = String.format("#%-3d %-32s %-22s %-16s %-5d [%s]",
                id, title, author, isbn, year, status);
        if (status == BookStatus.BORROWED) {
            line += String.format(" -> %s, due %s%s",
                    borrowedBy, dueDate, isOverdue() ? "  ** OVERDUE **" : "");
        }
        return line;
    }
}
