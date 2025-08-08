package Com.LibrarySystem.DTO;

import Com.LibrarySystem.Model.RentalPenalty;
import org.springframework.stereotype.Component;

@Component
public class RentalPenaltyConverter {


    public RentalPenaltyDTO prepareRentalPenaltyDTO(RentalPenalty rentalPenalty) {
        if (rentalPenalty == null) {
            return null;
        }

        RentalPenaltyDTO rentalPenaltyDTO = new RentalPenaltyDTO();
        
        rentalPenaltyDTO.setPenaltyId(rentalPenalty.getPenaltyId());
        rentalPenaltyDTO.setRentalTransaction(rentalPenalty.getRentalTransaction());
        rentalPenaltyDTO.setTransactionId(rentalPenalty.getRentalTransaction().getTransactionId());
        rentalPenaltyDTO.setMemberId(rentalPenalty.getRentalTransaction().getMember().getMemberId());
        rentalPenaltyDTO.setBookId(rentalPenalty.getRentalTransaction().getBook().getBookId());
        rentalPenaltyDTO.setAmount(rentalPenalty.getAmount());
        rentalPenaltyDTO.setReason(rentalPenalty.getReason());
        rentalPenaltyDTO.setStatus(rentalPenalty.getStatus());
        rentalPenaltyDTO.setPaymentDate(rentalPenalty.getPaymentDate());

        return rentalPenaltyDTO;
    }


    public RentalPenalty prepareRentalPenaltyModel(RentalPenaltyDTO rentalPenaltyDTO) {
        if (rentalPenaltyDTO == null) {
            return null;
        }

        RentalPenalty rentalPenalty = new RentalPenalty();

        rentalPenalty.setPenaltyId(rentalPenaltyDTO.getPenaltyId());
        rentalPenalty.setRentalTransaction(rentalPenaltyDTO.getRentalTransaction());
        
        rentalPenalty.setAmount(rentalPenaltyDTO.getAmount());
        rentalPenalty.setReason(rentalPenaltyDTO.getReason());
        rentalPenalty.setStatus(rentalPenaltyDTO.getStatus());
        rentalPenalty.setPaymentDate(rentalPenaltyDTO.getPaymentDate());

        return rentalPenalty;
    }
}
 
