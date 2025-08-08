package Com.LibrarySystem.DTO;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class BookDTO {

	private Long bookId;
	
	private Long bookIdentity;

	@NotNull(message = "Title must not be null.")
	@NotBlank(message = "Tittle should not be empty")
	@Size(min = 1, max = 30, message = "Title must be between 1 and 30 characters.")
	private String title;

	@NotNull(message = "Language must not be null.")
	@NotBlank(message = "language should not be empty")
	@Size(min = 1, max = 30, message = "Language must be between 1 and 30 characters.")
	private String language;

	@NotBlank(message = "Authour name should not be empty")
	@Size(min = 5, max = 30, message = "Author name must be between 1 and 30 characters.")
	@Pattern(regexp = "^[a-zA-Z\\s]*$", message = "Author name must only contain letters and spaces.")
	private String author;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM-dd-yyyy")
	private LocalDate bookRegistrationDate;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM-dd-yyyy")
	private LocalDate bookDeletedDate;

	private Integer totalCount;

	private String bookStatus = "Available";

	private Integer borrowedCount = 0;

	public BookDTO() {
	}

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public Integer getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(Integer totalCount) {
		this.totalCount = totalCount;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public LocalDate getBookRegistrationDate() {
		return bookRegistrationDate;
	}

	public void setBookRegistrationDate(LocalDate bookRegistrationDate) {
		this.bookRegistrationDate = bookRegistrationDate;
	}

	public LocalDate getBookDeletedDate() {
		return bookDeletedDate;
	}

	public void setBookDeletedDate(LocalDate bookDeletedDate) {
		this.bookDeletedDate = bookDeletedDate;
	}

	public String getBookStatus() {
		return bookStatus;
	}

	public void setBookStatus(String bookStatus) {
		this.bookStatus = bookStatus;
	}

	public Integer getBorrowedCount() {
		return borrowedCount;
	}

	public void setBorrowedCount(Integer borrowedCount) {
		this.borrowedCount = borrowedCount;
	}

	public void setAvailable(boolean isAvailable) {
		// TODO Auto-generated method stub
		
	}

	public Long getBookIdentity() {
		return bookIdentity;
	}

	public void setBookIdentity(Long bookIdentity) {
		this.bookIdentity = bookIdentity;
	}

	public BookDTO(Long bookId, Long bookIdentity,
			@NotNull(message = "Title must not be null.") @NotBlank(message = "Tittle should not be empty") @Size(min = 1, max = 30, message = "Title must be between 1 and 30 characters.") String title,
			@NotNull(message = "Language must not be null.") @NotBlank(message = "language should not be empty") @Size(min = 1, max = 30, message = "Language must be between 1 and 30 characters.") String language,
			@NotBlank(message = "Authour name should not be empty") @Size(min = 5, max = 30, message = "Author name must be between 1 and 30 characters.") @Pattern(regexp = "^[a-zA-Z\\s]*$", message = "Author name must only contain letters and spaces.") String author,
			LocalDate bookRegistrationDate, LocalDate bookDeletedDate, Integer totalCount, String bookStatus,
			Integer borrowedCount) {
		super();
		this.bookId = bookId;
		this.bookIdentity = bookIdentity;
		this.title = title;
		this.language = language;
		this.author = author;
		this.bookRegistrationDate = bookRegistrationDate;
		this.bookDeletedDate = bookDeletedDate;
		this.totalCount = totalCount;
		this.bookStatus = bookStatus;
		this.borrowedCount = borrowedCount;
	}
}

//data recquired:
//
//1.BookId 
//2.title
//3.Language
//4.Author
//5.BookRegistrationDate (system date)
//6.BookDeletedDate
//7.Book status (Borrowed or Available or deleted)
//8.borrowed-count
//
//Functionalities for admin
//
//*Add new Book
//*fetch Book by id,title,author
//*update book as deleted
//*Update book status
//*most borrowed-books
//*fetch Available books
//*fetch Borrowed Books