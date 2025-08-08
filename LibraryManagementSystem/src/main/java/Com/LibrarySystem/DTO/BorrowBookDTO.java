package Com.LibrarySystem.DTO;

import java.time.LocalDate;

import Com.LibrarySystem.Validation.FutureDate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BorrowBookDTO {
	@NotNull(message = "book id should not be null")
    private Long bookId; 
	@NotNull(message = "Quantity Must not be null")
	@Positive(message = "Quantity Should be possitive")
    private Integer quantity;
	@NotNull(message = "ReturnDue Date should not be in Null")
	@FutureDate(message = "Return Due Date should be future !")
    private LocalDate returnDueDate; 

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getReturnDueDate() {
        return returnDueDate;
    }

    public void setReturnDueDate(LocalDate returnDueDate) {
        this.returnDueDate = returnDueDate;
    }
}
