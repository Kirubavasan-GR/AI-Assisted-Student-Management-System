import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final StudentDAO studentDAO = new StudentDAO();
    private static final BookDAO bookDAO = new BookDAO();
    private static final IssueBookDAO issueBookDAO = new IssueBookDAO();
    private static final ReturnBookDAO returnBookDAO = new ReturnBookDAO();
    private static final RecommendationService recommendationService = new RecommendationService();
    private static final Scanner scanner = new Scanner(System.in);

    private static Student loggedInStudent;

    public static void main(String[] args) {
        System.out.println("=== AI-Assisted Student Library Management System ===");
        DBConnection.testConnection();

        boolean running = true;
        while (running) {
            if (loggedInStudent == null) {
                running = handleLoginMenu();
            } else {
                running = handleStudentMenu();
            }
        }

        scanner.close();
    }

    private static boolean handleLoginMenu() {
        System.out.println();
        System.out.println("1. Student Login");
        System.out.println("2. View All Students (Demo)");
        System.out.println("3. Exit");
        int choice = readInt("Enter your choice: ");

        return switch (choice) {
            case 1 -> {
                studentLogin();
                yield true;
            }
            case 2 -> {
                viewAllStudents();
                yield true;
            }
            case 3 -> {
                System.out.println("Exiting application. Goodbye!");
                yield false;
            }
            default -> {
                System.out.println("Invalid choice.");
                yield true;
            }
        };
    }

    private static boolean handleStudentMenu() {
        System.out.println();
        System.out.println("Welcome, " + loggedInStudent.getName() + "!");
        System.out.println("1. Search Books");
        System.out.println("2. Issue Book");
        System.out.println("3. AI Recommendation");
        System.out.println("4. Return Book");
        System.out.println("5. AI Chatbot");
        System.out.println("6. My Issued Books");
        System.out.println("7. Logout");
        int choice = readInt("Enter your choice: ");

        switch (choice) {
            case 1 -> searchBooks();
            case 2 -> issueBook();
            case 3 -> showRecommendations();
            case 4 -> returnBook();
            case 5 -> openChatbot();
            case 6 -> viewMyIssuedBooks();
            case 7 -> logout();
            default -> System.out.println("Invalid choice.");
        }

        return true;
    }

    private static void studentLogin() {
        System.out.println("\n--- Student Login ---");
        System.out.println("1. Login by Student ID");
        System.out.println("2. Login by Email");
        int choice = readInt("Enter login option: ");

        Student student = null;
        if (choice == 1) {
            int studentId = readInt("Enter Student ID: ");
            student = studentDAO.findById(studentId);
        } else if (choice == 2) {
            String email = readLine("Enter Email: ");
            student = studentDAO.findByEmail(email);
        } else {
            System.out.println("Invalid login option.");
            return;
        }

        if (student == null) {
            System.out.println("Login failed. Student not found.");
        } else {
            loggedInStudent = student;
            System.out.println("Login successful!");
        }
    }

    private static void logout() {
        loggedInStudent = null;
        System.out.println("Logged out successfully.");
    }

    private static void viewAllStudents() {
        System.out.println("\n--- Students ---");
        List<Student> students = studentDAO.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.printf("%-4s %-15s %-10s %-4s %-25s %s%n",
                "ID", "Name", "Dept", "Year", "Email", "Phone");
        System.out.println("-".repeat(85));
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private static void searchBooks() {
        System.out.println("\n--- Search Books ---");
        System.out.println("1. Search by Title");
        System.out.println("2. Search by Category");
        System.out.println("3. View All Books");
        int choice = readInt("Enter search option: ");

        List<Book> books;
        if (choice == 1) {
            String keyword = readLine("Enter book title keyword: ");
            books = bookDAO.searchByTitle(keyword);
        } else if (choice == 2) {
            String category = readLine("Enter category (e.g. Java): ");
            books = bookDAO.searchByCategory(category);
        } else if (choice == 3) {
            books = bookDAO.getAllBooks();
        } else {
            System.out.println("Invalid search option.");
            return;
        }

        printBooks(books);
    }

    private static void issueBook() {
        System.out.println("\n--- Issue Book ---");
        printBooks(bookDAO.getAllBooks());

        int bookId = readInt("Enter Book ID to issue: ");
        Book book = bookDAO.findById(bookId);

        if (book == null) {
            System.out.println("Book not found.");
            return;
        }

        if (book.getAvailableQuantity() <= 0) {
            System.out.println("This book is not available right now.");
            return;
        }

        if (issueBookDAO.issueBook(loggedInStudent.getStudentId(), bookId)) {
            System.out.println("Book issued successfully. Due date: "
                    + LocalDate.now().plusDays(14));
        } else {
            System.out.println("Failed to issue book.");
        }
    }

    private static void showRecommendations() {
        System.out.println("\n--- AI Book Recommendations ---");
        List<Book> recommendations = recommendationService.generateRecommendations(loggedInStudent);

        if (recommendations.isEmpty()) {
            System.out.println("No recommendations available at the moment.");
            return;
        }

        System.out.println("Recommended for you based on your department and reading history:");
        printBooks(recommendations);
    }

    private static void returnBook() {
        System.out.println("\n--- Return Book ---");
        List<IssueBook> activeIssues = issueBookDAO.getActiveIssuesByStudent(loggedInStudent.getStudentId());

        if (activeIssues.isEmpty()) {
            System.out.println("You have no books to return.");
            return;
        }

        System.out.println("Your active issues:");
        for (IssueBook issue : activeIssues) {
            System.out.println(issue);
        }

        int issueId = readInt("Enter Issue ID to return: ");
        IssueBook issue = issueBookDAO.findActiveIssueById(issueId);

        if (issue == null || issue.getStudentId() != loggedInStudent.getStudentId()) {
            System.out.println("Invalid issue ID.");
            return;
        }

        LocalDate returnDate = LocalDate.now();
        double estimatedFine = ReturnBookDAO.calculateFine(issue.getDueDate(), returnDate);

        ReturnBook result = returnBookDAO.returnBook(issueId, returnDate);
        if (result == null) {
            System.out.println("Failed to return book.");
            return;
        }

        System.out.println("Book returned successfully on " + returnDate + ".");
        if (estimatedFine > 0) {
            System.out.printf("Fine amount: Rs. %.2f (%d day(s) overdue at Rs. %.0f/day)%n",
                    result.getFineAmount(),
                    java.time.temporal.ChronoUnit.DAYS.between(issue.getDueDate(), returnDate),
                    ReturnBookDAO.FINE_PER_DAY);
        } else {
            System.out.println("No fine. Returned on time.");
        }
    }

    private static void openChatbot() {
        System.out.println("\n--- AI Library Chatbot ---");
        System.out.println("Type 'exit' to go back. Try: Show Java books | My due date?");
        LibraryChatbot chatbot = new LibraryChatbot(loggedInStudent);

        while (true) {
            String query = readLine("You: ");
            if (query.equalsIgnoreCase("exit")) {
                break;
            }

            System.out.println("Bot:");
            System.out.println(chatbot.respond(query));
        }
    }

    private static void viewMyIssuedBooks() {
        System.out.println("\n--- My Issued Books ---");
        List<IssueBook> issues = issueBookDAO.getActiveIssuesByStudent(loggedInStudent.getStudentId());

        if (issues.isEmpty()) {
            System.out.println("No active issues.");
            return;
        }

        for (IssueBook issue : issues) {
            System.out.println(issue);
        }
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        System.out.printf("%-4s %-30s %-20s %-12s %s%n",
                "ID", "Title", "Author", "Category", "Available");
        System.out.println("-".repeat(85));
        for (Book book : books) {
            System.out.println(book);
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
