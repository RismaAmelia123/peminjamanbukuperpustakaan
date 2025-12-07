package model;

import java.time.LocalDate;

public class Return {
    private int borrowId;
    private int memberId;
    private int bookId;
    private LocalDate returnDate;
    private double fineAmount;
    private String status; // 'returned' or 'overdue'
    
    // Constructors
    public Return() {}
    
    public Return(int borrowId, int memberId, int bookId, LocalDate returnDate, double fineAmount) {
        this.borrowId = borrowId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
        this.status = fineAmount > 0 ? "overdue" : "returned";
    }
    
    // Getters and Setters
    public int getBorrowId() {
        return borrowId;
    }
    
    public void setBorrowId(int borrowId) {
        this.borrowId = borrowId;
    }
    
    public int getMemberId() {
        return memberId;
    }
    
    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }
    
    public int getBookId() {
        return bookId;
    }
    
    public void setBookId(int bookId) {
        this.bookId = bookId;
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "Return{" +
                "borrowId=" + borrowId +
                ", memberId=" + memberId +
                ", bookId=" + bookId +
                ", returnDate=" + returnDate +
                ", fineAmount=" + fineAmount +
                ", status='" + status + '\'' +
                '}';
    }
}