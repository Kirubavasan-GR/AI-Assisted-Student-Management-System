import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RecommendationService {
    private final BookDAO bookDAO = new BookDAO();
    private final IssueBookDAO issueBookDAO = new IssueBookDAO();
    private final RecommendationDAO recommendationDAO = new RecommendationDAO();

    public List<Book> generateRecommendations(Student student) {
        Set<Book> recommendations = new LinkedHashSet<>();
        List<String> issuedCategories = issueBookDAO.getIssuedCategoriesByStudent(student.getStudentId());

        for (String category : issuedCategories) {
            recommendations.addAll(bookDAO.getAvailableBooksByCategory(category, student.getStudentId(), 3));
        }

        String departmentCategory = mapDepartmentToCategory(student.getDepartment());
        if (departmentCategory != null) {
            recommendations.addAll(bookDAO.getAvailableBooksByCategory(departmentCategory, student.getStudentId(), 3));
        }

        if (recommendations.isEmpty()) {
            recommendations.addAll(bookDAO.getAvailableBooksByCategory("Programming", student.getStudentId(), 5));
        }

        for (Book book : recommendations) {
            recommendationDAO.saveRecommendation(student.getStudentId(), book.getBookId());
        }

        return List.copyOf(recommendations);
    }

    private String mapDepartmentToCategory(String department) {
        if (department == null) {
            return null;
        }

        return switch (department.toUpperCase(Locale.ROOT)) {
            case "IT", "CSE" -> "Java";
            case "ECE" -> "Programming";
            default -> "Programming";
        };
    }
}
