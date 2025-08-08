package Com.LibrarySystem.Controllers;

import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DTO.MemberDTO;
import Com.LibrarySystem.DTO.ResponseStatus;
import Com.LibrarySystem.Service.MemberService;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/Members")
@Validated
public class MemberController {
	@Autowired
	private MemberService memberservice;

	@RequestMapping(path = "/Members/Members/", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<String>> getGreet() {
		APIResponse<String> response = memberservice.greet();
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/registerMember", method = RequestMethod.POST)
	public ResponseEntity<APIResponse<?>> registerMember(@Valid @RequestBody MemberDTO memberDTO) {
		APIResponse<?> response = memberservice.registerMember(memberDTO);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/updateMemberStatus", method = RequestMethod.PUT)
	public ResponseEntity<APIResponse<?>> updateMemberStatus(@RequestParam(name = "id") Long memberId,@RequestParam("status") String status,
	                                                      @Valid @RequestParam(required = false, name = "membershipEndDate") LocalDate membershipEndDate) {
	    if (membershipEndDate != null && membershipEndDate.isBefore(LocalDate.now())) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	            .body(new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE, "Membership end date should be in the futre!"));
	    }
	    APIResponse<?> response = memberservice.updateMemberStatus(memberId, membershipEndDate, status);
	    System.out.println("Response Status: " + response.getStatus());
	    return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/updateMemberDetails", method = RequestMethod.PUT)
	public ResponseEntity<APIResponse<?>> updateMemberData(
			@RequestBody MemberDTO memberDTO) {
		APIResponse<?> response = memberservice.updateMemberDetails(memberDTO);
		return ResponseEntity.status(response.getStatus()).body(response);
	}
	
	@RequestMapping(path = "/getAllMembers",method = RequestMethod.GET)
		public ResponseEntity<APIResponse<?>> getAllMembers(
		        @RequestParam("length") int length,
		        @RequestParam("start") int start,
		        @RequestParam("order") String order,@RequestParam(value = "search",required = false) String search,@RequestParam(value = "memberStatusFilter",required = false) String memberStatusFilter){
		System.out.println("from controller");
		APIResponse<?> response = memberservice.getAllMembers( length, start, search,order,memberStatusFilter);
	    return ResponseEntity.status(response.getStatus()).body(response);}

	@RequestMapping(path = "/getMemberById/{memberId}", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getMemberById(@PathVariable Long memberId) {
		APIResponse<?> response = memberservice.getMemberById(memberId);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getMemberByStatus", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getMemberByStatus(@RequestParam String memberShipStatus) {
		APIResponse<?> response = memberservice.getMemberByStatus(memberShipStatus);
		return ResponseEntity.status(response.getStatus()).body(response);
	}

	@RequestMapping(path = "/getByStatusOrId", method = RequestMethod.GET)
	public ResponseEntity<APIResponse<?>> getByStatusIdAll(@RequestParam(name = "id", required = false) Long memberId,
			@RequestParam(name = "status", required = false) String memberShipStatus) {
		APIResponse<?> response = memberservice.getMemberByStatusandID(memberId, memberShipStatus);
		return ResponseEntity.status(response.getStatus()).body(response);

	}

}
