package Com.LibrarySystem.DTO;

public class BookAvailabilityDTO {
    private Long bookId;
    private String title;
    private boolean isAvailable;
	public Long getBookId() {
		return bookId;
	}
	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public boolean isAvailable() {
		return isAvailable;
	}
	public void setAvailable(boolean isAvailable) {
		this.isAvailable = isAvailable;
	}
	public BookAvailabilityDTO(Long bookId, String title, boolean isAvailable) {
		super();
		this.bookId = bookId;
		this.title = title;
		this.isAvailable = isAvailable;
	}
}
