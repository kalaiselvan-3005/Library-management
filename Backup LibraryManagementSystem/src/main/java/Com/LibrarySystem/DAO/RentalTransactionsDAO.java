package Com.LibrarySystem.DAO;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import Com.LibrarySystem.DTO.AlertDTO;
import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.DTO.PDFReportDTO;
import Com.LibrarySystem.DTO.RentalTransactionDTO;
import Com.LibrarySystem.Model.RentalTransactionsModel;

public interface RentalTransactionsDAO {

	void saveTransactions(RentalTransactionsModel transaction);

	void updateBookStatus(Long bookId, String status);

	void updateRentalTransactionDetails(Long rentalTransactionId, String status, Date actualReturnedDate);

	List<RentalTransactionsModel> getNotReturnedBooks();

	List<BookDTO> getTop3FavoriteBooks(Long memberId);

	RentalTransactionDTO getTransactionById(Long transactionId);

	List<AlertDTO> getTransactionDetailsReturnBookBefofore3Days();

	List<PDFReportDTO> getAllTransactionPDF();
	
	public List<RentalTransactionDTO> getRentedBooksByDate(Long memberId,LocalDate borrowedDate);

	List<RentalTransactionDTO> getNotReturnedTransactionDetails();

	RentalTransactionDTO getTransactionDetails(Long transactionId);

	RentalTransactionsModel loadTransactionById(Long rentalTransactionId);

	Map<String, Object> getAllTransaction(int length, int start, String order, Long memberId, String search,
			String filter);

	void updateReturnedCount(Long transactionId, long newreturnedcount);


}
