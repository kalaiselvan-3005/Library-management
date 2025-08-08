package Com.LibrarySystem.Scheduler;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.io.source.ByteArrayOutputStream;
import com.itextpdf.kernel.color.Color;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.text.pdf.BaseFont;

import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.DTO.PDFReportDTO;
import Com.LibrarySystem.EncryptorDecryptor.EncryptionDecryption;
import Com.LibrarySystem.Model.MemberEntity;
import Com.LibrarySystem.Model.RentalPenalty;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PdfGenrator {

	public void generateAllBooksPDF(List<BookDTO> bookDto) throws FileNotFoundException, IOException {
		String path = "C:\\Users\\kalai\\Documents\\GeneratedPDF\\available_books.pdf";
		PdfWriter writer = new PdfWriter(path);
		PdfDocument pdfDoc = new PdfDocument(writer);
		Document document = new Document(pdfDoc);
		PdfFont font = PdfFontFactory.createFont(BaseFont.TIMES_ROMAN, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
		Paragraph libraryTitle=new Paragraph("HumWorld Library").setFont(font).setFontSize(22).setBold().setFontColor(Color.BLACK).setTextAlignment(TextAlignment.CENTER);
		Paragraph title = new Paragraph("Available Books").setFont(font).setFontSize(18).setBold()
				.setFontColor(Color.BLUE).setTextAlignment(TextAlignment.CENTER);
		document.add(libraryTitle);
		document.add(title);
		float[] columnWidths = { 3, 4, 4, 4, 3 };
		Table table = new Table(columnWidths);
		table.addCell(new Cell().add(new Paragraph("Book ID").setFont(font).setFontSize(12).setBold())
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Title").setFont(font).setFontSize(12).setBold())
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Language").setFont(font).setFontSize(12).setBold())
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Author").setFont(font).setFontSize(12).setBold())
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Book Status").setFont(font).setFontSize(12).setBold())
				.setTextAlignment(TextAlignment.CENTER));
		

		for (BookDTO book : bookDto) {
			if (book.getBookStatus().equalsIgnoreCase("available")) {
				table.addCell(new Cell().add(new Paragraph(book.getBookId().toString()).setFont(font).setFontSize(12))
						.setTextAlignment(TextAlignment.CENTER));
				table.addCell(new Cell().add(new Paragraph(book.getTitle()).setFont(font).setFontSize(12))
						.setTextAlignment(TextAlignment.CENTER));
				table.addCell(new Cell().add(new Paragraph(book.getLanguage()).setFont(font).setFontSize(12))
						.setTextAlignment(TextAlignment.CENTER));
				table.addCell(new Cell().add(new Paragraph(book.getAuthor()).setFont(font).setFontSize(12))
						.setTextAlignment(TextAlignment.CENTER));
				table.addCell(new Cell().add(new Paragraph(book.getBookStatus()).setFont(font).setFontSize(12))
						.setTextAlignment(TextAlignment.CENTER));
			}
		}

		table.setHorizontalAlignment(com.itextpdf.layout.property.HorizontalAlignment.CENTER);
		table.setVerticalAlignment(com.itextpdf.layout.property.VerticalAlignment.MIDDLE);

		document.add(table);

		LocalDateTime now = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
		String currentDateTime = now.format(formatter);

		Paragraph footer = new Paragraph("Generated on: " + currentDateTime).setFont(font).setFontSize(10)
				.setTextAlignment(com.itextpdf.layout.property.TextAlignment.RIGHT);
		document.add(footer);

		document.close();

		System.out.println("PDF created at: " + path);
	}

	public void generateAllTransactionsPdf(List<PDFReportDTO> rentalTransactionDTO)
			throws FileNotFoundException, IOException {

		EncryptionDecryption endc = new EncryptionDecryption("abcdefghijklmnr");

		String path = "C:\\Users\\kalai\\Documents\\GeneratedPDF\\transaction.pdf";
		PdfWriter writer = new PdfWriter(path);
		PdfDocument pdfDoc = new PdfDocument(writer);
		Document document = new Document(pdfDoc);
		PdfFont font = PdfFontFactory.createFont(BaseFont.TIMES_ROMAN, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);

		// Titles
		Paragraph libraryTitle=new Paragraph("HumWorld Library").setFont(font).setFontSize(22).setBold().setFontColor(Color.BLACK).setTextAlignment(TextAlignment.CENTER);
		Paragraph title = new Paragraph("All Rental Transaction Report").setFont(font).setFontSize(18).setBold()
				.setTextAlignment(TextAlignment.CENTER);
		document.add(libraryTitle);
		document.add(title);

		float[] columnWidths = { 1, 3, 4, 2, 3, 3, 2 };
		Table table = new Table(columnWidths);
		table.addCell(new Cell().add(new Paragraph("Transaction ID").setFont(font)).setBold()
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Member Name").setFont(font)).setBold()
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Book Name").setFont(font)).setBold()
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Borrowed Date").setFont(font)).setBold()
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Return Due Date").setFont(font)).setBold()
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Actual Returned Date").setFont(font)).setBold()
				.setTextAlignment(TextAlignment.CENTER));
		table.addCell(new Cell().add(new Paragraph("Rental Status").setFont(font)).setBold()
				.setTextAlignment(TextAlignment.CENTER));
		
		for (PDFReportDTO transaction : rentalTransactionDTO) {
			table.addCell(new Cell().add(new Paragraph(transaction.getTransactionId().toString()).setFont(font))
					.setTextAlignment(TextAlignment.CENTER));
			table.addCell(new Cell().add(new Paragraph(endc.decrypt(transaction.getMemberName())).setFont(font))
					.setTextAlignment(TextAlignment.CENTER));
			table.addCell(new Cell().add(new Paragraph(transaction.getBookTitle()).setFont(font))
					.setTextAlignment(TextAlignment.CENTER));
			table.addCell(new Cell().add(new Paragraph(transaction.getBorrowedDate().toString()).setFont(font))
					.setTextAlignment(TextAlignment.CENTER));
			table.addCell(new Cell().add(new Paragraph(transaction.getReturnDueDate().toString()).setFont(font))
					.setTextAlignment(TextAlignment.CENTER));
			String actualReturnedDate = transaction.getActualReturnedDate() != null
					? transaction.getActualReturnedDate().toString()
					: " - ";
			table.addCell(new Cell().add(new Paragraph(actualReturnedDate).setFont(font))
					.setTextAlignment(TextAlignment.CENTER));
			table.addCell(new Cell().add(new Paragraph(transaction.getBookRentalStatus()).setFont(font))
					.setTextAlignment(TextAlignment.CENTER));
		}
		document.add(table);
		LocalDateTime currentDate = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
		String currentDateString = currentDate.format(formatter);
		Paragraph footer = new Paragraph("Generated on: " + currentDateString).setFont(font).setFontSize(10)
				.setTextAlignment(TextAlignment.RIGHT);
		document.add(footer);

		document.close();
		System.out.println("PDF created at: " + path);
	}

    public byte[] generatePaymentConfirmationPDF(RentalPenalty rental,BigDecimal penaltyAmount) {
    	EncryptionDecryption endc = new EncryptionDecryption("abcdefghijklmnr");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(byteArrayOutputStream);

            PdfDocument pdfDocument = new PdfDocument(writer);
            pdfDocument.setDefaultPageSize(PageSize.A4);
            Document document = new Document(pdfDocument);

            PdfFont font = PdfFontFactory.createFont(BaseFont.TIMES_ROMAN, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);

            Paragraph libraryTitle = new Paragraph("HumWorld Library")
                    .setFont(font)
                    .setFontSize(24)
                    .setBold()
                    .setFontColor(Color.BLACK)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(libraryTitle);

            Paragraph title = new Paragraph("Penalty Payment Confirmation Receipt")
                    .setFont(font)
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setItalic();
            document.add(title);

            document.add(new Paragraph("\n"));

            LocalDateTime localdateNow = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-YYYY hh:mm:ss");
            String formattedStart = localdateNow.format(formatter);

            document.add(new Paragraph("Member Name: " + endc.decrypt(rental.getRentalTransaction().getMember().getMemberName()))
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());
            document.add(new Paragraph("Book Title: " + rental.getRentalTransaction().getBook().getTitle())
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());
            document.add(new Paragraph("Penalty Reason: " + rental.getReason())
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());
            document.add(new Paragraph("Base Penalty Added: " + rental.getAmount()+" $.")
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());
            document.add(new Paragraph("Extra Penalty Status: " + rental.getExtraPenaltyAddedFlag())
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());

            document.add(new Paragraph("\nRental Penalty Information:")
                    .setFont(font)
                    .setBold()
                    .setFontSize(14)
                    .setItalic());
            document.add(new Paragraph("Transaction ID: " + rental.getRentalTransaction().getTransactionId())
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());
            document.add(new Paragraph("Amount Paid: " +penaltyAmount + " $.")
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());
            document.add(new Paragraph("Payment Date: " + formattedStart)
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());

            document.add(new Paragraph("\nPayment Status: SUCCESS")
                    .setFont(font)
                    .setBold()
                    .setFontColor(Color.BLUE)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic());

            String signaturePath = "C:\\Users\\kalai\\Downloads\\sign.png";
            Image signatureImage = new Image(ImageDataFactory.create(signaturePath));
            signatureImage.scaleToFit(100, 80); 
            
            float signatureX = pdfDocument.getDefaultPageSize().getWidth() - signatureImage.getImageScaledWidth() - 20;
            float signatureY = 290; 
            signatureImage.setFixedPosition(signatureX, signatureY);
            document.add(signatureImage);
            Paragraph managerText = new Paragraph("Manager, HumWorld Library")
                    .setFont(font)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setItalic()
                    .setFontSize(12).setBold()
                    .setFontColor(Color.BLACK);

            managerText.setFixedPosition(signatureX+10, signatureY - 30, 100); 
            document.add(managerText);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return byteArrayOutputStream.toByteArray();
    
    }


	
	public void generateTransactionData(MemberEntity memberEntity, StringBuilder bookDetails) throws IOException {// Assuming EncryptionDecryption is a valid class
		EncryptionDecryption endc = new EncryptionDecryption("abcdefghijklmnr");

		String path = "C:\\Users\\kalai\\Documents\\GeneratedPDF\\BorrowedBookby_" + endc.decrypt(memberEntity.getMemberName()) + ".pdf";
		PdfWriter writer = new PdfWriter(path);
		PdfDocument pdfDoc = new PdfDocument(writer);
		Document document = new Document(pdfDoc);

		PdfFont font = PdfFontFactory.createFont(BaseFont.TIMES_ROMAN, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
		document.setFont(font);

		float[] columnWidths = {1, 3, 1, 1, 2};
		Table table = new Table(columnWidths);

		table.addCell(new Cell().add(new Paragraph("Transaction ID")));
		table.addCell(new Cell().add(new Paragraph("Book Title")));
		table.addCell(new Cell().add(new Paragraph("Book ID")));
		table.addCell(new Cell().add(new Paragraph("Quantity Borrowed")));
		table.addCell(new Cell().add(new Paragraph("Return Due Date")));

		String[] transactions = bookDetails.toString().split("\n-----------------------------------------------\n");

		for (String transaction : transactions) {
		    System.out.println("Processing transaction: " + transaction);

		    String[] details = transaction.split("\n");

		    if (details.length == 5) {
		        String transactionId = details[0].split(":")[1].trim();
		        String bookTitle = details[1].split(":")[1].trim();
		        String bookId = details[2].split(":")[1].trim();
		        String quantityBorrowed = details[3].split(":")[1].trim();
		        String returnDueDate = details[4].split(":")[1].trim();

		        table.addCell(new Cell().add(new Paragraph(transactionId)));
		        table.addCell(new Cell().add(new Paragraph(bookTitle)));
		        table.addCell(new Cell().add(new Paragraph(bookId)));
		        table.addCell(new Cell().add(new Paragraph(quantityBorrowed)));
		        table.addCell(new Cell().add(new Paragraph(returnDueDate)));
		    } else {
		    	System.out.println("Invalid transaction format: " + transaction);
		    }
		}

		document.add(table);

		document.close();
}


}
