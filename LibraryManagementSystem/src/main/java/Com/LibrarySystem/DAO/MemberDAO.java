package Com.LibrarySystem.DAO;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import Com.LibrarySystem.DTO.MemberDTO;
import Com.LibrarySystem.Model.MemberEntity;

public interface MemberDAO {

	String greet();

	boolean isMobileNumberRegistered(String memberMobileNumber);

	void saveMember(MemberEntity member);

	void updateMemberDetails(Long id, MemberEntity entity);

	MemberEntity findMemberById(Long memberId );
	
	Map<String, Object> getAllMemberDetails(int length, int start, String search, String order,String memberStatusFilter);

	List<MemberDTO> findExpiredMembers(LocalDate currentDate);

	List<MemberDTO> getMemberByStatus(String memberShipStatus);

	boolean isEmailregistered(String memberEmail);

	boolean isMobileNumberRegisteredExceptId(String mobileNumber, Long memberId);

	boolean isEmailRegisteredExceptId(String email, Long memberId);

	boolean isMemberIdExists(long memberId);

	long maxIdentity();

	void updateMemeberStatus(MemberEntity memberEntity);


}
