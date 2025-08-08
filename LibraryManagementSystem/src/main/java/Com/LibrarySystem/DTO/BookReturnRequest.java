package Com.LibrarySystem.DTO;
import jakarta.validation.constraints.NotNull;

public class BookReturnRequest {
	@NotNull(message = "Book Id should not be Null")
    private Long bookId;

	@NotNull(message = "quantity Id should not be Null")
    private Long quantity;

	@NotNull(message = "Tranasaction Id should not be Null")
    private Long transactionId;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

	public Long getQuantity() {
		return quantity;
	}

	public void setQuantity(Long quantity) {
		this.quantity = quantity;
	}
    
}
