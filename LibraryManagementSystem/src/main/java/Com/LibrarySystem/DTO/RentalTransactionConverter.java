package Com.LibrarySystem.DTO;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import Com.LibrarySystem.Model.BookModel;
import Com.LibrarySystem.Model.MemberEntity;
import Com.LibrarySystem.Model.RentalTransactionsModel;

@Component
public class RentalTransactionConverter {

    public static RentalTransactionDTO prepareRentalTransactionDTO(RentalTransactionsModel rentalTransactionsModel) {
        if (rentalTransactionsModel == null) {
            return null;
        }

        RentalTransactionDTO rentalTransactionDTO = new RentalTransactionDTO();

        rentalTransactionDTO.setTransactionId(rentalTransactionsModel.getTransactionId());
        rentalTransactionDTO.setMemberId(rentalTransactionsModel.getMember().getMemberId());
        rentalTransactionDTO.setBookId(rentalTransactionsModel.getBook().getBookId());
        rentalTransactionDTO.setQuantity(rentalTransactionsModel.getQuantity());
        rentalTransactionDTO.setBorrowedDate(rentalTransactionsModel.getBorrowedDate());
        rentalTransactionDTO.setReturnDueDate(rentalTransactionsModel.getReturnDueDate());
        rentalTransactionDTO.setActualReturnedDate(rentalTransactionsModel.getActualReturnedDate());
        rentalTransactionDTO.setBookRentalStatus(rentalTransactionsModel.getBookRentalStatus());
        rentalTransactionDTO.setBookReturnedQuantity(rentalTransactionsModel.getBookReturnedCount());
        return rentalTransactionDTO;
    }

    public static List<RentalTransactionDTO> prepareRentalTransactionDTO(List<RentalTransactionsModel> rentalTransactionsModels) {
        return rentalTransactionsModels.stream().map(RentalTransactionConverter::prepareRentalTransactionDTO)
                .collect(Collectors.toList());
    }

    public static RentalTransactionsModel prepareRentalTransactionModel(RentalTransactionDTO rentalTransactionDTO) {
        if (rentalTransactionDTO == null) {
            return null;
        }

        RentalTransactionsModel rentalTransactionsModel = new RentalTransactionsModel();

        rentalTransactionsModel.setTransactionId(rentalTransactionDTO.getTransactionId());
        MemberEntity memberEntity = new MemberEntity();
        memberEntity.setMemberId(rentalTransactionDTO.getMemberId());
        rentalTransactionsModel.setMember(memberEntity);

        BookModel bookModel = new BookModel();
        bookModel.setBookId(rentalTransactionDTO.getBookId());
        rentalTransactionsModel.setBook(bookModel);
        rentalTransactionsModel.setQuantity(rentalTransactionDTO.getQuantity());
        rentalTransactionsModel.setBorrowedDate(rentalTransactionDTO.getBorrowedDate());
        rentalTransactionsModel.setReturnDueDate(rentalTransactionDTO.getReturnDueDate());
        rentalTransactionsModel.setActualReturnedDate(rentalTransactionDTO.getActualReturnedDate());
        rentalTransactionsModel.setBookRentalStatus(rentalTransactionDTO.getBookRentalStatus());
        rentalTransactionsModel.setBookReturnedCount(rentalTransactionDTO.getBookReturnedQuantity());
        return rentalTransactionsModel;
    }

    
    public static List<RentalTransactionsModel> prepareRentalTransactionModel(List<RentalTransactionDTO> rentalTransactionDTOs) {
        return rentalTransactionDTOs.stream().map(RentalTransactionConverter::prepareRentalTransactionModel)
                .collect(Collectors.toList());
    }
}
