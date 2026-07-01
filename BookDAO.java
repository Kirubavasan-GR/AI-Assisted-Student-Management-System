import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT book_id, title, author, category, quantity, available_quantity FROM books ORDER BY book_id";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                books.add(mapBook(resultSet));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching books: " + e.getMessage());
        }

        return books;
    }

    public Book findById(int bookId) {
        String sql = "SELECT book_id, title, author, category, quantity, available_quantity FROM books WHERE book_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapBook(resultSet);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding book: " + e.getMessage());
        }

        return null;
    }

    public List<Book> searchByTitle(String keyword) {
        List<Book> books = new ArrayList<>();
        String sql = """
                SELECT book_id, title, author, category, quantity, available_quantity
                FROM books
                WHERE title LIKE ?
                ORDER BY title
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapBook(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching books: " + e.getMessage());
        }

        return books;
    }

    public List<Book> searchByCategory(String category) {
        List<Book> books = new ArrayList<>();
        String sql = """
                SELECT book_id, title, author, category, quantity, available_quantity
                FROM books
                WHERE category LIKE ?
                ORDER BY title
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + category + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapBook(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching books by category: " + e.getMessage());
        }

        return books;
    }

    public List<Book> getAvailableBooksByCategory(String category, int excludeStudentId, int limit) {
        List<Book> books = new ArrayList<>();
        String sql = """
                SELECT b.book_id, b.title, b.author, b.category, b.quantity, b.available_quantity
                FROM books b
                WHERE b.category LIKE ?
                  AND b.available_quantity > 0
                  AND b.book_id NOT IN (
                      SELECT ib.book_id FROM issue_books ib
                      LEFT JOIN return_books rb ON ib.issue_id = rb.issue_id
                      WHERE ib.student_id = ? AND rb.return_id IS NULL
                  )
                ORDER BY b.title
                LIMIT ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + category + "%");
            statement.setInt(2, excludeStudentId);
            statement.setInt(3, limit);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapBook(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching recommended books: " + e.getMessage());
        }

        return books;
    }

    public boolean decrementAvailableQuantity(int bookId) {
        String sql = "UPDATE books SET available_quantity = available_quantity - 1 WHERE book_id = ? AND available_quantity > 0";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating book quantity: " + e.getMessage());
            return false;
        }
    }

    public boolean incrementAvailableQuantity(int bookId) {
        String sql = "UPDATE books SET available_quantity = available_quantity + 1 WHERE book_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating book quantity: " + e.getMessage());
            return false;
        }
    }

    private Book mapBook(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getInt("book_id"),
                resultSet.getString("title"),
                resultSet.getString("author"),
                resultSet.getString("category"),
                resultSet.getInt("quantity"),
                resultSet.getInt("available_quantity")
        );
    }
}
