package Com.LibrarySystem.DAO;

import java.util.List;
import java.util.Map;

import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.Model.BookModel;

public interface BookDAO {


	public void addNewBook(BookModel bookModel);

	public BookDTO getBookById(Long bookId);

	public void deleteBook(Long bookId);

	void updateBookStatus(String bookStatus, Long bookId, int updatedStockCount);

	List<BookDTO> getAllBooksPdf();

	public List<BookDTO> getBookByStatus(String bookStatus);

	public void updateBookDetails(BookModel existingBook);

	public Map<String, Object> getAllBooks(int start, Integer length, String search, String order,String bookAvailablityFilter);

	public BookModel getBookByIdForTransaction(Long book);

	public BookDTO getMostBorrowedBook();

	public boolean isBookIdExists(long bookID);

	public List<BookDTO> getBookByFields(String searchColumn, String searchValue);

	public BookModel getBookByIdForUpdate(Long bookId);

	public Long getMaxIdentity();

	public List<BookDTO> getTopBooks();
}
