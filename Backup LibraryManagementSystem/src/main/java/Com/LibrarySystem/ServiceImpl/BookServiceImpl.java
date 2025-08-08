package Com.LibrarySystem.ServiceImpl;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DAO.BookDAO;
import Com.LibrarySystem.DTO.BookConverter;
import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.DTO.ResponseStatus;
import Com.LibrarySystem.Model.BookModel;
import Com.LibrarySystem.Scheduler.PdfGenrator;
import Com.LibrarySystem.Service.BookService;

@Service
public class BookServiceImpl implements BookService {
	
	private final static String BOOK_AVAILABLE="Available";
	
	private final static String BOOK_NOT_AVAILABLE="Borrowed";
	
	@Autowired
	private BookDAO bookDAO;

	@Autowired
	private BookConverter bookConvert;

	@Autowired
	private PdfGenrator pdfgenarator;

	@Override
	public APIResponse<?> addNewBook(BookDTO bookDTO) {
		try {
			bookDTO.setBookRegistrationDate(LocalDate.now());
			Long bookId = generateRandomBookId();
			bookDTO.setBookId(bookId);
			Long bookIdentity = bookIdentity();
			bookDTO.setBookIdentity(bookIdentity);
			BookModel bookModel = bookConvert.prepareBookModel(bookDTO);
			bookModel.setCreatedDate(LocalDateTime.now());
			if (bookDTO.getTotalCount() != null) {
				bookModel.setTotalStock(bookDTO.getTotalCount());
			} else {
				bookModel.setTotalStock(1);
			}
			if (bookModel.getAvailableStockCount() == null) {
				bookModel.setAvailableStockCount(bookModel.getTotalStock());
			}
			bookDAO.addNewBook(bookModel);
			
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS,
					"New book added successfully with this Book ID: " + bookModel.getBookId());

		} catch (Exception e) {
			e.printStackTrace();
			return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.FAILURE, "Could not add new book");
		}
	}

	private Long generateRandomBookId() {
		Random randomIdentity = new Random();
		long bookID = 100000 + randomIdentity.nextInt(900000);

		while (bookDAO.isBookIdExists(bookID)) {
			bookID = 100000 + randomIdentity.nextInt(900000);
		}

		return bookID;
	}

	private long bookIdentity() {
		Long currentMax = bookDAO.getMaxIdentity();
		return currentMax + 1;
	}

	@Override
	public APIResponse<?> getBookById(Long bookId) {
		BookDTO bookDTO = bookDAO.getBookById(bookId);
		
		if (bookDTO != null) {
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, bookDTO);
		} else {
			return new APIResponse<>(HttpStatus.NOT_FOUND,ResponseStatus.FAILURE, "No data found with this ID: " + bookId);
		}
	}

	@Override
	public APIResponse<?> deleteBook(Long bookId) {
		BookDTO bookDTO = bookDAO.getBookById(bookId);

		if (bookDTO == null) {
			return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "No book found with this id  : " + bookId);
		} else {
			bookDAO.deleteBook(bookId);
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Book Deleted Successfully !");
		}

	}

//	@Override
//	public APIResponse<?> updateBookStatus(Long bookId, String bookStatus) {
//		BookDTO bookDTO = bookDAO.getBookById(bookId);
//		if (bookDTO == null) {
//			return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "No book found with ID: " + bookId);
//		}
//		if (bookDTO.getBookStatus().equalsIgnoreCase(bookStatus)) {
//			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "The book is already " + bookStatus + "!");
//		} else if (bookDTO.getBookStatus().equalsIgnoreCase("deleted")) {
//			return new APIResponse<>(HttpStatus.CONFLICT, ResponseStatus.FAILURE,
//					"The book has been deleted by the admin and is not available.");
//		}
//		if (bookStatus.equalsIgnoreCase(BOOK_AVAILABLE)) {
//			bookDAO.updateBookStatus(bookStatus, bookId, 1);
//			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Book Status Updated Successfully");
//		} else if (bookStatus.equalsIgnoreCase(BORROWED)) {
//			bookDAO.updateBookStatus(bookStatus, bookId, -1);
//			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Book Status Updated Successfully");
//		}
//		return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE, "Invalid book status provided.");
//	}

	@Override
	public APIResponse<?> getMostBorrowedBook() {
		BookDTO mostBorrowedBookDTO = bookDAO.getMostBorrowedBook();
		if (mostBorrowedBookDTO != null) {
			
			return new APIResponse<>(HttpStatus.OK,ResponseStatus.SUCCESS, mostBorrowedBookDTO);
		} else {
			return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "No borrowed books found.");
		}
	}

	@Override
	public APIResponse<?> getAllBooks( Integer length, int start, String order, String search,String bookAvailablityFilter) {
	    Map<String, Object> mappedData = bookDAO.getAllBooks(start, length, search, order,bookAvailablityFilter);

	    if (mappedData == null || mappedData.isEmpty()) {
	        return new APIResponse<>(HttpStatus.OK,ResponseStatus.FAILURE, "No data found");
	    }
	    List<BookDTO> listOfBooks = (List<BookDTO>)mappedData.get("data");
	    
	    Map<String, Object> response = new HashMap<>();
	    response.put("totalRecords", mappedData.get("totalRecords"));
	    response.put("fetchedRecords", mappedData.get("fetchedRecords"));
	    response.put("data", (List<BookDTO>) mappedData.get("data"));
	    return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, response);
	}


	@Override
	public APIResponse<?> updateBookDetails(BookDTO updateBookDTO) {
		Long id = updateBookDTO.getBookId();
		if (id == null) {
			return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Book ID is required.");
		}
		BookModel existingBook = bookDAO.getBookByIdForUpdate(id);
		if (existingBook == null) {
			return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "Book not found with ID: " + id);
		}
		if (updateBookDTO.getTitle() != null && !updateBookDTO.getTitle().isEmpty()) {
			existingBook.setTitle(updateBookDTO.getTitle());
		}

		if (updateBookDTO.getLanguage() != null && !updateBookDTO.getLanguage().isEmpty()) {
			existingBook.setLanguage(updateBookDTO.getLanguage());
		}
		if (updateBookDTO.getAuthor() != null && !updateBookDTO.getAuthor().isEmpty()) {
			existingBook.setAuthor(updateBookDTO.getAuthor());
		}
		existingBook.setUpdatedDate(LocalDateTime.now());
		bookDAO.updateBookDetails(existingBook);
		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Book updated successfully");
	}

	@Override
	public APIResponse<?> getAllBooksPDF() {
		List<BookDTO> BookDTO = bookDAO.getAllBooksPdf();
		try {
			pdfgenarator.generateAllBooksPDF(BookDTO);
		} catch (IOException e) {
			e.printStackTrace();
		}

		return new APIResponse<>(HttpStatus.OK,ResponseStatus.SUCCESS, "Pdf Generated Successfully !");
	}

	public APIResponse<?> getBookByFields(String searchColumn, String searchValue) {
		try {
			List<BookDTO> bookDTO = bookDAO.getBookByFields(searchColumn, searchValue);
			if (bookDTO != null && !bookDTO.isEmpty()) {
				return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, bookDTO);
			} else {
				return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "No books found !");
			}
		} catch (IllegalArgumentException e) {
			return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE, e.getMessage());
		}
	}

	@Override
	public APIResponse<?> getBookByStatus(String bookStatus) {
		List<BookDTO> bookDTO = bookDAO.getBookByStatus(bookStatus);
		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, bookDTO);
	}

}