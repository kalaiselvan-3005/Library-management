package Com.LibrarySystem.DTO;



public class BookReturnStatus {
    private Long transactionId;     
    private Long bookId;            
    private int updatedStockCount;  
    private BooReturnStatusENUM returnStatus;      

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public int getUpdatedStockCount() {
        return updatedStockCount;
    }

    public void setUpdatedStockCount(int updatedStockCount) {
        this.updatedStockCount = updatedStockCount;
    }

    
    public BooReturnStatusENUM getReturnStatus() {
		return returnStatus;
	}

	public void setReturnStatus(BooReturnStatusENUM returnStatus) {
		this.returnStatus = returnStatus;
	}

	public BookReturnStatus(Long transactionId, Long bookId, int updatedStockCount, BooReturnStatusENUM returnStatus) {
		super();
		this.transactionId = transactionId;
		this.bookId = bookId;
		this.updatedStockCount = updatedStockCount;
		this.returnStatus = returnStatus;
	}

	@Override
    public String toString() {
        return "BookReturnStatus{" +
                "transactionId=" + transactionId +
                ", bookId=" + bookId +
                ", updatedStockCount=" + updatedStockCount +
                ", bookStatus='" + returnStatus + '\'' +
                '}';
    }
}
