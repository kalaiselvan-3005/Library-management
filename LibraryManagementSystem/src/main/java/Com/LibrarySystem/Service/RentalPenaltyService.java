package Com.LibrarySystem.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DTO.AddExtraPenaltyDTO;
import Com.LibrarySystem.DTO.PenaltyAddingDTO;
import Com.LibrarySystem.Model.RentalPenalty;

public interface RentalPenaltyService {

	APIResponse<?> addPenalty(Long rentalTransactionId, BigDecimal amount, String reason);

	List<AddExtraPenaltyDTO> getNotPenaltyPaidMembers();

	APIResponse<?> getAllPenalty( int length, int start, String searchColumn,String searchValue, String order,String paymentStatus);

	APIResponse<?> payPenalty(Long penaltyId, BigDecimal amount);

	void updatePenaltyAmount(Long penaltyId);

	BigDecimal calculatePenalty(LocalDate returnDueDate);

	RentalPenalty getPenaltyById(Long penaltyId);


}
