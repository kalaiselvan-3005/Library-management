package Com.LibrarySystem.Model;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "Library_books")
public class BookModel {

	@Id
	@Column(name = "book_id")
	private Long bookId;
	
	@Column(name = "book_identity")
	private Long bookIdentity;

	@Column(name = "book_title")
	private String title;

	@Column(name = "book_language")
	private String language;

	@Column(name = "author_name")
	private String author;

	@Column(name = "book_registration_date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate bookRegistrationDate;

	@Column(name = "book_deleted_date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate bookDeletedDate;

	@Column(name = "book_status", columnDefinition = "VARCHAR(20) DEFAULT 'Available'")
	private String bookStatus = "Available";

	@Column(name = "book_borrowed_count")
	private Integer borrowedCount = 0;

	@JsonIgnore
	@OneToMany(mappedBy = "book")
	private List<RentalTransactionsModel> rentalTransactionsModels;

	@Column(name = "book_total_count", columnDefinition = "VARCHAR(255) DEFAULT 1 ")
	private Integer totalStock;

	@Column(name = "book_available_count")
	private Integer availableStockCount;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	@Column(name = "updated_date")
	private LocalDateTime updatedDate;
		
	@Column(name = "borrowed_books_count", columnDefinition = "INT DEFAULT 0")
	private Integer borrowedBooksCount = 0;

	public Integer getBorrowedBooksCount() {
		return borrowedBooksCount=0;
	}

	public void setBorrowedBooksCount(Integer borrowedBooksCount) {
		this.borrowedBooksCount = borrowedBooksCount;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public LocalDateTime getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(LocalDateTime updatedDate) {
		this.updatedDate = updatedDate;
	}

	public Integer getTotalStock() {
		return totalStock;
	}

	public void setTotalStock(Integer totalStock) {
		this.totalStock = totalStock;
	}

	public Integer getAvailableStockCount() {
		return availableStockCount;
	}

	public void setAvailableStockCount(Integer availableStockCount) {
		this.availableStockCount = availableStockCount;
	}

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

	public List<RentalTransactionsModel> getRentalTransactionsModels() {
		return rentalTransactionsModels;
	}

	public void setRentalTransactionsModels(List<RentalTransactionsModel> rentalTransactionsModels) {
		this.rentalTransactionsModels = rentalTransactionsModels;
	}

	public Long getBookIdentity() {
		return bookIdentity;
	}

	public void setBookIdentity(Long bookIdentity) {
		this.bookIdentity = bookIdentity;
	}

	public BookModel() {
	}

	public BookModel(Long bookId, Long bookIdentity, String title, String language, String author,
			LocalDate bookRegistrationDate, LocalDate bookDeletedDate, String bookStatus, Integer borrowedCount,
			List<RentalTransactionsModel> rentalTransactionsModels, Integer totalStock, Integer availableStockCount,
			LocalDateTime createdDate, LocalDateTime updatedDate, Integer borrowedBooksCount) {
		super();
		this.bookId = bookId;
		this.bookIdentity = bookIdentity;
		this.title = title;
		this.language = language;
		this.author = author;
		this.bookRegistrationDate = bookRegistrationDate;
		this.bookDeletedDate = bookDeletedDate;
		this.bookStatus = bookStatus;
		this.borrowedCount = borrowedCount;
		this.rentalTransactionsModels = rentalTransactionsModels;
		this.totalStock = totalStock;
		this.availableStockCount = availableStockCount;
		this.createdDate = createdDate;
		this.updatedDate = updatedDate;
		this.borrowedBooksCount = borrowedBooksCount;
	}


}
