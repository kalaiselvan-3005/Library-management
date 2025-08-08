package Com.LibrarySystem.Service;


import java.time.LocalDate;
import java.util.List;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DTO.MemberDTO;
import jakarta.validation.Valid;

public interface MemberService {
	
	public APIResponse<String> greet();

	public APIResponse<?> registerMember(MemberDTO memberDTO);
	
	public APIResponse<?> getAllMembers(int length, int start, String search,String order,String memberStatusFilter);

	public APIResponse<?> getMemberById(Long memberId);

	List<MemberDTO> findExpiredMembers(LocalDate currentDate);

	public APIResponse<?> getMemberByStatus(String memberShipStatus);

	public APIResponse<?> getMemberByStatusandID(Long memberId, String memberShipStatus);

	public APIResponse<?> updateMemberStatus(Long memberId, @Valid LocalDate membershipEndDate, String status);

	public APIResponse<?> updateMemberDetails(MemberDTO memberDTO);





}
