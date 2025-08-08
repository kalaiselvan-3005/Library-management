package Com.LibrarySystem.Model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Component
@Table(name = "library_penalty", uniqueConstraints = { @UniqueConstraint(columnNames = { "transaction_id" }) })
public class RentalPenalty {

	@Id
	@Column(name = "penalty_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long penaltyId;

	@ManyToOne
	@JoinColumn(name = "transaction_id")
	@JsonIgnore
	private RentalTransactionsModel rentalTransaction;

	@Column(name = "amount", nullable = false)
	private BigDecimal amount;

	@Column(name = "reason", nullable = false)
	private String reason;

	@Column(name = "status", nullable = false)
	private String status;

	@Column(name = "payment_date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate paymentDate;

	@Column(name = "payment_init_date")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate paymentInitializedDate;
	
	@Column(name = "Extra_Penalty_Added")
	private Character ExtraPenaltyAddedFlag='N';
	
	@Column(name ="Last_Penalty_Added_ON")
	private LocalDateTime lastExtraPenaltyAddedDate;
	
	@Column(name="extra_Penalty_Amount")
	private BigDecimal ExtraPenaltyAmount = BigDecimal.ZERO;
	
	@Column(name = "created_date")
	 @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDateTime createdDate;
	
	@Column(name = "updated_date")
	 @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDateTime updatedDate;
	
	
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

	public LocalDate getPaymentInitializedDate() {
		return paymentInitializedDate;
	}

	public void setPaymentInitializedDate(LocalDate paymentInitializedDate) {
		this.paymentInitializedDate = paymentInitializedDate;
	}

	public Long getPenaltyId() {
		return penaltyId;
	}

	public void setPenaltyId(Long penaltyId) {
		this.penaltyId = penaltyId;
	}

	public RentalTransactionsModel getRentalTransaction() {
		return rentalTransaction;
	}

	public void setRentalTransaction(RentalTransactionsModel rentalTransaction) {
		this.rentalTransaction = rentalTransaction;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDate getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(LocalDate paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Character getExtraPenaltyAddedFlag() {
		return ExtraPenaltyAddedFlag;
	}

	public void setExtraPenaltyAddedFlag(Character extraPenaltyAddedFlag) {
		ExtraPenaltyAddedFlag = extraPenaltyAddedFlag;
	}

	public LocalDateTime getLastExtraPenaltyAddedDate() {
		return lastExtraPenaltyAddedDate;
	}

	public void setLastExtraPenaltyAddedDate(LocalDateTime lastExtraPenaltyAddedDate) {
		this.lastExtraPenaltyAddedDate = lastExtraPenaltyAddedDate;
	}

	public BigDecimal getExtraPenaltyAmount() {
		return ExtraPenaltyAmount;
	}

	public void setExtraPenaltyAmount(BigDecimal extraPenaltyAmount) {
		ExtraPenaltyAmount = extraPenaltyAmount;
	}
}
