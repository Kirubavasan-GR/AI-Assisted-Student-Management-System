import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecommendationDAO {

    public boolean saveRecommendation(int studentId, int bookId) {
        String sql = "INSERT INTO recommendations (student_id, book_id, recommended_date) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, bookId);
            statement.setDate(3, Date.valueOf(LocalDate.now()));

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving recommendation: " + e.getMessage());
            return false;
        }
    }

    public List<Recommendation> getRecommendationsByStudent(int studentId) {
        List<Recommendation> recommendations = new ArrayList<>();
        String sql = """
                SELECT r.recommendation_id, r.student_id, r.book_id, r.recommended_date,
                       b.title, b.author, b.category
                FROM recommendations r
                JOIN books b ON r.book_id = b.book_id
                WHERE r.student_id = ?
                ORDER BY r.recommended_date DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    recommendations.add(new Recommendation(
                            resultSet.getInt("recommendation_id"),
                            resultSet.getInt("student_id"),
                            resultSet.getInt("book_id"),
                            resultSet.getDate("recommended_date").toLocalDate(),
                            resultSet.getString("title"),
                            resultSet.getString("author"),
                            resultSet.getString("category")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching recommendations: " + e.getMessage());
        }

        return recommendations;
    }
}
