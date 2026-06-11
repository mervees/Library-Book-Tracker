# 📚 Library Book Tracker

A simple, clean **Java console application** for tracking library books — add, search, borrow, return and delete books, with automatic **CSV persistence** and **overdue detection**. Zero external dependencies: just the JDK.

![Borrow & Statistics demo](images/demo_borrow.png)

## ✨ Features

- ➕ **Add / delete books** with title, author, ISBN and year
- 📋 **List** the whole collection in a formatted table
- 🔍 **Search** by title, author or ISBN (case-insensitive)
- 📤 **Borrow** — assigns the member and an automatic due date (14-day loan period)
- 📥 **Return** — with a friendly warning if the book came back late
- ⏰ **Overdue detection** — late books are flagged `** OVERDUE **` everywhere they appear
- 📊 **Statistics** — totals, available/borrowed counts and the full overdue list
- 💾 **Auto-save** — every change is persisted to `data/library_data.csv`, so data survives restarts
- ✅ **Self-contained test suite** — 19 tests, no JUnit or external frameworks needed

## 🏗️ Architecture

```mermaid
classDiagram
    class LibraryApp {
        -Library library
        -FileStorage storage
        +main(String[] args)
        -run()
    }
    class Library {
        -List~Book~ books
        +addBook(title, author, isbn, year) Book
        +removeBook(id) boolean
        +search(query) List~Book~
        +borrowBook(id, member) boolean
        +returnBook(id) boolean
        +getOverdueBooks() List~Book~
        +countByStatus(status) long
    }
    class Book {
        -int id
        -String title
        -String author
        -String isbn
        -int year
        -BookStatus status
        -String borrowedBy
        -LocalDate dueDate
        +borrow(member, loanDays)
        +giveBack()
        +isOverdue() boolean
        +toCsv() String
        +fromCsv(line)$ Book
    }
    class FileStorage {
        -Path file
        +save(List~Book~)
        +load() List~Book~
    }
    class BookStatus {
        <<enumeration>>
        AVAILABLE
        BORROWED
    }
    LibraryApp --> Library : uses
    LibraryApp --> FileStorage : persists with
    Library "1" o-- "*" Book : manages
    Book --> BookStatus : has
    FileStorage ..> Book : serializes
```

Clean separation of concerns: **`Book`** (model) · **`Library`** (business logic) · **`FileStorage`** (persistence) · **`LibraryApp`** (console UI).

## 🚀 How to Run

Requires **JDK 17+** (uses switch expressions).

```bash
git clone https://github.com/mervees/Library-Book-Tracker.git
cd Library-Book-Tracker

# Linux / macOS
./run.sh

# Windows
run.bat

# or manually:
javac -d out src/library/*.java
java -cp out library.LibraryApp
```

The app starts with 8 sample books in `data/library_data.csv` — including one already-overdue loan so you can see the overdue flow immediately.

## 🖥️ Demo

### Listing the collection

![List books demo](images/demo_list.png)

### Borrowing a book & viewing statistics

See the screenshot at the top — borrowing book `#3` instantly assigns a 14-day due date, and the statistics screen flags `Clean Code` as overdue.

## ✅ Tests

A minimal, dependency-free test suite covers adding, searching, borrow/return rules, CSV round-trips and deletion:

```bash
javac -d out src/library/*.java
java -cp out library.LibraryTest
```

![Test suite](images/tests.png)

## 📂 Project Structure

```
Library-Book-Tracker/
├── src/library/
│   ├── Book.java           # Model: data + loan state + CSV (de)serialization
│   ├── BookStatus.java     # Enum: AVAILABLE / BORROWED
│   ├── Library.java        # Business logic: CRUD, search, borrow/return, stats
│   ├── FileStorage.java    # CSV persistence layer
│   ├── LibraryApp.java     # Console UI (menu loop)
│   └── LibraryTest.java    # 19 framework-free tests
├── data/library_data.csv   # Sample data (auto-updated by the app)
├── images/                 # README screenshots
├── run.sh / run.bat
└── README.md
```

## 💡 Possible Extensions

Member management as its own entity, loan history log, fine calculation for overdue days, JSON/SQLite storage backends, or a JavaFX/Swing GUI on top of the same `Library` service.
