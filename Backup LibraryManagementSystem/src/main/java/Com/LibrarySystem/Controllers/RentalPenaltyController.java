package Com.LibrarySystem.Controllers;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.Service.RentalPenaltyService;

@RestController

@RequestMapping(value = "/Penalty")
public class RentalPenaltyController {
	@Autowired
	private RentalPenaltyService rentalPenaltyService;

	@RequestMapping(path = "/add", method = RequestMethod.POST)
	public ResponseEntity<APIResponse<?>> addPenalty(@RequestParam("TransactionId") Long rentalTransactionId,
			@RequestParam BigDecimal amount, @RequestParam String reason) {
		APIResponse<?> response = rentalPenaltyService.addPenalty(rentalTransactionId, amount, reason);
		return ResponseEntity.status(response.getStatus()).body(response);
	}
	
	@RequestMapping(path = "/pay", method = RequestMethod.POST)
	public ResponseEntity<APIResponse<?>> payPenaltyBy(@RequestParam("penaltyId") Long penaltyId,
			@RequestParam("amount") BigDecimal amount) {
		System.out.println("pay controller");
		APIResponse<?> response = rentalPenaltyService.payPenalty(penaltyId, amount);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getPenalty", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getAllPenalty(
			@RequestParam("length") int length, @RequestParam("start") int start,
			@RequestParam(required = false,value = "searchColumn") String searchColumn,@RequestParam(value = "searchValue",required = false) String searchValue,@RequestParam("order") String order,@RequestParam(value = "paymentStatus",required =false) String paymentStatus) {
		APIResponse<?> response = rentalPenaltyService.getAllPenalty(length, start, searchColumn,searchValue,order,paymentStatus);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

}
