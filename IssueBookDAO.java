import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IssueBookDAO {
    private static final int LOAN_DAYS = 14;

    public boolean issueBook(int studentId, int bookId) {
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(LOAN_DAYS);
        String sql = "INSERT INTO issue_books (student_id, book_id, issue_date, due_date) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            BookDAO bookDAO = new BookDAO();
            if (!bookDAO.decrementAvailableQuantity(bookId)) {
                connection.rollback();
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, studentId);
                statement.setInt(2, bookId);
                statement.setDate(3, Date.valueOf(issueDate));
                statement.setDate(4, Date.valueOf(dueDate));

                if (statement.executeUpdate() <= 0) {
                    connection.rollback();
                    return false;
                }
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            System.out.println("Error issuing book: " + e.getMessage());
            return false;
        }
    }

    public List<IssueBook> getActiveIssuesByStudent(int studentId) {
        List<IssueBook> issues = new ArrayList<>();
        String sql = """
                SELECT ib.issue_id, ib.student_id, ib.book_id, ib.issue_date, ib.due_date, b.title
                FROM issue_books ib
                JOIN books b ON ib.book_id = b.book_id
                LEFT JOIN return_books rb ON ib.issue_id = rb.issue_id
                WHERE ib.student_id = ? AND rb.return_id IS NULL
                ORDER BY ib.due_date
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    issues.add(mapIssue(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching active issues: " + e.getMessage());
        }

        return issues;
    }

    public IssueBook findActiveIssueById(int issueId) {
        String sql = """
                SELECT ib.issue_id, ib.student_id, ib.book_id, ib.issue_date, ib.due_date, b.title
                FROM issue_books ib
                JOIN books b ON ib.book_id = b.book_id
                LEFT JOIN return_books rb ON ib.issue_id = rb.issue_id
                WHERE ib.issue_id = ? AND rb.return_id IS NULL
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, issueId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapIssue(resultSet);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding issue: " + e.getMessage());
        }

        return null;
    }

    public LocalDate getNearestDueDate(int studentId) {
        String sql = """
                SELECT MIN(ib.due_date) AS due_date
                FROM issue_books ib
                LEFT JOIN return_books rb ON ib.issue_id = rb.issue_id
                WHERE ib.student_id = ? AND rb.return_id IS NULL
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Date dueDate = resultSet.getDate("due_date");
                    if (dueDate != null) {
                        return dueDate.toLocalDate();
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching due date: " + e.getMessage());
        }

        return null;
    }

    public List<String> getIssuedCategoriesByStudent(int studentId) {
        List<String> categories = new ArrayList<>();
        String sql = """
                SELECT DISTINCT b.category
                FROM issue_books ib
                JOIN books b ON ib.book_id = b.book_id
                WHERE ib.student_id = ?
                ORDER BY b.category
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    categories.add(resultSet.getString("category"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching issued categories: " + e.getMessage());
        }

        return categories;
    }

    private IssueBook mapIssue(ResultSet resultSet) throws SQLException {
        return new IssueBook(
                resultSet.getInt("issue_id"),
                resultSet.getInt("student_id"),
                resultSet.getInt("book_id"),
                resultSet.getDate("issue_date").toLocalDate(),
                resultSet.getDate("due_date").toLocalDate(),
                resultSet.getString("title")
        );
    }
}
