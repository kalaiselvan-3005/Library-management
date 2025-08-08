package Com.LibrarySystem.DTO;

import org.springframework.stereotype.Component;

import Com.LibrarySystem.Model.BookModel;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookConverter {
	public static BookDTO prepareBookDTO(BookModel bookModel) {
		if (bookModel == null) {
			return null;
		}

		BookDTO bookDTO = new BookDTO();
		bookDTO.setBookId(bookModel.getBookId());
		bookDTO.setBookIdentity(bookModel.getBookIdentity());
		bookDTO.setTitle(bookModel.getTitle());
		bookDTO.setLanguage(bookModel.getLanguage());
		bookDTO.setAuthor(bookModel.getAuthor());
		bookDTO.setBookRegistrationDate(bookModel.getBookRegistrationDate());
		bookDTO.setBookDeletedDate(bookModel.getBookDeletedDate());
		bookDTO.setBookStatus(bookModel.getBookStatus());
		bookDTO.setBorrowedCount(bookModel.getBorrowedCount());
		bookDTO.setTotalCount(bookModel.getTotalStock());

		return bookDTO;
	}

	public static List<BookDTO> prepareBookDTO(List<BookModel> bookModels) {
		if (bookModels == null || bookModels.isEmpty()) {
			return null;
		}

		return bookModels.stream().map(BookConverter::prepareBookDTO).collect(Collectors.toList());
	}

	public static BookModel prepareBookModel(BookDTO bookDTO) {
		BookModel bookModel = new BookModel();
		bookModel.setBookId(bookDTO.getBookId());
		bookModel.setBookIdentity(bookDTO.getBookIdentity());
		bookModel.setTitle(bookDTO.getTitle());
		bookModel.setLanguage(bookDTO.getLanguage());
		bookModel.setAuthor(bookDTO.getAuthor());
		bookModel.setBookRegistrationDate(bookDTO.getBookRegistrationDate());
		bookModel.setBookDeletedDate(bookDTO.getBookDeletedDate());
		bookModel.setBookStatus(bookDTO.getBookStatus());
		bookModel.setBorrowedCount(bookDTO.getBorrowedCount());
		bookModel.setTotalStock(bookDTO.getTotalCount());
		return bookModel;
	}

	public static List<BookModel> prepareModel(List<BookDTO> bookDTOs) {
		if (bookDTOs == null || bookDTOs.isEmpty()) {
			return null;
		}

		return bookDTOs.stream().map(BookConverter::prepareBookModel).collect(Collectors.toList());
	}
}
