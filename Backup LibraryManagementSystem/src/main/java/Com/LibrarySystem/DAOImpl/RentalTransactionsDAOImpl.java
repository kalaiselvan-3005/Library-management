package Com.LibrarySystem.DAOImpl;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Criteria;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.query.Query;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import Com.LibrarySystem.DAO.RentalTransactionsDAO;
import Com.LibrarySystem.DTO.AlertDTO;
import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.DTO.PDFReportDTO;
import Com.LibrarySystem.DTO.RentalTransactionDTO;
import Com.LibrarySystem.DTO.TransactionAllPaginationDTO;
import Com.LibrarySystem.Model.BookModel;
import Com.LibrarySystem.Model.RentalTransactionsModel;
import jakarta.transaction.Transactional;

@Repository
public class RentalTransactionsDAOImpl implements RentalTransactionsDAO {

	@Autowired
	private SessionFactory sessionFactory;

	@Override
	@Transactional
	public void saveTransactions(RentalTransactionsModel transaction) {
		sessionFactory.getCurrentSession().persist(transaction);
	}

	@Override
	@Transactional
	public void updateRentalTransactionDetails(Long rentalTransactionId, String status, Date actualReturnedDate) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(RentalTransactionsModel.class)
				.add(Restrictions.eq("transactionId", rentalTransactionId));
		RentalTransactionsModel transaction = (RentalTransactionsModel) criteria.uniqueResult();

		if (transaction != null) {
			transaction.setUpdatedDate(LocalDateTime.now());
			transaction.setBookRentalStatus(status);
			transaction.setActualReturnedDate(actualReturnedDate);
			session.update(transaction);
		}
	}

	@Override
	@Transactional
	public void updateBookStatus(Long bookId, String status) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(BookModel.class).add(Restrictions.eq("bookId", bookId));
		BookModel book = (BookModel) criteria.uniqueResult();
		if (book != null) {
			book.setCreatedDate(LocalDateTime.now());
			book.setBookStatus(status);
			session.update(book);
		}
	}
	@Override
	@Transactional
	public List<RentalTransactionDTO> getRentedBooksByDate(Long memberId, LocalDate transactionDate) {
	    if (memberId == null || transactionDate == null) {
	        throw new IllegalArgumentException("Member ID and transaction date must not be null");
	    }

	    String transactionHistoryDate = transactionDate.toString(); 


	    Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalTransactionsModel.class)
	        .createAlias("member", "member")
	        .createAlias("book", "book")
	        .add(Restrictions.eq("member.memberId", memberId))
	        
	        .add(Restrictions.sqlRestriction("DATE(borrowed_date) = ?", transactionHistoryDate, org.hibernate.type.StringType.INSTANCE))
	        .setProjection(Projections.projectionList()
	            .add(Projections.property("transactionId"), "transactionId")
	            .add(Projections.property("book.bookId"), "bookId")
	            .add(Projections.property("book.title"), "bookTittle") 
	            .add(Projections.property("member.memberId"), "memberId")
	            .add(Projections.property("quantity"), "quantity")
				.add(Projections.property("bookReturnedCount"),"bookReturnedQuantity")
	            .add(Projections.property("borrowedDate"), "borrowedDate")
	            .add(Projections.property("returnDueDate"), "returnDueDate")
	            .add(Projections.property("actualReturnedDate"), "actualReturnedDate")
	            .add(Projections.property("bookRentalStatus"), "bookRentalStatus")
	        );

	    criteria.setResultTransformer(Transformers.aliasToBean(RentalTransactionDTO.class));
	    return criteria.list();
	}

	@Override
	@Transactional
	public List<RentalTransactionsModel> getNotReturnedBooks() {
		@SuppressWarnings("deprecation")
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalTransactionsModel.class)
				.add(Restrictions.le("returnDueDate", LocalDate.now()))
				.add(Restrictions.eq("bookRentalStatus", "Borrowed"));
		return criteria.list();
	}

	@Override
	@Transactional
	public List<BookDTO> getTop3FavoriteBooks(Long memberId) {
		Session session = sessionFactory.getCurrentSession();
		String hql = "SELECT book, COUNT(rental) FROM RentalTransactionsModel rental " + "JOIN rental.book book "
				+ "WHERE rental.member.memberId = :memberId " + "GROUP BY book " + "ORDER BY COUNT(rental) DESC";

		Query<Object[]> query = session.createQuery(hql);
		query.setParameter("memberId", memberId);
	
		query.setMaxResults(3);

		List<Object[]> result = query.getResultList();
		List<BookDTO> topBooks = new ArrayList<>();

		for (Object[] row : result) {
			BookModel bookModel = (BookModel) row[0];
			BookDTO bookDTO = new BookDTO();
			bookDTO.setBookId(bookModel.getBookId());
			bookDTO.setBookIdentity(bookModel.getBookIdentity());
			bookDTO.setTitle(bookModel.getTitle());
			bookDTO.setAuthor(bookModel.getAuthor());
			bookDTO.setBookStatus(bookModel.getBookStatus());
			bookDTO.setLanguage(bookModel.getLanguage());
			bookDTO.setBookRegistrationDate(bookModel.getBookRegistrationDate());
			bookDTO.setBookDeletedDate(bookModel.getBookDeletedDate());
			bookDTO.setBorrowedCount(bookModel.getBorrowedCount());
			bookDTO.setTotalCount(bookModel.getTotalStock());

			boolean isAvailable = bookDTO.getBookStatus().equalsIgnoreCase("Available");
			bookDTO.setAvailable(isAvailable);
			topBooks.add(bookDTO);
		}

		return topBooks;
	}

	@Transactional
	@Override
	public Map<String, Object> getAllTransaction(int length, int start, String order, Long memberId, String search,
			String bookRentalStatus) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalTransactionsModel.class)
				.createAlias("member", "member").createAlias("book", "book");

		Long totalCount = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();

		if (search != null && !search.isEmpty()) {
			try {
				Long transactionId = Long.valueOf(search);
				criteria.add(Restrictions.eq("transactionId", transactionId));
			} catch (NumberFormatException e) {
				e.printStackTrace();
			}
		}
		
		if(memberId!=null) {
			criteria.add(Restrictions.eq("member.memberId",memberId));
		}

		if (bookRentalStatus != null) {
			criteria.add(Restrictions.eq("bookRentalStatus", bookRentalStatus));
		}
		
		Long fetchedRecords = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();

		criteria.setProjection(Projections.projectionList().add(Projections.property("transactionId"), "transactionId")
				.add(Projections.property("book.bookId"), "bookId")
				.add(Projections.property("book.title"), "bookTittle")
				.add(Projections.property("member.memberId"), "memberId")
				.add(Projections.property("quantity"), "quantity")
				.add(Projections.property("bookReturnedCount"),"bookReturnedQuantity")
				.add(Projections.property("borrowedDate"), "borrowedDate")
				.add(Projections.property("returnDueDate"), "returnDueDate")
				.add(Projections.property("actualReturnedDate"), "actualReturnedDate")
				.add(Projections.property("bookRentalStatus"), "bookRentalStatus")).setFirstResult(start)
				.setMaxResults(length).setResultTransformer(Transformers.aliasToBean(TransactionAllPaginationDTO.class));

		if (order != null && !order.isEmpty()) {
			if (order.equalsIgnoreCase("ASC")) {
				criteria.addOrder(Order.asc("transactionId"));
			} else if (order.equalsIgnoreCase("DESC")) {
				criteria.addOrder(Order.desc("transactionId"));
			}
		}

		List<TransactionAllPaginationDTO> rentalDTO = criteria.list();

		Map<String, Object> result = new HashMap<>();
		result.put("totalRecords", totalCount);
		result.put("fetchedRecords", fetchedRecords);
		result.put("data", rentalDTO);

		return result;
	}

	@Override
	@Transactional
	public RentalTransactionDTO getTransactionById(Long transactionId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalTransactionsModel.class)
				.createAlias("member", "member").createAlias("book", "book")
				.add(Restrictions.eq("transactionId", transactionId));
		criteria.setProjection(Projections.projectionList().add(Projections.property("transactionId"), "transactionId")
				.add(Projections.property("book.bookId"), "bookId")
				.add(Projections.property("book.title"), "bookTittle")
				.add(Projections.property("member.memberId"), "memberId")
				.add(Projections.property("borrowedDate"), "borrowedDate")
				.add(Projections.property("quantity"), "quantity")
				.add(Projections.property("bookReturnedCount"),"bookReturnedQuantity")
				.add(Projections.property("returnDueDate"), "returnDueDate")
				.add(Projections.property("bookReturnedCount"),"bookReturnedQuantity")
				.add(Projections.property("actualReturnedDate"), "actualReturnedDate")
				.add(Projections.property("bookRentalStatus"), "bookRentalStatus"));
		criteria.setResultTransformer(Transformers.aliasToBean(RentalTransactionDTO.class));
		return (RentalTransactionDTO) criteria.uniqueResult();
	}

	@Override
	@Transactional
	public List<AlertDTO> getTransactionDetailsReturnBookBefofore3Days() {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(RentalTransactionsModel.class).createAlias("member", "member")
				.createAlias("book", "book");
		LocalDate threeDaysFromNow = LocalDate.now().plusDays(3);
		criteria.add(Restrictions.eq("returnDueDate", threeDaysFromNow));
		criteria.setProjection(Projections.projectionList().add(Projections.property("member.memberName"), "memberName")
				.add(Projections.property("member.memberEmail"), "memberEmail")
				.add(Projections.property("book.bookId"), "bookId")
				.add(Projections.property("returnDueDate"), "returnDueDate"));
		criteria.setResultTransformer(Transformers.aliasToBean(AlertDTO.class));
		return criteria.list();
	}

	@Override
	@Transactional
	public List<PDFReportDTO> getAllTransactionPDF() {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalTransactionsModel.class)
				.createAlias("member", "member").createAlias("book", "book");

		criteria.setProjection(Projections.projectionList().add(Projections.property("transactionId"), "transactionId")
				.add(Projections.property("member.memberName"), "memberName")
				.add(Projections.property("book.title"), "bookTitle")
				.add(Projections.property("borrowedDate"), "borrowedDate")
				.add(Projections.property("returnDueDate"), "returnDueDate")
				.add(Projections.property("actualReturnedDate"), "actualReturnedDate")
				.add(Projections.property("bookRentalStatus"), "bookRentalStatus"));

		criteria.setResultTransformer(Transformers.aliasToBean(PDFReportDTO.class));

		return criteria.list();
	}

	@Override
	@Transactional
	public List<RentalTransactionDTO> getNotReturnedTransactionDetails() {
		LocalDate localdate = LocalDate.now();
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalTransactionsModel.class)
				.createAlias("member", "member").createAlias("book", "book")
				.add(Restrictions.le("returnDueDate", localdate)).add(Restrictions.eq("bookRentalStatus", "Borrowed"));

		criteria.setProjection(Projections.projectionList().add(Projections.property("transactionId"), "transactionId")
				.add(Projections.property("book.bookId"), "bookId")
				.add(Projections.property("book.title"), "bookTittle")
				.add(Projections.property("member.memberId"), "memberId")
				.add(Projections.property("quantity"), "quantity")
				.add(Projections.property("bookReturnedCount"),"bookReturnedQuantity")
				.add(Projections.property("borrowedDate"), "borrowedDate")
				.add(Projections.property("returnDueDate"), "returnDueDate")
				.add(Projections.property("actualReturnedDate"), "actualReturnedDate")
				.add(Projections.property("bookRentalStatus"), "bookRentalStatus"));

		criteria.setResultTransformer(Transformers.aliasToBean(RentalTransactionDTO.class));

		return (List<RentalTransactionDTO>) criteria.list();
	}

	@Override
	@Transactional
	public RentalTransactionDTO getTransactionDetails(Long transactionId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalTransactionsModel.class)
				.createAlias("member", "member").createAlias("book", "book")
				.add(Restrictions.eq("transactionId", transactionId));
		criteria.setProjection(Projections.projectionList().add(Projections.property("transactionId"), "transactionId")
				.add(Projections.property("book.bookId"), "bookId")
				.add(Projections.property("member.memberId"), "memberId")
				.add(Projections.property("borrowedDate"), "borrowedDate")
				.add(Projections.property("returnDueDate"), "returnDueDate")
				.add(Projections.property("quantity"), "quantity")
				.add(Projections.property("bookReturnedCount"),"bookReturnedQuantity")
				.add(Projections.property("actualReturnedDate"), "actualReturnedDate")
				.add(Projections.property("bookRentalStatus"), "bookRentalStatus"));
		criteria.setResultTransformer(Transformers.aliasToBean(RentalTransactionDTO.class));
		return (RentalTransactionDTO) criteria.uniqueResult();
	}

	@Override
	@Transactional
	public RentalTransactionsModel loadTransactionById(Long rentalTransactionId) {

		return sessionFactory.getCurrentSession().get(RentalTransactionsModel.class, rentalTransactionId);
	}

	@Override
	@Transactional
	public void updateReturnedCount(Long transactionId, long newReturnedCount) {
//	        String hql = "UPDATE RentalTransactionsModel rtm SET rtm.bookReturnedCount = :newReturnedCount " +
//	                     "WHERE rtm.transactionId = :transactionId";
	        
	        LocalDateTime currentDateTime = LocalDateTime.now(); 

	        String hql="UPDATE RentalTransactionsModel rtm " +
	                "SET rtm.bookReturnedCount = :newReturnedCount, " +
	                "rtm.updatedDate = :updatedDate " + 
	                "WHERE rtm.transactionId = :transactionId";
	        
	        
	        Session session = sessionFactory.getCurrentSession();
	        
	        Query query = session.createQuery(hql);
	        query.setParameter("newReturnedCount", newReturnedCount);
	        query.setParameter("transactionId", transactionId);
	        query.setParameter("updatedDate", currentDateTime);
	        int result = query.executeUpdate();

	        
	}





}
