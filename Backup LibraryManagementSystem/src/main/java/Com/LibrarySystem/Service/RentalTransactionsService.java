package Com.LibrarySystem.Service;

import java.time.LocalDate;
import java.util.List;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DTO.AlertDTO;
import Com.LibrarySystem.DTO.BookReturnRequest;
import Com.LibrarySystem.Model.TransactionData;

public interface RentalTransactionsService {

	public APIResponse<String> borrowBooks(TransactionData transactionData);

	public APIResponse<?> getRentedBooksByDate(Long memberId,LocalDate transactionDate);

	public APIResponse<?> getNotReturnedBooks();

	public APIResponse<?> getTop3FavoriteAuthorsBooks(Long memberId);

	public APIResponse<?> getTransactionById(Long transactionId);

	public List<AlertDTO> Before3DaysbookReturnAlert();

	public APIResponse<?> getTransactionpdf();

	public APIResponse<?> returnBooks(List<BookReturnRequest> returnBooksRequest);

	public APIResponse<?> getAllTransactions( int length, int start,String order,
			Long memberId, String search,String bookRentalStatus);
}
