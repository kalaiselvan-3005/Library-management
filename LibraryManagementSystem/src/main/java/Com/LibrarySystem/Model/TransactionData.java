package Com.LibrarySystem.Model;

import java.util.List;

import Com.LibrarySystem.DTO.BorrowBookDTO;
import jakarta.validation.constraints.NotNull;

public class TransactionData {
	@NotNull(message = "Books Should not be null")
	private List<BorrowBookDTO> books;
	@NotNull(message = "member Id should not be null")
	private Long memberId;

	@NotNull
	public List<BorrowBookDTO> getBooks() {
		return books;
	}

	public void setBooks(List<BorrowBookDTO> books) {
		this.books = books;
	}

	public Long getMemberId() {
		return memberId;
	}

	public void setMemberId(Long memberId) {
		this.memberId = memberId;
	}
}
