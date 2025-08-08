package Com.LibrarySystem.DAO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import Com.LibrarySystem.DTO.AddExtraPenaltyDTO;
import Com.LibrarySystem.Model.RentalPenalty;

public interface RentalPenaltyDAO {

	RentalPenalty saveRentalPenalty(RentalPenalty penalty);

	List<AddExtraPenaltyDTO> getNotPaidPenaltyForAddExtra();

	boolean isRentalTransactionExist(Long rentalTransactionId);

	void payPenalty(Long transactionId, BigDecimal amount);

	RentalPenalty findbyTransactionId(Long transactionId);

	Map<String, Object> findAllPenalty(int length, int start, String searchColumn,String searchValue, String order,String paymentStatus);

	boolean isPenaltyIdExists(long penaltyID);

	RentalPenalty findById(Long penaltyId);

	void updatePenaltyAmount(RentalPenalty rentalPenalty);

	RentalPenalty getPenaltyByID(Long penaltyId );

	RentalPenalty findByTransactionIdAndDate(Long transactionId, LocalDate now);
}
