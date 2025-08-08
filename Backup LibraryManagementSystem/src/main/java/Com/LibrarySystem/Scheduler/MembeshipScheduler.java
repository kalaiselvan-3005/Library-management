package Com.LibrarySystem.Scheduler;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DAO.RentalPenaltyDAO;
import Com.LibrarySystem.DAO.RentalTransactionsDAO;
import Com.LibrarySystem.DTO.AddExtraPenaltyDTO;
import Com.LibrarySystem.DTO.AlertDTO;
import Com.LibrarySystem.DTO.MemberDTO;
import Com.LibrarySystem.EncryptorDecryptor.EncryptionDecryption;
import Com.LibrarySystem.Model.RentalPenalty;
import Com.LibrarySystem.Model.RentalTransactionsModel;
import Com.LibrarySystem.Service.MemberService;
import Com.LibrarySystem.Service.RentalPenaltyService;
import Com.LibrarySystem.Service.RentalTransactionsService;

@Component
public class MembeshipScheduler {

	@Autowired
	private MemberService memberService;


	@Autowired
	private MailService mailService;
	
	@Autowired
	private RentalPenaltyDAO rentalpenaltyDao;

	@Autowired
	private RentalPenaltyService rentalpenaltyService;

	@Autowired
	private RentalTransactionsDAO rentalTransactiondao;

	@Autowired
	private RentalTransactionsService rentalTransactionsService;

	EncryptionDecryption encryptionAnddecryption = new EncryptionDecryption("abcdefghijklmnr");
	
	public static final BigDecimal INITIAL_PENALTY_AMOUNT = BigDecimal.valueOf(4.00);


	@Scheduled(cron = "00 00 0 * * ?")
	public void accountDeactivateCron() {
		
		try {
		List<MemberDTO> expiredMembersDTO = memberService.findExpiredMembers(LocalDate.now());
		for (MemberDTO expiredMember : expiredMembersDTO) {
			String deactiveAlertEmail = encryptionAnddecryption.decrypt(expiredMember.getMemberEmail());
			memberService.updateMemberStatus(expiredMember.getMemberId(), LocalDate.now(),"Deactive");
			System.out.println("id===="+expiredMember.getMemberId());
			mailService.accountDeactivateAlertMail(deactiveAlertEmail);
			System.out.println("from the deactive mail======" + deactiveAlertEmail);
		}
		}catch(Exception e){
			System.out.println("Cron Failure");
			String errorMessage = "Error processing scheduled task: " + e.getMessage();
			mailService.sendFailureAlert("accountDeactivateCron Failed To Run", errorMessage);
		}
	}
	
	@Scheduled(cron = "50 0 17 * * ?")
	public void notReturnedBookAlertCron() {
	    try {
	        System.out.println("================Not Return Book Email==================");
	        List<RentalTransactionsModel> RentalTransactionsModel = rentalTransactiondao.getNotReturnedBooks();
	        for (RentalTransactionsModel transactionModel : RentalTransactionsModel) {
	            String mail = encryptionAnddecryption.decrypt(transactionModel.getMember().getMemberEmail());
	            String name = encryptionAnddecryption.decrypt(transactionModel.getMember().getMemberName());
	            Long bookId = transactionModel.getBook().getBookId();

	            mailService.notReturnedBookPenaltyAddingMailAlert(transactionModel.getTransactionId(), mail, name, bookId);
	        }

	    } catch (Exception e) {
	        StringBuilder stackTrace = new StringBuilder();
	        for (StackTraceElement element : e.getStackTrace()) {
	            stackTrace.append(element.toString()).append("\n"); 
	        }

	        StackTraceElement[] stackTraceElements = e.getStackTrace();
	        String methodName = stackTraceElements[0].getMethodName(); 
	        int lineNumber = stackTraceElements[0].getLineNumber();  

	        String errorMessage = "Error occurred in method: " + methodName + " at line: " + lineNumber + ".\n" +
	                              "Error Message: " + e.getMessage() + "\n" 
	                              ;

	        mailService.sendFailureAlert("CRON notReturnedBookAlertCron Failed To Run", errorMessage);
	    }
	}


	@Scheduled(cron = "50 22 01 * * ?") 
	public void notReturnBookPenaltyAddingCron() {
	    try {
	        System.out.println("================Not Return Book Penalty Added Email==================");

	        List<RentalTransactionsModel> rentalTransactionsModelList = rentalTransactiondao.getNotReturnedBooks();

	        for (RentalTransactionsModel transactionModel : rentalTransactionsModelList) {
	            String mail = encryptionAnddecryption.decrypt(transactionModel.getMember().getMemberEmail());
	            String name = encryptionAnddecryption.decrypt(transactionModel.getMember().getMemberName());
	            Long bookId = transactionModel.getBook().getBookId();

	            RentalPenalty existingPenalty = rentalpenaltyDao.findByTransactionIdAndDate(transactionModel.getTransactionId(), LocalDate.now());
	            if (existingPenalty != null) {
	                System.out.println("Penalty already added for transaction ID " + transactionModel.getTransactionId() + " today.");
	                continue; 
	            }

	            APIResponse<?> penaltyResponse = rentalpenaltyService.addPenalty(transactionModel.getTransactionId(),
	            		INITIAL_PENALTY_AMOUNT, "Book not yet Returned");

	            if (penaltyResponse.getStatus() == HttpStatus.OK) {
	                RentalPenalty savedPenalty = (RentalPenalty) penaltyResponse.getObject();

	                Long penaltyId = savedPenalty.getPenaltyId();
	                BigDecimal penaltyAmount = savedPenalty.getAmount();
//	                LocalDateTime createdDate = savedPenalty.getCreatedDate();
//	                String reason = savedPenalty.getReason();

	                mailService.penaltyAddedAlertMail(penaltyId,transactionModel.getTransactionId(), mail, name, bookId, penaltyAmount);
	            } else {
	                System.out.println("Error adding penalty: " + penaltyResponse.getMessage());
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	        String errorMessage = "Error processing scheduled task: " + e.getMessage();
	        mailService.sendFailureAlert("notReturnBookPenaltyAddingCron Failed To Run", errorMessage);
	    }
	}




	
	@Scheduled(cron = "50 07 10 * * ?")  
	 @Retryable( maxAttempts = 5,backoff = @Backoff(delay = 2000, maxDelay = 5000, multiplier = 2))
		public void addExtraPenalty() {
	    System.out.println("================Extra penalty Email==================");

	    try {
	        List<AddExtraPenaltyDTO> penaltyDTOs = rentalpenaltyService.getNotPenaltyPaidMembers();

	        for (AddExtraPenaltyDTO extraPenaltyDTO : penaltyDTOs) {
	            String email = encryptionAnddecryption.decrypt(extraPenaltyDTO.getMemberEmail());
	     //       BigDecimal existingPenalty = extraPenaltyDTO.getAmount();

	        //    System.out.println("Existing Penalty: " + existingPenalty);
	            LocalDate returnDueDate = extraPenaltyDTO.getReturnDueDate();
	            BigDecimal updatedPenalty = rentalpenaltyService.calculatePenalty(returnDueDate);

	            RentalPenalty penalty = rentalpenaltyService.getPenaltyById(extraPenaltyDTO.getPenaltyId());
	            LocalDateTime lastPenaltyDate = penalty.getLastExtraPenaltyAddedDate();

	            if (lastPenaltyDate != null && lastPenaltyDate.toLocalDate().isEqual(LocalDate.now())) {
	                System.out.println("Extra penalty has already been added today");
	                continue;  
	            }

	            rentalpenaltyService.updatePenaltyAmount(extraPenaltyDTO.getPenaltyId());

	            mailService.addExtraPenaltyAlertMail(email,  updatedPenalty);
	        }

	    } catch (Exception e) {
	        System.err.println("Error occurred while processing extra penalties: " + e.getMessage());
	        e.printStackTrace();
	        String errorMessage = "Error processing scheduled task: " + e.getMessage();
	        mailService.sendFailureAlert("Error in Scheduled Task addExtraPenalty", errorMessage);
	    }
	}



	@Scheduled(cron = "00 00 09 * * ?")
	public void bookReturnAlertBefore3Days() {
		try {
			System.out.println("===============Alert Before 3 Days===================");
			List<AlertDTO> rentalTransactionAlertMembersDTO = rentalTransactionsService.Before3DaysbookReturnAlert();

			for (AlertDTO rentalTransactionAlertMemberDTO : rentalTransactionAlertMembersDTO) {
				System.out
						.println("===================================================================================");
				String name = encryptionAnddecryption.decrypt(rentalTransactionAlertMemberDTO.getMemberName());
				String email = encryptionAnddecryption.decrypt(rentalTransactionAlertMemberDTO.getMemberEmail());
				System.out.println(name + "========");
				System.out.println(email + "=======");
				Long bookId = rentalTransactionAlertMemberDTO.getBookId();
				LocalDate returnDate = rentalTransactionAlertMemberDTO.getReturnDueDate();
				mailService.sendReturnBookAlertMailBefore3days(name, email, bookId, returnDate);
			}
		} catch (Exception e) {
			System.err.println("Error occurred while processing extra penalties: " + e.getMessage());
			e.printStackTrace();
			String errorMessage = "Error processing scheduled task: " + e.getMessage();
			mailService.sendFailureAlert("Error in Scheduled Task addExtraPenalty", errorMessage);
		}
	}

}
