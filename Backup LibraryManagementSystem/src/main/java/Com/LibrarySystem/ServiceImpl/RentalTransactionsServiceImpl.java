package Com.LibrarySystem.ServiceImpl;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DAO.BookDAO;
import Com.LibrarySystem.DAO.MemberDAO;
import Com.LibrarySystem.DAO.RentalTransactionsDAO;
import Com.LibrarySystem.DTO.AlertDTO;
import Com.LibrarySystem.DTO.BooReturnStatusENUM;
import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.DTO.BookReturnRequest;
import Com.LibrarySystem.DTO.BookReturnStatus;
import Com.LibrarySystem.DTO.BorrowBookDTO;
import Com.LibrarySystem.DTO.PDFReportDTO;
import Com.LibrarySystem.DTO.RentalTransactionConverter;
import Com.LibrarySystem.DTO.RentalTransactionDTO;
import Com.LibrarySystem.DTO.ResponseStatus;
import Com.LibrarySystem.DTO.TransactionAllPaginationDTO;
import Com.LibrarySystem.EncryptorDecryptor.EncryptionDecryption;
import Com.LibrarySystem.Model.BookModel;
import Com.LibrarySystem.Model.MemberEntity;
import Com.LibrarySystem.Model.RentalTransactionsModel;
import Com.LibrarySystem.Model.TransactionData;
import Com.LibrarySystem.Scheduler.MailService;
import Com.LibrarySystem.Scheduler.PdfGenrator;
import Com.LibrarySystem.Service.RentalTransactionsService;

@Service
public class RentalTransactionsServiceImpl implements RentalTransactionsService {
	
	private static final String BOOK_BORROWED="Borrowed";
	
	private static final String BOOK_NOT_AVAILABLE="Borrowed"; 
	
	private static final String BOOK_AVAILABLE="Available";
	
	private static final String MEMBER_IN_ACTIVE="active";
	
	private static final String MEMBER_IN_DEACTIVE="Available";

	private static final String MEMBER_IN_DELETED="deleted";
	
	private static final String BOOKS_RETURNED="Returned";
	
	private static final String BOOKS_NOT_RETURNED="Borrowed"; 

	
	@Autowired
	private RentalTransactionsDAO rentalTransactionsDAO;

	@Autowired
	private MemberDAO memberDao;

	@Autowired
	private BookDAO bookDao;

	@Autowired
	private MailService mailservice;

	@Autowired
	private RentalTransactionConverter rentalTransactionConverter;


	@Autowired
	private PdfGenrator pdf;

	EncryptionDecryption encryptanddecrypt = new EncryptionDecryption("abcdefghijklmnr");

	@Override
	public APIResponse<String> borrowBooks(TransactionData borrowBooksDetails) {
	    MemberEntity memberEntity = memberDao.findMemberById(borrowBooksDetails.getMemberId());
	    if (memberEntity == null) {
	        return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "Member not found");
	    }

	    if (memberEntity.getMemberShipStatus().equalsIgnoreCase(MEMBER_IN_DELETED)) {
	        return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "The Member Account has been deleted by admin");
	    }

	    if (!memberEntity.getMemberShipStatus().equalsIgnoreCase(MEMBER_IN_ACTIVE)) {
	        return new APIResponse<>(HttpStatus.EXPECTATION_FAILED, ResponseStatus.FAILURE, "The member is not active. Contact admin!");
	    }

	    StringBuilder bookDetails = new StringBuilder();
	    
	    boolean isAnyBookUnavailable = false;
	    StringBuilder unavailableBooks = new StringBuilder();  

	    for (BorrowBookDTO borrowBookDTO : borrowBooksDetails.getBooks()) {
	        BookModel borrowBookModel = bookDao.getBookByIdForTransaction(borrowBookDTO.getBookId());
	        if (borrowBookModel == null) {
	            return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "Book with ID " + borrowBookDTO.getBookId() + " not found");
	        }

	        if (!borrowBookDTO.getReturnDueDate().isAfter(LocalDate.now()) && borrowBookDTO.getQuantity() > 0) {
	            return new APIResponse<String>(HttpStatus.OK, ResponseStatus.FAILURE, "Kindly provide valid future return Due Date or valid quantity !");
	        }

	        if (borrowBookModel.getBookStatus().equalsIgnoreCase(MEMBER_IN_DELETED)) {
	            return new APIResponse<>(HttpStatus.CONFLICT, ResponseStatus.FAILURE, "Book is deleted by admin");
	        }

	        if (borrowBookModel.getAvailableStockCount() < borrowBookDTO.getQuantity()) {
	            isAnyBookUnavailable = true;
	            unavailableBooks
	                            .append(" Book ID: ").append(borrowBookDTO.getBookId())
	                            .append(" Available Stock: ").append(borrowBookModel.getAvailableStockCount())
	                            .append(" Requested Quantity: ").append(borrowBookDTO.getQuantity());
	        }
	    }

	    if (isAnyBookUnavailable) {
	        return new APIResponse<>(HttpStatus.EXPECTATION_FAILED, ResponseStatus.FAILURE, 
	            "One or more books are not available due to insufficient quantity. Please check the details below: " 
	            + unavailableBooks.toString());
	    }

	    for (BorrowBookDTO borrowBookDTO : borrowBooksDetails.getBooks()) {
	        BookModel borrowBookModel = bookDao.getBookByIdForTransaction(borrowBookDTO.getBookId());
	        
	        RentalTransactionDTO rentalTransactionDTO = new RentalTransactionDTO();
	        rentalTransactionDTO.setMemberId(borrowBooksDetails.getMemberId());
	        rentalTransactionDTO.setBookId(borrowBookDTO.getBookId());
	        rentalTransactionDTO.setBorrowedDate(LocalDate.now());

	        LocalDate returnDate = borrowBookDTO.getReturnDueDate();
	        Date returnDueDate = java.sql.Date.valueOf(returnDate);
	        rentalTransactionDTO.setReturnDueDate(returnDate);

	        rentalTransactionDTO.setBookRentalStatus(BOOK_BORROWED);
	        rentalTransactionDTO.setQuantity(borrowBookDTO.getQuantity());

	        RentalTransactionsModel rentalTransactionModel = rentalTransactionConverter.prepareRentalTransactionModel(rentalTransactionDTO);
	        rentalTransactionModel.setCreatedDate(LocalDateTime.now());
	        rentalTransactionsDAO.saveTransactions(rentalTransactionModel);
	        
	        borrowBookModel.setAvailableStockCount(borrowBookModel.getAvailableStockCount() - borrowBookDTO.getQuantity());
	        if (borrowBookModel.getAvailableStockCount() <= 0) {
	            borrowBookModel.setBookStatus(BOOK_NOT_AVAILABLE);
	        }
	        bookDao.updateBookStatus(borrowBookModel.getBookStatus(), borrowBookModel.getBookId(), borrowBookModel.getAvailableStockCount());
	        
	        long transactionId = rentalTransactionModel.getTransactionId();
	        bookDetails.append("\nTransaction ID : ").append(transactionId).append("\nBook Title: ")
	                .append(borrowBookModel.getTitle()).append("\nBook ID: ").append(borrowBookModel.getBookId())
	                .append("\nQuantity Borrowed: ").append(borrowBookDTO.getQuantity())
	                .append("\nReturn Due Date: ").append(returnDate)
	                .append("\n-----------------------------------------------\n");
	    }

	    String email = encryptanddecrypt.decrypt(memberEntity.getMemberEmail());
	    mailservice.bookBorrowedAlertMail(email, bookDetails.toString());

	    try {
	        pdf.generateTransactionData(memberEntity, bookDetails);
	    } catch (IOException e) {
	        e.printStackTrace();
	    }

	    try {
	        return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Books borrowed successfully");
	    } catch (Exception e) {
	        e.printStackTrace();
	        return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Something wrong while processing your request");
	    }
	}


	@Override
	public APIResponse<?> returnBooks(List<BookReturnRequest> returnBooksRequest) {
	    List<BookReturnStatus> bookReturnStatus = new ArrayList<>();
	    boolean isAnyBookProcessed = false;

	    for (BookReturnRequest returnBookRequest : returnBooksRequest) {
	        RentalTransactionDTO rentalTransactionDTO = rentalTransactionsDAO.getTransactionById(returnBookRequest.getTransactionId());

	        if (rentalTransactionDTO == null) {
	            return new APIResponse<>(HttpStatus.NOT_FOUND,ResponseStatus.FAILURE , "No active rental transaction found with ID: " + returnBookRequest.getTransactionId());
	        }

	        if (BOOKS_RETURNED.equalsIgnoreCase(rentalTransactionDTO.getBookRentalStatus())) {
	            continue;
	        }

	        if (!BOOKS_NOT_RETURNED.equalsIgnoreCase(rentalTransactionDTO.getBookRentalStatus())) {
	            return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "The book cannot be returned because no books borrowed");
	        }

	        BookModel book = bookDao.getBookByIdForTransaction(returnBookRequest.getBookId());

	        if (rentalTransactionDTO.getMemberId() == null || book == null) {
	            return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Invalid transaction or book data.");
	        }

	        if (book.getTotalStock() == book.getAvailableStockCount()) {
	            continue;
	        }

	        if (returnBookRequest.getQuantity() > rentalTransactionDTO.getQuantity() - rentalTransactionDTO.getBookReturnedQuantity()) {
	            long returnQuantity = rentalTransactionDTO.getQuantity() - rentalTransactionDTO.getBookReturnedQuantity();
	            return new APIResponse<>(HttpStatus.EXPECTATION_FAILED, ResponseStatus.FAILURE, "Returned quantity exceeds the borrowed quantity. You must return " + returnQuantity);
	        }

	        if (book.getAvailableStockCount() != book.getTotalStock()) {
	            int updatedStockCount = (int) (book.getAvailableStockCount() + returnBookRequest.getQuantity());
	            book.setAvailableStockCount(updatedStockCount);

	            int updatedBorrowedStockCount = (int) (book.getBorrowedBooksCount() - returnBookRequest.getQuantity());
	            book.setBorrowedBooksCount(updatedBorrowedStockCount);

	            if (updatedBorrowedStockCount == 0) {
	                book.setBookStatus(BOOK_AVAILABLE);
	            } else {
	                book.setBookStatus(BOOK_BORROWED);
	            }
	            
	            bookDao.updateBookStatus(book.getBookStatus(), book.getBookId(), updatedStockCount);

	            BookReturnStatus returnStatus = new BookReturnStatus(returnBookRequest.getTransactionId(), returnBookRequest.getBookId(), updatedStockCount, BooReturnStatusENUM.SUCCESS);
	            bookReturnStatus.add(returnStatus);
	            isAnyBookProcessed = true;

	            long currentReturnedCount = rentalTransactionDTO.getBookReturnedQuantity();
	            long updatedReturnedCount = currentReturnedCount + returnBookRequest.getQuantity();
	            
	            rentalTransactionsDAO.updateReturnedCount(returnBookRequest.getTransactionId(), updatedReturnedCount);

	            if (updatedReturnedCount == rentalTransactionDTO.getQuantity()) {
	                rentalTransactionsDAO.updateRentalTransactionDetails(returnBookRequest.getTransactionId(), BOOKS_RETURNED, new Date());
	            } else {
	                rentalTransactionsDAO.updateRentalTransactionDetails(returnBookRequest.getTransactionId(), BOOKS_NOT_RETURNED, new Date());
	            }
	        } else {
	            return new APIResponse<>(HttpStatus.OK, ResponseStatus.Information, "All books have already been returned for transaction Id: " + rentalTransactionDTO.getTransactionId());
	        }
	    }

	    if (!isAnyBookProcessed) {
	        return new APIResponse<>(HttpStatus.OK,  ResponseStatus.Information, "No books were returned because all are already returned.");
	    }

	    return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, bookReturnStatus);
	}


	
	@Override
	public APIResponse<?> getRentedBooksByDate(Long memberId, LocalDate transactionDate) {
	    MemberEntity memberEntity = memberDao.findMemberById(memberId);
	    
	    DateTimeFormatter Dateformat=DateTimeFormatter.ofPattern("MM-dd-yyyy");
	    String formatedDate=transactionDate.format(Dateformat);
	    if (memberEntity != null) {
	        List<RentalTransactionDTO> rentalTransactionDTO = rentalTransactionsDAO.getRentedBooksByDate(memberId, transactionDate);

	        if (rentalTransactionDTO.isEmpty()) {
	            return new APIResponse<>(HttpStatus.NOT_FOUND,ResponseStatus.No_Data_Found, "No books borrowed on this date : "+formatedDate);
	        }

	        return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, rentalTransactionDTO);
	    } else {
	        return new APIResponse<>(HttpStatus.NOT_FOUND,ResponseStatus.FAILURE, "No member found with this ID: " + memberId);
	    }
	}


	@Override
	public APIResponse<?> getNotReturnedBooks() {
		List<RentalTransactionDTO> rentalTransactionDTO = rentalTransactionsDAO.getNotReturnedTransactionDetails();

		Set<Long> processedMemberIds = new HashSet<>();

		if (rentalTransactionDTO != null && !rentalTransactionDTO.isEmpty()) {
			for (RentalTransactionDTO transactionDTO : rentalTransactionDTO) {
				Long memberId = transactionDTO.getMemberId();
				if (memberId != null) {
					try {
						MemberEntity memberEntity = memberDao.findMemberById(memberId);
						if (memberEntity != null) {
							if (!processedMemberIds.contains(memberEntity.getMemberId())) {
								processedMemberIds.add(memberEntity.getMemberId());
							}
						}
					} catch (Exception e) {
						System.out.println("Error during decryption: " + e.getMessage());
					}
				}
			}
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.Not_Returned_Books, rentalTransactionDTO);
		} else {
			return new APIResponse<>(HttpStatus.NOT_FOUND,ResponseStatus.FAILURE, "No books to be returned Today");
		}
	}	
	public APIResponse<?> getTop3FavoriteAuthorsBooks(Long memberId) {
	    if (memberId == null) {
	        List<BookDTO> topBooks = bookDao.getTopBooks();
	        return new APIResponse<>(HttpStatus.OK, ResponseStatus.Overall_TopBooks, topBooks);
	    }

	    MemberEntity memberEntity = memberDao.findMemberById(memberId);

	    if (memberEntity == null) {
	        return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "No member found with ID: " + memberId);
	    }

	    List<BookDTO> topBooksForTheMemberDTO = rentalTransactionsDAO.getTop3FavoriteBooks(memberId);

	    if (topBooksForTheMemberDTO == null || topBooksForTheMemberDTO.isEmpty()) {
	        return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Member has not borrowed or returned any book yet!");
	    }
	    return new APIResponse<>(HttpStatus.OK, ResponseStatus.Top_3_favorite_books_for_member, topBooksForTheMemberDTO);
	}


	@Override
	public APIResponse<?> getTransactionById(Long transactionId) {
		RentalTransactionDTO rentalTransactionDTO = rentalTransactionsDAO.getTransactionById(transactionId);
		System.out.println("converted model to dto");
		if (rentalTransactionDTO != null) {
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, rentalTransactionDTO);
		} else {
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.FAILURE ,
					"No Transaction has been found with this Id : " + transactionId);
		}
	}

	@Override
	public List<AlertDTO> Before3DaysbookReturnAlert() {
		return rentalTransactionsDAO.getTransactionDetailsReturnBookBefofore3Days();
	}

	@Override
	public APIResponse<?> getAllTransactions( int length, int start,String order,
			Long memberId, String search,String bookRentalStatus) {
		Map<String, Object> allTransactions = rentalTransactionsDAO.getAllTransaction( length,  start, order,
				 memberId,  search, bookRentalStatus);
		List<TransactionAllPaginationDTO> rentalTransactionDTO = (List<TransactionAllPaginationDTO>) allTransactions.get("data");
		if (rentalTransactionDTO == null || rentalTransactionDTO.isEmpty()) {
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.FAILURE, "No data found");
		}
		Map<String, Object> response = new HashMap<>();
		response.put("totalRecords", allTransactions.get("totalRecords"));
		response.put("fetchedRecords", allTransactions.get("fetchedRecords"));
		response.put("data", rentalTransactionDTO);
		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, response);
	}

	@Override
	public APIResponse<?> getTransactionpdf() {
		System.out.println("from service");
		List<PDFReportDTO> rentalTransactionDTO = rentalTransactionsDAO.getAllTransactionPDF();
		try {
			pdf.generateAllTransactionsPdf(rentalTransactionDTO);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Transactions PDF Successfully Generated");
	}

}
