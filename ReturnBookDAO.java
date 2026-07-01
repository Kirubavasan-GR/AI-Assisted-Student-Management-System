import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReturnBookDAO {
    public static final double FINE_PER_DAY = 10.0;

    public ReturnBook returnBook(int issueId, LocalDate returnDate) {
        IssueBookDAO issueBookDAO = new IssueBookDAO();
        IssueBook issue = issueBookDAO.findActiveIssueById(issueId);

        if (issue == null) {
            return null;
        }

        double fineAmount = calculateFine(issue.getDueDate(), returnDate);
        String sql = "INSERT INTO return_books (issue_id, return_date, fine_amount) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, issueId);
                statement.setDate(2, Date.valueOf(returnDate));
                statement.setDouble(3, fineAmount);

                if (statement.executeUpdate() <= 0) {
                    connection.rollback();
                    return null;
                }
            }

            BookDAO bookDAO = new BookDAO();
            if (!bookDAO.incrementAvailableQuantity(issue.getBookId())) {
                connection.rollback();
                return null;
            }

            connection.commit();
            return new ReturnBook(issueId, returnDate, fineAmount);
        } catch (SQLException e) {
            System.out.println("Error returning book: " + e.getMessage());
            return null;
        }
    }

    public static double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (!returnDate.isAfter(dueDate)) {
            return 0.0;
        }

        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        return overdueDays * FINE_PER_DAY;
    }
}
