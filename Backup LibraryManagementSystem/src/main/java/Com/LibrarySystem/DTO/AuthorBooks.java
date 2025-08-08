package Com.LibrarySystem.DTO;

public class AuthorBooks {
    private Long authorId;
    private Long rentalCount;
	public Long getAuthorId() {
		return authorId;
	}
	public void setAuthorId(Long authorId) {
		this.authorId = authorId;
	}
	public Long getRentalCount() {
		return rentalCount;
	}
	public void setRentalCount(Long rentalCount) {
		this.rentalCount = rentalCount;
	}
	public AuthorBooks(Long authorId, Long rentalCount) {
		super();
		this.authorId = authorId;
		this.rentalCount = rentalCount;
	}
}
