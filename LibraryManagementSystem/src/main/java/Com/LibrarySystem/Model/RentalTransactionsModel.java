package Com.LibrarySystem.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "Library_rental_transactions")
public class RentalTransactionsModel {
	@Id
	@Column(name = "transaction_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long transactionId;

	@ManyToOne
	@JoinColumn(name = "member_fk_id")
	private MemberEntity member;

	@ManyToOne
	@JoinColumn(name = "book_fk_id")
	private BookModel book;

	@Column(name = "book_quantity")
	private int quantity;

	@Column(name = "borrowed_date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate borrowedDate;

	@Column(name = "returnDue_date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate returnDueDate;

	@Column(name = "actualReturned_Date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private Date actualReturnedDate;

	@Column(name = "bookRental_status")
	private String bookRentalStatus;

	@Column(name = "book_returnedCount")
	private long bookReturnedCount;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	@Column(name = "updated_date")
	private LocalDateTime updatedDate;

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

	public Long getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(Long transactionId) {
		this.transactionId = transactionId;
	}

	public MemberEntity getMember() {
		return member;
	}

	public void setMember(MemberEntity member) {
		this.member = member;
	}

	public BookModel getBook() {
		return book;
	}

	public void setBook(BookModel book) {
		this.book = book;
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

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public long getBookReturnedCount() {
		return bookReturnedCount;
	}

	public void setBookReturnedCount(long bookReturnedCount) {
		this.bookReturnedCount = bookReturnedCount;
	}

	public RentalTransactionsModel(Long transactionId, MemberEntity member, BookModel book, int quantity,
			LocalDate borrowedDate, LocalDate returnDueDate, Date actualReturnedDate, String bookRentalStatus,
			LocalDateTime createdDate, LocalDateTime updatedDate) {
		super();
		this.transactionId = transactionId;
		this.member = member;
		this.book = book;
		this.quantity = quantity;
		this.borrowedDate = borrowedDate;
		this.returnDueDate = returnDueDate;
		this.actualReturnedDate = actualReturnedDate;
		this.bookRentalStatus = bookRentalStatus;
		this.createdDate = createdDate;
		this.updatedDate = updatedDate;
	}

	public RentalTransactionsModel() {
	}

}
