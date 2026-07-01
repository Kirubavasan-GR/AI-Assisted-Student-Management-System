import java.time.LocalDate;

public class Recommendation {
    private int recommendationId;
    private int studentId;
    private int bookId;
    private LocalDate recommendedDate;
    private String bookTitle;
    private String author;
    private String category;

    public Recommendation() {
    }

    public Recommendation(int studentId, int bookId, LocalDate recommendedDate) {
        this.studentId = studentId;
        this.bookId = bookId;
        this.recommendedDate = recommendedDate;
    }

    public Recommendation(int recommendationId, int studentId, int bookId,
                          LocalDate recommendedDate, String bookTitle, String author, String category) {
        this.recommendationId = recommendationId;
        this.studentId = studentId;
        this.bookId = bookId;
        this.recommendedDate = recommendedDate;
        this.bookTitle = bookTitle;
        this.author = author;
        this.category = category;
    }

    public int getRecommendationId() {
        return recommendationId;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getBookId() {
        return bookId;
    }

    public LocalDate getRecommendedDate() {
        return recommendedDate;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return String.format("%s by %s (%s) - Recommended on %s",
                bookTitle, author, category, recommendedDate);
    }
}
