package Com.LibrarySystem.Service;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DTO.BookDTO;

public interface BookService {

	public APIResponse<?> addNewBook(BookDTO bookModel);

	public APIResponse<?> getBookById(Long bookId);

	public APIResponse<?> deleteBook(Long bookId);

//	public APIResponse<?> updateBookStatus(Long bookId,String bookStatus);

	public APIResponse<?> getMostBorrowedBook();

	public APIResponse< ?> getBookByStatus(String bookStatus);

	public APIResponse<?> getAllBooksPDF();

	APIResponse<?> getAllBooks(Integer length, int start, String order, String search,String bookAvailablityFilter);

	public APIResponse<?> getBookByFields(String searchColumn, String searchValue);

	APIResponse<?> updateBookDetails(BookDTO updateBookDTO);


}
