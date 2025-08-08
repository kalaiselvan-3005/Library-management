package Com.LibrarySystem.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AddExtraPenaltyDTO {

    private Long penaltyId;
    private String memberEmail;
    private BigDecimal amount;
    private LocalDate returnDueDate;
    private Character extraPenaltyAddedFlg;
    public Long getPenaltyId() {
        return penaltyId;
    }

    public void setPenaltyId(Long penaltyId) {
        this.penaltyId = penaltyId;
    }

    public String getMemberEmail() {
        return memberEmail;
    }

    public void setMemberEmail(String memberEmail) {
        this.memberEmail = memberEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

	public LocalDate getReturnDueDate() {
		return returnDueDate;
	}

	public void setReturnDueDate(LocalDate returnDueDate) {
		this.returnDueDate = returnDueDate;
	}

	public Character getExtraPenaltyAddedFlg() {
		return extraPenaltyAddedFlg;
	}

	public void setExtraPenaltyAddedFlg(Character extraPenaltyAddedFlg) {
		this.extraPenaltyAddedFlg = extraPenaltyAddedFlg;
	}
}
