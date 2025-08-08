package Com.LibrarySystem.Scheduler;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import Com.LibrarySystem.Model.RentalPenalty;

@Component
public class MailService {

    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private PdfGenrator pdf;

    private void sendEmail(String to, String subject, String text, boolean isHtml, byte[] attachment, String attachmentName) {
        try {
            if (attachment != null) {
                MimeMessage message = emailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true); 
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(text, isHtml);

                if (attachment != null) {
                    ByteArrayDataSource dataSource = new ByteArrayDataSource(attachment, "application/pdf");
                    helper.addAttachment(attachmentName, dataSource);
                }
                emailSender.send(message);
            } else {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(to);
                message.setSubject(subject);
                message.setText(text);
                emailSender.send(message);
            }
            System.out.println("Email sent to: " + to);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    public void sendRegisterationEmail(String email, Long ID) {
        String text = "Dear User,\n\n"
                + "Congratulations! You have successfully registered in the Humworld Library.\n\n"
                + "Your unique Library Member ID is: " + ID + "\n\n"
                + "We are excited to have you with us! You can now explore our collection of books and enjoy all the services our library has to offer.\n\n"
                + "Thank you for choosing our Library.\n\n" + "Best regards,\n" + "Humworld Library Team";
        String subject = "Successfully Registered in Humworld Library!";
        sendEmail(email, subject, text, false, null, null);
    }

    public void memberDetailsUpdateEmail(String alertmail) {
        String text = "Dear User,\n\n"
                + "We would like to inform you that there has been an update to your account in the Humworld Library.\n\n"
                + "Please log in to your account to view the latest changes and updates. If you have any questions, feel free to contact us.\n\n"
                + "Thank you for being a valued member of our library.\n\n" + "Best regards,\n"
                + "Humworld Library System Team";
        String subject = "Account Update Notification - Humworld Library";
        sendEmail(alertmail, subject, text, false, null, null);
    }

    public void accountDeactivateAlertMail(String deactiveAlertEmail) {
        String text = "Dear User,\n\n"
                + "Your Account Active Time has Been Expired,\n\n so that we have Deactivated your account. Contact Admin to know Further\n\n"
                + "Best regards,\n" + "Humworld Library Team";
        String subject = "Account Deactivated Notification - Humworld Library";
        sendEmail(deactiveAlertEmail, subject, text, false, null, null);
    }

    public void notReturnedBookPenaltyAddingMailAlert(Long transactionId, String mail, String name, Long bookId) {
        String text = "Dear " + name + ",\n\n" +
                "This is a reminder that you have not yet returned the book with ID: " + bookId + ".\n" +
                "Please return the book as soon as possible using the following return ID " +
                "Book Return ID: " + transactionId + "\n\n" +
                "Failure to return the book on time will result in a penalty being added to your account.\n\n" +
                "Thank you for using the Humworld Library.\n\n" +
                "Best regards,\n" +
                "Humworld Library Team";
        String subject = "Reminder: Book Return Pending - Humworld Library System";
        sendEmail(mail, subject, text, false, null, null);
    }

    public void sendReturnBookAlertMailBefore3days(String name, String email, Long bookId, LocalDate returnDate) {
        String text = "Dear " + name + ",\n\n" +
                "This is a reminder that you have to return the book with ID: " + bookId + ".\n\n  before : " + returnDate +"\n"+
                "Best regards,\n" +
                "Humworld Library Team";
        String subject = "Reminder: Book Return Pending - Humworld Library";
        sendEmail(email, subject, text, false, null, null);
    }

    public void accountStatusUpdateMail(String email, LocalDate memberShipEndDate, String status) {
        String text = "";
        String subject = "";

        if (status.equalsIgnoreCase("active")) {
            text = "Dear User,\n\n" +
                   "Your account has been activated successfully! Let's explore books! 😊\n\n" + 
                   "Your next active expiry date is: " + memberShipEndDate + "\n\n" + 
                   "Best regards,\n" +
                   "Humworld Library Team";
            subject = "Reminder: Account Activated Successfully - Humworld Library";
        } else if (status.equalsIgnoreCase("deactive")) {
            text = "Dear User,\n\n" +
                   "We're sorry to inform you that your account has been deactivated. \n\n"
            		+"Due to Effective Date expired Today "+LocalDate.now()+"\n\n"
                   + ". Please contact support \n\n" +
          
                   "Best regards,\n" +
                   "Humworld Library Team";
            subject = "Account Deactivated - Humworld Library";
        } else if (status.equalsIgnoreCase("delete")) {
            text = "Dear User,\n\n" +
                   "Your account has been deleted due to inactive in a long term so, If you wish to join again, Contact Us.\n\n" +
                   "Best regards,\n" +
                   "Humworld Library Team";
            subject = "Account Deleted - Humworld Library";
        } else {
            System.out.println("No Mail Alert Sent");
        }

        sendEmail(email, subject, text, false, null, null);
    }
    
	public void penaltyAddedAlertMail(Long penaltyId,Long transactionID, String mail, String name, Long bookId, BigDecimal valueOf) {
	    String formattedPenalty = String.format("%.2f", valueOf);
	    String text = "Dear " + name + ",\n\n" +
	            "This is a reminder that the book with ID: " + bookId + " has not been returned on time.\n\n" +
	            "As a result, a late fee has been applied to your account. The current penalty amount is: " + formattedPenalty + " $.\n\n" +
	            "----------------\n" +
	            "Penalty ID : " + penaltyId + "\n" +
	            "Book Transaction ID : " + transactionID + "\n" +
	            "----------------\n" +
	            "Please ensure you settle the penalty as soon as possible.\n\n" +
	            "Failure to do so may result in further restrictions on your account.\n\n" +
	            "If you have any questions or concerns, please feel free to contact us for assistance.\n\n" +
	            "Best regards 😊,\n" +
	            "Humworld Library Team";
	    String subject = "Penalty 💰 Alert - Humworld Library";
	    sendEmail(mail, subject, text, false, null, null);
	}
	
	public void addExtraPenaltyAlertMail(String email, BigDecimal updatedPenalty) {
	    String text = "Dear User,\n\n" +
	                  "We would like to inform you that an additional penalty has been added to your account due to the late return of a book.\n\n" +
	                  "Your existing penalty was: " + "existingPenalty" + " USD.\n\n" +
	                  "Your total penalty amount now is: " + updatedPenalty + " USD.\n\n" +
	                  "Please settle the total penalty as soon as possible to avoid further restrictions or actions on your account.\n\n" +
	                  "If you have any questions or need assistance, feel free to contact us.\n\n" +
	                  "Best regards,\n" +
	                  "Humworld Library Team";
	    
	    String subject = "Extra Penalty Added - Humworld Library";
	    
	    sendEmail(email, subject, text, false, null, null);
	}

	
	public void bookBorrowedAlertMail( String email, String bookDetails) {
	    String text = "📚 You Have Borrowed Books!\n\n" +
	                  "Dear User,\n\n" +
	                  "We are excited to inform you that you have successfully borrowed the following books:\n\n" +
	                  "\n" +
	                  bookDetails.toString() +	
	                  "\n\n" +
	                  "Please make sure to return the books by their respective due dates to avoid any late fees.\n\n" +
	                  "If you have any questions or need further assistance, feel free to reach out to us.\n\n" +
	                  "Kindly use the above transaction ID to return your books 📚📚.\n\n" +
	                  "Best regards,\n" +
	                  "The Humworld Library System Team\n\n" +
	                  "This is an automated message. Please do not reply directly to this email.";
	    String subject="Borrowed Book Alert Mail-Humworld Library";
	    sendEmail(email, subject, text, false, null, null);
	}

    public void penaltyPaymentConfirmationMail(String email, BigDecimal payment, RentalPenalty rental) throws MessagingException {
        byte[] pdfContent = pdf.generatePaymentConfirmationPDF(rental,payment);
        String text = "Dear User,\n\n" +
                      "We are pleased to inform you that your payment has been successfully received.\n\n" +
                      "Amount Paid: " + payment + " $\n\n" +
                      "Thank you for completing your payment. Your transaction has been successfully processed.\n\n" +
                      "If you have any questions or concerns, feel free to contact us.\n\n" +
                      "Best regards,\n" +
                      "Humworld Library Team";
        String subject = "Payment Confirmation - Humworld Library";
        sendEmail(email, subject, text, true, pdfContent, "payment_confirmation.pdf");
    }

    public void sendFailureAlert(String subject, String errorDetails) {
        String text = "Subject: " + subject + "\n\n" + "Error Details:\n" + errorDetails;
        String recipient = "librarymanagement840@gmail.com"; 
        sendEmail(recipient, subject, text, false, null, null);  
    }

}
