package Com.LibrarySystem.DTO;

import java.time.LocalDate;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

public class TransactionAllPaginationDTO {
    
    private Long transactionId;
    private Long memberId;
    private Long bookId; 
    
    private String bookTittle;
    
    private int quantity;
    
    private long bookReturnedQuantity;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM-dd-yyyy")
    private LocalDate borrowedDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM-dd-yyyy")
    private LocalDate returnDueDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM-dd-yyyy")
    private Date actualReturnedDate;

    private String bookRentalStatus;
        
	public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDate getBorrowedDate() {
        return borrowedDate;
    }

    public void setBorrowedDate(LocalDate borrowedDate) {
        this.borrowedDate = borrowedDate;
    }

    public LocalDate getReturnDueDate() {
        return returnDueDate;
    }

    public void setReturnDueDate(LocalDate returnDueDate) {
        this.returnDueDate = returnDueDate;
    }

    public Date getActualReturnedDate() {
        return actualReturnedDate;
    }

    public void setActualReturnedDate(Date actualReturnedDate) {
        this.actualReturnedDate = actualReturnedDate;
    }

    public String getBookRentalStatus() {
        return bookRentalStatus;
    }

    public void setBookRentalStatus(String bookRentalStatus) {
        this.bookRentalStatus = bookRentalStatus;
    }

	public String getBookTittle() {
		return bookTittle;
	}

	public void setBookTittle(String bookTittle) {
		this.bookTittle = bookTittle;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public long getBookReturnedQuantity() {
		return bookReturnedQuantity;
	}

	public void setBookReturnedQuantity(long bookReturnedQuantity) {
		this.bookReturnedQuantity = bookReturnedQuantity;
	}
}
