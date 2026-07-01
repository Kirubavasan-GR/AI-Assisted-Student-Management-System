import java.time.format.DateTimeFormatter;
import java.util.List;

public class LibraryChatbot {
    private final BookDAO bookDAO = new BookDAO();
    private final IssueBookDAO issueBookDAO = new IssueBookDAO();
    private final Student loggedInStudent;

    public LibraryChatbot(Student loggedInStudent) {
        this.loggedInStudent = loggedInStudent;
    }

    public String respond(String query) {
        String normalized = query.toLowerCase().trim();

        if (normalized.contains("java") && (normalized.contains("book") || normalized.contains("show"))) {
            return formatBookList("Available Java Books", bookDAO.searchByCategory("Java"));
        }

        if (normalized.contains("due date") || normalized.contains("when is my due")) {
            return formatDueDateResponse();
        }

        if (normalized.contains("my book") || normalized.contains("issued book")) {
            return formatIssuedBooks();
        }

        if (normalized.contains("search") || normalized.contains("find book")) {
            String keyword = extractKeyword(normalized, "search", "find book");
            if (keyword.isEmpty()) {
                return "Please tell me what book to search for. Example: search Clean Code";
            }
            return formatBookList("Search Results", bookDAO.searchByTitle(keyword));
        }

        if (normalized.contains("help")) {
            return """
                    I can help you with:
                    - Show Java books
                    - My due date?
                    - My issued books
                    - Search Clean Code
                    """;
        }

        return "Sorry, I didn't understand that. Type 'help' to see what I can do.";
    }

    private String formatDueDateResponse() {
        var dueDate = issueBookDAO.getNearestDueDate(loggedInStudent.getStudentId());
        if (dueDate == null) {
            return "You have no active book issues right now.";
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy");
        return "Your due date is " + dueDate.format(formatter) + ".";
    }

    private String formatIssuedBooks() {
        List<IssueBook> issues = issueBookDAO.getActiveIssuesByStudent(loggedInStudent.getStudentId());
        if (issues.isEmpty()) {
            return "You have no books currently issued.";
        }

        StringBuilder response = new StringBuilder("Your issued books:\n");
        for (int i = 0; i < issues.size(); i++) {
            response.append(i + 1).append(". ").append(issues.get(i).getBookTitle())
                    .append(" (Due: ").append(issues.get(i).getDueDate()).append(")\n");
        }
        return response.toString().trim();
    }

    private String formatBookList(String heading, List<Book> books) {
        if (books.isEmpty()) {
            return "No books found.";
        }

        StringBuilder response = new StringBuilder(heading).append(":\n");
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            response.append(i + 1).append(". ").append(book.getTitle());
            if (book.getAvailableQuantity() <= 0) {
                response.append(" (Not available)");
            }
            response.append("\n");
        }
        return response.toString().trim();
    }

    private String extractKeyword(String normalized, String... triggers) {
        String keyword = normalized;
        for (String trigger : triggers) {
            keyword = keyword.replace(trigger, "");
        }
        return keyword.replace("book", "").replace("for", "").trim();
    }
}
