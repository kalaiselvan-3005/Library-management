package Com.LibrarySystem.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.DTO.ResponseStatus;
import Com.LibrarySystem.Service.BookService;
import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping(value = "/Books")
public class BookController {

	@Autowired
	private BookService bookservice;

	@RequestMapping(path = "/addNewBook", method = RequestMethod.POST)
	public ResponseEntity<APIResponse<?>> addNewBook(@RequestBody @Valid BookDTO bookModelDTO) {
		APIResponse<?> response = bookservice.addNewBook(bookModelDTO);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getBookById/{bookId}", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> findBookByID(@PathVariable Long bookId) {
		APIResponse<?> response = bookservice.getBookById(bookId);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/deleteBook/{bookId}", method = RequestMethod.PUT)
	public ResponseEntity<APIResponse<?>> deleteBook(@PathVariable Long bookId) {
		APIResponse<?> response = bookservice.deleteBook(bookId);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

//	@RequestMapping(path = "/updateBookstatus", method = RequestMethod.PUT)
//	public ResponseEntity<APIResponse<?>> updateBookStatus(@RequestParam Long bookId, @RequestParam String bookStatus) {
//		APIResponse<?> response = bookservice.updateBookStatus(bookId, bookStatus);
//		return ResponseEntity.status(response.getStatus()).body(response);
//	}

	@RequestMapping(path = "/getmostborrowedBook", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getMostBorrowedBooks() {
		APIResponse<?> response = bookservice.getMostBorrowedBook();
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getBookByStatus", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getBookByStatus(@RequestParam("status") String bookStatus) {
		APIResponse<?> response = bookservice.getBookByStatus(bookStatus);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getAllBooks", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getAllBooks(
	                                                  @RequestParam("length") Integer length,
	                                                  @RequestParam("start") int start,
	                                                  @RequestParam(value="order", required = false) String order,
	                                                  @RequestParam(value="search", required = false) String search,@RequestParam(value="BookAvailablity",required = false) String bookAvailablityFilter) {
	    System.out.println("from controller");
	    APIResponse<?> response = bookservice.getAllBooks( length, start, order, search,bookAvailablityFilter);
	    return ResponseEntity.status(response.getStatus()).body(response);
	}


	@RequestMapping(path = "/searchUsingFields", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getBookByFields(@RequestParam(value = "searchColumn", required = false) String searchColumn,
	                                               @RequestParam(value = "searchValue", required = false) String searchValue) {
	    if (searchColumn == null || searchValue == null) {
	        return ResponseEntity.badRequest().body(new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Please provide both searchColumn and searchValue"));
	    }
	    APIResponse<?> response = bookservice.getBookByFields(searchColumn, searchValue);
	    return ResponseEntity.status(response.getStatus()).body(response);
	}


	@RequestMapping(path = "/updateBookDetails", method = RequestMethod.PUT)
	public ResponseEntity<APIResponse<?>> updateBookDetails(@RequestBody BookDTO bookmodel) {
		APIResponse<?> response = bookservice.updateBookDetails(bookmodel);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getBookPDF", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getBookPDF() {
		APIResponse<?> response = bookservice.getAllBooksPDF();
		return ResponseEntity.status(response.getStatus()).body(response);
	}
}
