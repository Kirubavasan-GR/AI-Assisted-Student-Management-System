import java.time.LocalDate;

public class ReturnBook {
    private int returnId;
    private int issueId;
    private LocalDate returnDate;
    private double fineAmount;

    public ReturnBook() {
    }

    public ReturnBook(int issueId, LocalDate returnDate, double fineAmount) {
        this.issueId = issueId;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public ReturnBook(int returnId, int issueId, LocalDate returnDate, double fineAmount) {
        this.returnId = returnId;
        this.issueId = issueId;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public int getReturnId() {
        return returnId;
    }

    public void setReturnId(int returnId) {
        this.returnId = returnId;
    }

    public int getIssueId() {
        return issueId;
    }

    public void setIssueId(int issueId) {
        this.issueId = issueId;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = fineAmount;
    }
}
