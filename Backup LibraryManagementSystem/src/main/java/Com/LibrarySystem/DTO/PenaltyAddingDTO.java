package Com.LibrarySystem.DTO;


public class PenaltyAddingDTO {
	private Long penaltyId;
	private Object paymentInitializedDate;
	public Long getPenaltyId() {
		return penaltyId;
	}
	public void setPenaltyId(Long penaltyId) {
		this.penaltyId = penaltyId;
	}
	public void setPaymentInitializedDate(Object paymentInitializedDate) {
		this.paymentInitializedDate = paymentInitializedDate;
	}
	public Object getPaymentInitializedDate() {
		return paymentInitializedDate;
	}

}
