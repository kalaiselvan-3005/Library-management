
package Com.LibrarySystem.ServiceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import Com.LibrarySystem.Configuration.APIResponse;
import Com.LibrarySystem.DAO.MemberDAO;
import Com.LibrarySystem.DTO.MemberConverter;
import Com.LibrarySystem.DTO.MemberDTO;
import Com.LibrarySystem.DTO.ResponseStatus;
import Com.LibrarySystem.Model.MemberEntity;
import Com.LibrarySystem.Scheduler.MailService;
import Com.LibrarySystem.Service.MemberService;
import Com.LibrarySystem.EncryptorDecryptor.EncryptionDecryption;

@Service
public class MemberServiceImpl implements MemberService {
	
	private final static String MEMBER_ACTIVE="ACTIVE";
	
	private final static String MEMBER_DEACTIVE="DEACTIVE";
	
	private final static String MEMBER_DELETED="DELETE";
	
	
	@Autowired
	private MemberDAO memberDao;

	@Autowired
	private MemberConverter memberConvert;

	@Autowired
	MailService mailService;

	private final EncryptionDecryption encryptorDecryptor;

	public MemberServiceImpl() {
		this.encryptorDecryptor = new EncryptionDecryption("abcdefghijklmnr");
	}

	@Override
	public APIResponse<String> greet() {
		String Data = memberDao.greet();
		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, Data);
	}

	@Override
	public APIResponse<?> registerMember(MemberDTO memberDTO) {
		String encryptedEmail = encryptorDecryptor.encrypt(memberDTO.getMemberEmail());
		memberDTO.setMemberEmail(memberDTO.getMemberEmail());

		if (memberDao.isEmailregistered(encryptedEmail)) {
			return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Email is already registered.");
		}

		if (memberDao.isMobileNumberRegistered(memberDTO.getMemberMobileNumber())) {
			return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE, "Mobile number is already registered.");
		}

		memberDTO.setMemberShipStartDate(LocalDate.now());
		encryptMemberData(memberDTO);

		Long memberId = generateRandomMemberId();
		memberDTO.setMemberId(memberId);

		Long memberIdentity = generateUniqueSequenceNumber();
		memberDTO.setMemberIdentity(memberIdentity);

		MemberEntity memberEntity = memberConvert.prepareMemberModel(memberDTO);

		try {
			LocalDateTime localtime = LocalDateTime.now();
			memberEntity.setCreatedDate(localtime);

			memberDao.saveMember(memberEntity);

			mailService.sendRegisterationEmail(encryptorDecryptor.decrypt(memberDTO.getMemberEmail()), memberId);

			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS,
					"Member successfully registered with the MemberId: " + memberEntity.getMemberId());
		} catch (Exception e) {
			e.printStackTrace();
			return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR,ResponseStatus.FAILURE,
					"An error occurred while registering the member: " + e.getMessage());
		}
	}

	private Long generateRandomMemberId() {
		Random randomId = new Random();
		long memberId = 100000 + randomId.nextInt(900000);

		while (memberDao.isMemberIdExists(memberId)) {
			memberId = 100000 + randomId.nextInt(900000);
		}

		return memberId;
	}

	public synchronized Long generateUniqueSequenceNumber() {
		long currentSequence = memberDao.maxIdentity();
		return ++currentSequence;
	}

	@Override
	public APIResponse<?> updateMemberStatus(Long id, LocalDate memberShipEndDate, String status) {
		if (status == null) {
			return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Status should not be null.");
		}

		if (!status.equalsIgnoreCase(MEMBER_ACTIVE) && !status.equalsIgnoreCase(MEMBER_DEACTIVE)
				&& !status.equalsIgnoreCase(MEMBER_DELETED)) {
			return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE,
					"Invalid status. Valid statuses are ACTIVE, DEACTIVE, or DELETED.");
		}

		MemberEntity memberEntity = memberDao.findMemberById(id);
		if (memberEntity == null) {
			return new APIResponse<>(HttpStatus.NOT_FOUND,ResponseStatus.FAILURE, "No member found with this Id: " + id);
		}

		if (status.equalsIgnoreCase(memberEntity.getMemberShipStatus())) {
			if (memberEntity.getMemberShipStatus().equalsIgnoreCase(MEMBER_ACTIVE)) {
				return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Member is already Active!");
			} else if (memberEntity.getMemberShipStatus().equalsIgnoreCase(MEMBER_DEACTIVE)) {
				return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Member is already Deactivated!");
			} else if (memberEntity.getMemberShipStatus().equalsIgnoreCase(MEMBER_DELETED)) {
				return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Member is already Deleted!");
			}
		}
		memberEntity.setMemberShipStatus(status.toUpperCase());
		memberEntity.setMemberShipEndDate(memberShipEndDate != null ? memberShipEndDate : LocalDate.now().plusMonths(3));
		memberEntity.setUpdatedDate(LocalDateTime.now());
		memberDao.updateMemeberStatus(memberEntity);
		
		String email = encryptorDecryptor.decrypt(memberEntity.getMemberEmail());

		if (status.equalsIgnoreCase(MEMBER_ACTIVE)) {
			mailService.accountStatusUpdateMail(email, memberShipEndDate, status);
			System.out.println("Account activation email sent");
		} else if (status.equalsIgnoreCase(MEMBER_DEACTIVE)) {
			mailService.accountStatusUpdateMail(email, memberShipEndDate, status);
			System.out.println("Account Deactivation email sent");
		} else {
			mailService.accountStatusUpdateMail(email, memberShipEndDate, status);
			System.out.println("Account Deleted email sent");
		}
		System.out.println("Member status updated to " + status + " successfully");

		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Member Status updated to " + status + " successfully.");
	}

	@Override
	public APIResponse<?> updateMemberDetails(MemberDTO memberDTO) {
		Long id = memberDTO.getMemberId();
		if (id == null) {
			return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Member ID is required.");
		}
		MemberEntity existingMemberEntity = memberDao.findMemberById(id);
		if (existingMemberEntity == null) {
			return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "Member not found with ID: " + id);
		}

		if (memberDTO.getMemberName() != null) {
		    String memberName = memberDTO.getMemberName();
		    if (memberName.matches("^[a-zA-Z]{4,20}$")) {
		        existingMemberEntity.setMemberName(encryptorDecryptor.encrypt(memberName));
		    } else {
		        return new APIResponse< >(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE,"member name should be contains alphabets with 4 to 20 characters");
		        }
		}


		if (memberDTO.getMemberMobileNumber() != null) {
			String mobileNumberPattern = "^\\+\\d{1,3}\\s?[6-9][0-9]{9}$";
			if (!Pattern.matches(mobileNumberPattern, memberDTO.getMemberMobileNumber())) {
				return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE,
						"Mobile number must be valid. It should start with a valid country code (e.g., +91), followed by a space (optional), and then 10 digits starting with 6-9.");
			}
			if (isMobileNumberTaken(memberDTO.getMemberMobileNumber(), id)) {
				return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE,
						"Mobile number is already registered to another member.");
			}
			existingMemberEntity.setMemberMobileNumber(memberDTO.getMemberMobileNumber());
		}

		if (memberDTO.getMemberShipEndDate() != null) {
			existingMemberEntity.setMemberShipEndDate(memberDTO.getMemberShipEndDate());
		}

		if (memberDTO.getMemberWorkStatus() != null) {
			String workStatusPattern = "(?i)^(EMPLOYED|STUDENT|UNEMPLOYEE)$";
			if (!Pattern.matches(workStatusPattern, memberDTO.getMemberWorkStatus())) {
				return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE,
						"Work status must be either 'EMPLOYED', 'STUDENT', or 'UNEMPLOYEE' (case-insensitive).");
			}
			existingMemberEntity.setMemberWorkStatus(memberDTO.getMemberWorkStatus());
		}

		if (memberDTO.getMemberaddress() != null) {
			existingMemberEntity.setMemberaddress(encryptorDecryptor.encrypt(memberDTO.getMemberaddress()));
		}

		if (memberDTO.getMemberEmail() != null) {
			String emailPattern = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
			if (!Pattern.matches(emailPattern, memberDTO.getMemberEmail())) {
				return new APIResponse<>(HttpStatus.BAD_REQUEST, ResponseStatus.FAILURE, "Invalid email format.");
			}
			String encryptedEmail = encryptorDecryptor.encrypt(memberDTO.getMemberEmail());

			if (isEmailTaken(encryptedEmail, id)) {
				return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE,
						"Email is already registered to another member.");
			}
			existingMemberEntity.setMemberEmail(encryptedEmail);
		}

		String decryptedEmail = encryptorDecryptor.decrypt(existingMemberEntity.getMemberEmail());
		mailService.memberDetailsUpdateEmail(decryptedEmail);
		existingMemberEntity.setUpdatedDate(LocalDateTime.now());
		memberDao.updateMemberDetails(id, existingMemberEntity);
		return new APIResponse<>(HttpStatus.OK,ResponseStatus.SUCCESS, "Member data updated successfully.");
	}

	private boolean isMobileNumberTaken(String mobileNumber, Long memberId) {
		return memberDao.isMobileNumberRegisteredExceptId(mobileNumber, memberId);
	}

	private boolean isEmailTaken(String email, Long memberId) {
		return memberDao.isEmailRegisteredExceptId(email, memberId);
	}

	@Override
	public APIResponse<?> getAllMembers(int length, int start, String search, String order,String memberStatusFilter) {
		Map<String, Object> mappedMembersData = memberDao.getAllMemberDetails(length, start, search, order,memberStatusFilter);
		if (mappedMembersData == null) {
			System.err.println("no data fetched");
		}
		List<MemberDTO> memberDTO = (List<MemberDTO>) mappedMembersData.get("data");

		if (memberDTO == null || memberDTO.isEmpty()) {
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.FAILURE, "No data found");
		}
		for (MemberDTO member : memberDTO) {
			try {
				decryptMemberData(member);
			} catch (Exception e) {
				return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR,ResponseStatus.FAILURE, "Decryption error for member data");
			}
		}

		Map<String, Object> response = new HashMap<>();
		response.put("totalRecords", mappedMembersData.get("totalRecords"));
		response.put("fetchedRecords", mappedMembersData.get("fetchedRecords"));
		response.put("data", memberDTO);

		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, response);
	}

	@Override
	public APIResponse<?> getMemberById(Long memberId) {
		MemberEntity memberEntity = memberDao.findMemberById(memberId);
		MemberDTO memberDTO = MemberConverter.prepareMemberDTO(memberEntity);
		System.out.println("data has changed model to dto");
		if (memberEntity != null) {
			decryptMemberData(memberDTO);
			return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, memberDTO);
		} else {
			return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "No Member found with this Id: " + memberId);
		}
	}

	private void encryptMemberData(MemberDTO memberDTO) {
		memberDTO.setMemberName(encryptorDecryptor.encrypt(memberDTO.getMemberName()));
		memberDTO.setMemberaddress(encryptorDecryptor.encrypt(memberDTO.getMemberaddress()));
		memberDTO.setMemberEmail(encryptorDecryptor.encrypt(memberDTO.getMemberEmail()));
	}

	private void decryptMemberData(MemberDTO memberDTO) {
		memberDTO.setMemberName(encryptorDecryptor.decrypt(memberDTO.getMemberName()));
		memberDTO.setMemberaddress(encryptorDecryptor.decrypt(memberDTO.getMemberaddress()));
		memberDTO.setMemberEmail(encryptorDecryptor.decrypt(memberDTO.getMemberEmail()));
	}

	@Override
	public List<MemberDTO> findExpiredMembers(LocalDate currentDate) {
		List<MemberDTO> memberDTO = memberDao.findExpiredMembers(currentDate);
		return memberDTO;
	}

	@Override
	public APIResponse<?> getMemberByStatus(String memberShipStatus) {
		List<MemberDTO> ListmemberDTO = memberDao.getMemberByStatus(memberShipStatus);

		if (ListmemberDTO == null || ListmemberDTO.isEmpty()) {
			return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "No Member Found With this Status !");
		}

		int size = ListmemberDTO.size();
		System.out.println("----------------------" + "Total record fetched : " + size + "-------------------");

		for (MemberDTO memberDTO : ListmemberDTO) {
			try {
				memberDTO.setMemberName(encryptorDecryptor.decrypt(memberDTO.getMemberName()));
				memberDTO.setMemberEmail(encryptorDecryptor.decrypt(memberDTO.getMemberEmail()));
				memberDTO.setMemberaddress(encryptorDecryptor.decrypt(memberDTO.getMemberaddress()));
			} catch (Exception e) {
				return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, ResponseStatus.FAILURE,
						new ArrayList<>());
			}
		}

		return new APIResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, ListmemberDTO);
	}

	@Override
	public APIResponse<?> getMemberByStatusandID(Long memberId, String memberShipStatus) {
		if (memberId != null) {
			MemberEntity memberEntity = memberDao.findMemberById(memberId);
			if (memberEntity == null) {
				return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE, "Member not found with this id : " + memberId);
			}
			MemberDTO memberDTO = memberConvert.prepareMemberDTO(memberEntity);

			decryptMemberData(memberDTO);
			return new APIResponse<>(HttpStatus.OK,ResponseStatus.SUCCESS, memberDTO);
		}
		if (memberShipStatus != null) {
			List<MemberDTO> listMemberDTO = memberDao.getMemberByStatus(memberShipStatus);
			if (listMemberDTO == null || listMemberDTO.isEmpty()) {
				return new APIResponse<>(HttpStatus.NOT_FOUND, ResponseStatus.FAILURE,
						"No members found with the given membership status");
			}

			for (MemberDTO memberDto : listMemberDTO) {
				decryptMemberData(memberDto);
			}
			return new APIResponse<>(HttpStatus.OK,ResponseStatus.SUCCESS, listMemberDTO);
		}
		return new APIResponse<>(HttpStatus.BAD_REQUEST,ResponseStatus.FAILURE,
				"Invalid request. Either memberId or memberShipStatus must be provided.");
	}

}
