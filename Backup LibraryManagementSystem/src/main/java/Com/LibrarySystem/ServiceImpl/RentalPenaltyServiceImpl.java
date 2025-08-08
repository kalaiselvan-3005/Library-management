package Com.LibrarySystem.ServiceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DAO.RentalPenaltyDAO;
import Com.LibrarySystem.DAO.RentalTransactionsDAO;
import Com.LibrarySystem.DTO.AddExtraPenaltyDTO;
import Com.LibrarySystem.DTO.PenaltyDTO;
import Com.LibrarySystem.DTO.RentalPenaltyConverter;
import Com.LibrarySystem.DTO.RentalPenaltyDTO;
import Com.LibrarySystem.DTO.RentalTransactionDTO;
import Com.LibrarySystem.DTO.ResponseStatus;
import Com.LibrarySystem.EncryptorDecryptor.EncryptionDecryption;
import Com.LibrarySystem.Model.RentalPenalty;
import Com.LibrarySystem.Model.RentalTransactionsModel;
import Com.LibrarySystem.Scheduler.MailService;
import Com.LibrarySystem.Service.RentalPenaltyService;
import jakarta.mail.MessagingException;

@Service
public class RentalPenaltyServiceImpl implements RentalPenaltyService {
	
	private final static String PAID="Paid";
	
	private final static String PENDING="Pending";
	
	private final static String IS_BOOK_RETURNED="Returned";
	
	private final static Integer Extra_Amount=2;
	
	@Autowired
	private RentalPenaltyDAO rentalPenaltyDao;

	@Autowired
	private RentalTransactionsDAO rentalTransactionsDAO;

	@Autowired
	private RentalPenaltyConverter rentalpenaltyConverter;

	@Autowired
	private MailService mailService;

	EncryptionDecryption encryptAndDecrypt = new EncryptionDecryption("abcdefghijklmnr");
	
	public APIResponse<?> addPenalty(Long rentalTransactionId, BigDecimal amount, String reason) {
	    LocalDate localDateNow = LocalDate.now();
	    RentalTransactionDTO rentalTransactionDTO = rentalTransactionsDAO.getTransactionById(rentalTransactionId);
	    if (rentalTransactionDTO == null) {
	        return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Rental transaction not found.");
	    }

	    RentalPenaltyDTO penaltyDTO = new RentalPenaltyDTO();
	    penaltyDTO.setAmount(amount);
	    penaltyDTO.setReason(reason);
	    penaltyDTO.setStatus(PENDING);

	    RentalPenalty penaltyEntity = rentalpenaltyConverter.prepareRentalPenaltyModel(penaltyDTO);
	    penaltyEntity.setCreatedDate(LocalDateTime.now());

	    penaltyEntity.setPaymentInitializedDate(localDateNow);  
	    RentalTransactionsModel rentaltransactionModel = rentalTransactionsDAO.loadTransactionById(rentalTransactionId);
	    penaltyEntity.setRentalTransaction(rentaltransactionModel);

	    try {
	        RentalPenalty rentalPenalty = rentalPenaltyDao.saveRentalPenalty(penaltyEntity);
	        return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, rentalPenalty);
	    } catch (DataAccessException dae) {
	        return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.FAILURE, "Failed to add penalty due to database error.");
	    } catch (Exception e) {
	        return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.FAILURE, "An unexpected error occurred.");
	    }
	}





	@Override
	public APIResponse<?> payPenalty(Long penaltyId, BigDecimal amount) {
	    RentalPenalty rentalPenalty = rentalPenaltyDao.findById(penaltyId);
	    if (rentalPenalty == null) {
	        return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Penalty not found for the given penalty ID.");
	    }

	    RentalTransactionsModel rentalTransaction = rentalPenalty.getRentalTransaction();
	    if (rentalTransaction == null || rentalTransaction.getBookRentalStatus() == null) {
	        return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.FAILURE, "Error: Rental transaction or rental status not found.");
	    }

	    if (rentalTransaction.getBookRentalStatus().equalsIgnoreCase(IS_BOOK_RETURNED)) {
	        if (rentalPenalty.getStatus().equalsIgnoreCase(PAID)) {
	            return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Penalty has already been paid.");
	        }

	        if (rentalPenalty.getExtraPenaltyAddedFlag() != 'Y') { 
	            if (rentalPenalty.getAmount() == null || !rentalPenalty.getAmount().equals(amount)) {
	                return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "The amount to be paid should be " + rentalPenalty.getAmount().setScale(2, RoundingMode.HALF_UP) + " $");
	            }

	            try {
	                String email = encryptAndDecrypt.decrypt(rentalTransaction.getMember().getMemberEmail());
	                BigDecimal payment = rentalPenalty.getAmount();
	                mailService.penaltyPaymentConfirmationMail(email, payment, rentalPenalty);

	                rentalPenaltyDao.payPenalty(penaltyId, amount);

	                return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Penalty paid successfully");
	            } catch (Exception e) {
	                return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.FAILURE, "Failed to process the payment.");
	            }
	        } else {
	            if (rentalPenalty.getAmount() == null || !rentalPenalty.getAmount().equals(amount)) {
	                return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "The amount to be paid should be " + rentalPenalty.getAmount().setScale(2, RoundingMode.HALF_UP) + " $");
	            }
  
	            try {
	                String email = encryptAndDecrypt.decrypt(rentalTransaction.getMember().getMemberEmail());
	                BigDecimal payment = rentalPenalty.getAmount();
	                mailService.penaltyPaymentConfirmationMail(email, payment, rentalPenalty);
	                
	                rentalPenaltyDao.payPenalty(penaltyId, amount);

	                return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Penalty paid successfully");
	            } catch (MessagingException e) {
	                e.printStackTrace();
	                return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.FAILURE, "Error sending confirmation email.");
	            }
	        }
	    } else {
	        return new APIResponse<>(HttpStatus.OK, ResponseStatus.FAILURE, "First return the book before paying the penalty.");
	    }
	}


	@Override
	public List<AddExtraPenaltyDTO> getNotPenaltyPaidMembers() {
		List<AddExtraPenaltyDTO> penaltyDTO = rentalPenaltyDao.getNotPaidPenaltyForAddExtra();
		return penaltyDTO;
	}

	@Override
	public void updatePenaltyAmount(Long penaltyId) {
	    RentalPenalty rentalPenalty = rentalPenaltyDao.findById(penaltyId);

	    if (rentalPenalty != null) {
	        LocalDateTime lastPenaltyDate = rentalPenalty.getLastExtraPenaltyAddedDate();
	        
	        LocalDate currentDate = LocalDate.now();

	        if (lastPenaltyDate == null || !lastPenaltyDate.toLocalDate().isEqual(currentDate)) {
	            BigDecimal updatedPenaltyAmount = calculatePenalty(
	                rentalPenalty.getRentalTransaction().getReturnDueDate());
	            rentalPenalty.setAmount(updatedPenaltyAmount);
	            rentalPenalty.setExtraPenaltyAddedFlag('Y');
	            rentalPenalty.setLastExtraPenaltyAddedDate(LocalDateTime.now()); 

	            rentalPenaltyDao.updatePenaltyAmount(rentalPenalty);
	            System.out.println("Updated penalty amount: " + updatedPenaltyAmount);
	        }
	    }
	}


	@Override
	public APIResponse<?> getAllPenalty( int length, int start, String searchColumn,String searchValue, String order,String paymentStatus) {
		Map<String, Object> penaltyData = rentalPenaltyDao.findAllPenalty(length, start, searchColumn,searchValue, order,paymentStatus);

		List<PenaltyDTO> penaltyDTO = (List<PenaltyDTO>) penaltyData.get("data");

		if (penaltyDTO == null || penaltyDTO.isEmpty()) {
			return new APIResponse<>(HttpStatus.NOT_FOUND,ResponseStatus.FAILURE, "No data Found !");
		}

		long totalRecords = (Long) penaltyData.get("totalRecords");
		int fetchedRecords = penaltyDTO.size();
		Map<String, Object> response = new HashMap<>();
		response.put("totalRecords", totalRecords);
		response.put("fetchedRecords", fetchedRecords);
		response.put("data", penaltyDTO);

		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, response);
	}

	public BigDecimal calculatePenalty(LocalDate returnDueDate) {
		
	    long overdueDaysCount = ChronoUnit.DAYS.between(returnDueDate, LocalDate.now());

	        BigDecimal extraPenaltyAmount = BigDecimal.valueOf(overdueDaysCount * Extra_Amount);  // 2$ Fixed Extra Penalty
	        System.out.println("Extra Penalty: " + extraPenaltyAmount);
	        return extraPenaltyAmount;
	    
	}


	@Override
	public RentalPenalty getPenaltyById(Long penaltyId) {
		RentalPenalty penalty=rentalPenaltyDao.getPenaltyByID(penaltyId);
		return penalty;
	}



}
