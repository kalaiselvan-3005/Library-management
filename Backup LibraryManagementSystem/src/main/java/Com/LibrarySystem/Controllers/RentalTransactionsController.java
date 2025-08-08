package Com.LibrarySystem.Controllers;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DTO.BookReturnRequest;
import Com.LibrarySystem.Model.TransactionData;
import Com.LibrarySystem.Service.RentalTransactionsService;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/RentalTransactions")
@Validated
public class RentalTransactionsController {
	@Autowired
	private RentalTransactionsService rentalTransactionsService;

	@RequestMapping(path = "/borrowBooks", method = RequestMethod.POST)
	public ResponseEntity<APIResponse<?>> borrowBooks(@Valid @RequestBody TransactionData transactionData) {
		APIResponse<String> response = rentalTransactionsService.borrowBooks(transactionData);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/returnBooks", method = RequestMethod.POST)
	public ResponseEntity<APIResponse<?>> returnBooks(@Valid  @RequestBody List<BookReturnRequest> returnBooksRequest) {
	    APIResponse<?> response = rentalTransactionsService.returnBooks(returnBooksRequest);
	    return ResponseEntity.status(response.getStatus()).body(response);
	}


	@RequestMapping(path = "/getRentedBooksByDate", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getRentedBooksByDate(@RequestParam Long memberId, @RequestParam String transactionDate) {
	    LocalDate parsedDate = LocalDate.parse(transactionDate);  
	    APIResponse<?> response = rentalTransactionsService.getRentedBooksByDate(memberId, parsedDate);
	    return ResponseEntity.status(response.getStatus()).body(response);
	}


	@RequestMapping(path = "/getNotReturnedBooks", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> notReturnedBooks() {
		APIResponse<?> response = rentalTransactionsService.getNotReturnedBooks();
		return ResponseEntity.status(response.getStatus()).body(response);
	}
		
	@RequestMapping(path = "/getTop3FavoriteAuthorsBooks", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getTop3FavoriteAuthorsBooks(@RequestParam(value = "memberId", required = false) Long memberId) {
	    APIResponse<?> response = rentalTransactionsService.getTop3FavoriteAuthorsBooks(memberId);
	    return ResponseEntity.status(response.getStatus()).body(response);
	}
	
	@RequestMapping(path = "/getTransactionById/{transactionId}", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getTransactionById(@PathVariable Long transactionId) {
		APIResponse<?> response = rentalTransactionsService.getTransactionById(transactionId);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getAllTransactions", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getAllTransactions(
	        @RequestParam("length") int length,
	        @RequestParam("start") int start,
	        @RequestParam("order") String order,@RequestParam(value="memberId",required = false) Long memberId,@RequestParam(value = "search", required = false) String search,@RequestParam(value = "bookRentalStatus",required = false) String bookRentalStatus) {
	    System.out.println("Controller Log");
	    APIResponse<?> response = rentalTransactionsService.getAllTransactions( length, start, order, memberId,search,bookRentalStatus);
	    return ResponseEntity.status(response.getStatus()).body(response);
	}

	
	@RequestMapping(path = "/getTransactionPDF",method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getTransactionPDF(){
		APIResponse<?> response=rentalTransactionsService.getTransactionpdf();
		System.out.println("from controller");
		return ResponseEntity.status(response.getStatus()).body(response);
	}
}
