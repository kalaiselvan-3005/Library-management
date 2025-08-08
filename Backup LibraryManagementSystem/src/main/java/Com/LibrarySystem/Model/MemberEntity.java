package Com.LibrarySystem.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "Library_Members")
public class MemberEntity {
    
    @Id
    @Column(name = "member_id")
    private Long memberId;
    
    @Column(name = "member_identity")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long memberIdentity;

    @Column(name = "member_name", nullable = false)
    private String memberName;

    @Column(name = "membership_start_date", nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate memberShipStartDate;

    @Column(name = "membership_end_date", nullable = true)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate memberShipEndDate;

    @Column(name = "membership_status", nullable = false)
    private String memberShipStatus = "ACTIVE";

    @Column(name = "membership_address")
    private String memberaddress;

    @Column(name = "member_mobile_number", nullable = false)
    private String memberMobileNumber;

    @Column(name = "membership_work_status", nullable = false)
    private String memberWorkStatus;
    
    @Column(name = "member_email", nullable = false,unique = true)
    private String memberEmail;
    
    @Column(name = "created_date")
    private LocalDateTime createdDate;
    
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @JsonIgnore
    @OneToMany(mappedBy = "book")
    private List<RentalTransactionsModel> rentalTransactionsModels;
    
    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public LocalDateTime getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(LocalDateTime updatedDate) {
		this.updatedDate = updatedDate;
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

    public List<RentalTransactionsModel> getRentalTransactionsModels() {
        return rentalTransactionsModels;
    }

    public void setRentalTransactionsModels(List<RentalTransactionsModel> rentalTransactionsModels) {
        this.rentalTransactionsModels = rentalTransactionsModels;
    }

    public Long getMemberIdentity() {
		return memberIdentity;
	}

	public void setMemberIdentity(Long memberIdentity) {
		this.memberIdentity = memberIdentity;
	}

	public MemberEntity(Long memberId, Long memberIdentity, String memberName, LocalDate memberShipStartDate,
			LocalDate memberShipEndDate, String memberShipStatus, String memberaddress, String memberMobileNumber,
			String memberWorkStatus, String memberEmail, LocalDateTime createdDate, LocalDateTime updatedDate,
			List<RentalTransactionsModel> rentalTransactionsModels) {
		super();
		this.memberId = memberId;
		this.memberIdentity = memberIdentity;
		this.memberName = memberName;
		this.memberShipStartDate = memberShipStartDate;
		this.memberShipEndDate = memberShipEndDate;
		this.memberShipStatus = memberShipStatus;
		this.memberaddress = memberaddress;
		this.memberMobileNumber = memberMobileNumber;
		this.memberWorkStatus = memberWorkStatus;
		this.memberEmail = memberEmail;
		this.createdDate = createdDate;
		this.updatedDate = updatedDate;
		this.rentalTransactionsModels = rentalTransactionsModels;
	}

	public MemberEntity() {
    }

    @Override
    public String toString() {
        return "MemberEntity [memberEmail=" + memberEmail + "]";
    }
}
