# Library Management System (Java Swing + Excel Database)

A Java-based desktop Library Management System built with **Java Swing**, **Maven**, and **Apache POI** using an **Excel (`.xlsx`) workbook** as the database.

## Technologies Used
- **Java 17+** — Main programming language
- **Java Swing** — Desktop Graphical User Interface (GUI)
- **Apache POI (`poi-ooxml`)** — Excel (`.xlsx`) database read/write
- **Maven** — Build and dependency management

## Excel Database (`data/library_data.xlsx`)
On first launch, the application automatically creates `data/library_data.xlsx` with 4 sheets and sample seed data:
- `Admins` (default login: `admin` / `admin123`)
- `Books` (10 sample books with barcodes `BK1001`–`BK1010`)
- `Students` (5 sample students)
- `Issues` (sample returned, overdue, and due-soon records)

> **Note:** Close `data/library_data.xlsx` in Microsoft Excel before performing writes from the app so Windows does not lock the file.

## Modules & Key Innovations

### Role-Based Entry & Student Portal
- **Role Selection (`RoleSelectionFrame`)**: Choose between **Admin / Librarian** and **Student / Member**.
- **Student Registration & Login (`StudentAuthFrame`)**: Students can register a new account (saved to the `Students` sheet in `data/library_data.xlsx`) or log in using their USN/Email and password (seeded students default to `student123`).
- **Student Dashboard (`StudentDashboardFrame`)**: Modern dashboard scoped strictly to the logged-in student:
  - **Browse & Search Books** (`StudentBrowsePanel`, read-only with category & availability filters)
  - **Recommended For You** (`StudentRecommendationsPanel`)
  - **My Borrowed Books & Fines** (`StudentLoansPanel`)
  - **Borrowing History** (`StudentHistoryPanel`)

### Admin / Librarian Panel
1. **Admin Login** (`LoginFrame`)
2. **Book Management** (`BookPanel`)
3. **Student Management** (`StudentPanel`)
4. **Book Issue and Return** (`IssueReturnPanel`)
5. **Book Search** (`SearchPanel`)
6. **Fine and Reminder Management** (`FineReminderPanel`)

### Three Key Innovations
1. **Smart Barcode Scanning:** Scan a book barcode (USB scanner acting as keyboard + `Enter`, or click **Simulate Scan**) in the *Issue & Return* tab to auto-select the book and check availability.
2. **Intelligent Book Recommendation:** Analyzes a student's past borrowing history (`RecommendationService`) to recommend available books from their preferred categories/authors.
3. **Automated Fine & Reminder System:** Automatically calculates overdue fines (Rs. 5/day) and displays live overdue / due-soon alerts in the dashboard banner and *Fines & Reminders* tab (`FineReminderService`).

## How to Build and Run
```bash
mvn clean compile
mvn exec:java
```
