package Com.LibrarySystem.DTO;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import Com.LibrarySystem.Validation.FutureDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 
 */
public class MemberDTO {

    private Long memberId;
    
    private Long memberIdentity;

    @NotEmpty(message = "Name must not be empty.")
    @Size(min = 4, max = 25, message = "Name should be between 4 and 25 characters.")
    @Pattern(regexp = "^[A-Za-z\\s]+$", message = "Name should only contain alphabets and spaces, and must not contain numbers.")
    @JsonSerialize(using = CapitalizeSerialize.class)
    private String memberName;
	
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate memberShipStartDate;

    @NotNull(message = "Membership end date must not be null.")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @FutureDate(message = "MemberShipEnd Date should be future")
    private LocalDate memberShipEndDate;

    private String memberShipStatus = "ACTIVE";

    @NotBlank(message = "Member's address should not empty !")
    private String memberaddress;

    @NotEmpty(message = "Mobile number must not be empty.")
    @Pattern(regexp = "^\\+\\d{1,3}\\s?[6-9][0-9]{9}$", message = "Mobile number must be valid. It should start with a valid country code (e.g., +91), followed by a space (optional), and then 10 digits starting with 6-9.")
    private String memberMobileNumber;

    @NotNull(message = "Work status must not be null.")
    @Pattern(regexp = "(?i)^(EMPLOYED|STUDENT|UNEMPLOYEE)$", message = "Work status must be either 'EMPLOYED', 'STUDENT', or 'UNEMPLOYEE' (case-insensitive).")
    private String memberWorkStatus;

    @NotEmpty(message = "Email must not be empty.")
    @Email(message = "Email should be valid.")
    private String memberEmail;

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public LocalDate getMemberShipStartDate() {
        return memberShipStartDate;
    }

    public void setMemberShipStartDate(LocalDate memberShipStartDate) {
        this.memberShipStartDate = memberShipStartDate;
    }

    public LocalDate getMemberShipEndDate() {
        return memberShipEndDate;
    }

    public void setMemberShipEndDate(LocalDate memberShipEndDate) {
        this.memberShipEndDate = memberShipEndDate;
    }

    public String getMemberShipStatus() {
        return memberShipStatus;
    }

    public void setMemberShipStatus(String memberShipStatus) {
        this.memberShipStatus = memberShipStatus;
    }

    public String getMemberaddress() {
        return memberaddress;
    }

    public void setMemberaddress(String memberaddress) {
        this.memberaddress = memberaddress;
    }

    public String getMemberMobileNumber() {
        return memberMobileNumber;
    }

    public void setMemberMobileNumber(String memberMobileNumber) {
        this.memberMobileNumber = memberMobileNumber;
    }

    public String getMemberWorkStatus() {
        return memberWorkStatus;
    }

    public void setMemberWorkStatus(String memberWorkStatus) {
        this.memberWorkStatus = memberWorkStatus;
    }

    public String getMemberEmail() {
        return memberEmail;
    }

    public void setMemberEmail(String memberEmail) {
        this.memberEmail = memberEmail;
    }

	public Long getMemberIdentity() {
		return memberIdentity;
	}

	public void setMemberIdentity(Long memberIdentity) {
		this.memberIdentity = memberIdentity;
	}
    
}
