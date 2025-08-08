package Com.LibrarySystem.DAOImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Criteria;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.annotations.OptimisticLock;
import org.hibernate.annotations.OptimisticLocking;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.itextpdf.text.log.SysoCounter;

import Com.LibrarySystem.DAO.BookDAO;
import Com.LibrarySystem.DTO.BookConverter;
import Com.LibrarySystem.DTO.BookDTO;
import Com.LibrarySystem.Model.BookModel;
import Com.LibrarySystem.Model.MemberEntity;
import jakarta.transaction.Transactional;

@Repository
public class BookDAOImpl implements BookDAO {

	@Autowired
	private SessionFactory sessionFactory;

	@Override
	@Transactional
	public void addNewBook(BookModel bookModel) {
		sessionFactory.getCurrentSession().save(bookModel);
	}

	@Override
	@Transactional
	public BookDTO getBookById(Long bookId) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(BookModel.class);
		criteria.add(Restrictions.eq("bookId", bookId));

		criteria.setProjection(Projections.projectionList().add(Projections.property("bookId"), "bookId")
				.add(Projections.property("bookIdentity"), "bookIdentity").add(Projections.property("title"), "title")
				.add(Projections.property("language"), "language").add(Projections.property("author"), "author")
				.add(Projections.property("bookRegistrationDate"), "bookRegistrationDate")
				.add(Projections.property("bookDeletedDate"), "bookDeletedDate")
				.add(Projections.property("bookStatus"), "bookStatus")
				.add(Projections.property("borrowedCount"), "borrowedCount")
				.add(Projections.property("totalStock"), "totalCount"));
		criteria.setResultTransformer(Transformers.aliasToBean(BookDTO.class));
		BookDTO book = (BookDTO) criteria.uniqueResult();

		return book;
	}

	@Override
	@Transactional
	public void deleteBook(Long bookId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(BookModel.class)
				.add(Restrictions.eq("bookId", bookId));
		BookModel book = (BookModel) criteria.uniqueResult();
		book.setUpdatedDate(LocalDateTime.now());
		book.setBookStatus("deleted");
		book.setBookDeletedDate(LocalDate.now());
		sessionFactory.getCurrentSession().update(book);
	}

	@Transactional
	public void updateBookStatus(String bookStatus, Long bookId, int updatedStockCount) {
		Session session = sessionFactory.getCurrentSession();
		BookModel book = session.get(BookModel.class, bookId);
		int previousStockCount = book.getAvailableStockCount();
		book.setAvailableStockCount(updatedStockCount);
		if (updatedStockCount < previousStockCount) {
			book.setBorrowedCount(book.getBorrowedCount() != null ? book.getBorrowedCount() + 1 : 1);
		}
		if (updatedStockCount > 0) {
			book.setBookStatus("Available");
		} else {
			book.setBookStatus("Borrowed");
		}

		Integer updatedBorrowed = book.getTotalStock() - book.getAvailableStockCount();
		book.setBorrowedBooksCount(updatedBorrowed);
		session.update(book);
	}

	@Override
	@Transactional
	public List<BookDTO> getAllBooksPdf() {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(BookModel.class);

		criteria.setProjection(Projections.projectionList().add(Projections.property("bookId"), "bookId")
				.add(Projections.property("bookIdentity"), "bookIdentity").add(Projections.property("title"), "title")
				.add(Projections.property("language"), "language").add(Projections.property("author"), "author")
				.add(Projections.property("bookRegistrationDate"), "bookRegistrationDate")
				.add(Projections.property("bookDeletedDate"), "bookDeletedDate")
				.add(Projections.property("bookStatus"), "bookStatus")
				.add(Projections.property("borrowedCount"), "borrowedCount")
				.add(Projections.property("totalStock"), "totalCount"));
		criteria.setResultTransformer(Transformers.aliasToBean(BookDTO.class));
		List<BookDTO> bookDTOs = criteria.list();
		return bookDTOs;
	}

	@Override
	@Transactional
	public List<BookDTO> getBookByStatus(String bookStatus) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(BookModel.class).add(Restrictions.eq("bookStatus", bookStatus));
		criteria.setProjection(Projections.projectionList().add(Projections.property("bookId"), "bookId")
				.add(Projections.property("bookIdentity"), "bookIdentity").add(Projections.property("title"), "title")
				.add(Projections.property("language"), "language").add(Projections.property("author"), "author")
				.add(Projections.property("bookRegistrationDate"), "bookRegistrationDate")
				.add(Projections.property("bookDeletedDate"), "bookDeletedDate")
				.add(Projections.property("bookStatus"), "bookStatus")
				.add(Projections.property("borrowedCount"), "borrowedCount")
				.add(Projections.property("totalStock"), "totalCount"));

		criteria.setResultTransformer(Transformers.aliasToBean(BookDTO.class));

		List<BookDTO> bookDTOs = criteria.list();
		return bookDTOs;
	}

	@Override
	@Transactional
	public Map<String, Object> getAllBooks(int start, Integer length, String search, String order,String bookAvailablityFilter) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(BookModel.class).add(Restrictions.ne("bookStatus", "deleted"));

		Long totalCount = (Long) criteria.setProjection(Projections.countDistinct("bookId")).uniqueResult();
		System.out.println("Total Records: " + totalCount);

		
		
		if (search != null && !search.isEmpty()) {
			criteria.add(Restrictions.or(Restrictions.ilike("title" , search , MatchMode.ANYWHERE),
					Restrictions.ilike("author", search , MatchMode.ANYWHERE),
					Restrictions.ilike("language", search ,MatchMode.ANYWHERE)));
		}

		if(bookAvailablityFilter!=null) {
		criteria.add(Restrictions.eq("bookStatus",bookAvailablityFilter));	
		}

		Long filteredCount = (Long) criteria.setProjection(Projections.countDistinct("bookId")).uniqueResult();
		System.out.println("Filtered Records: " + filteredCount);

		criteria.setProjection(Projections.projectionList()
				.add(Projections.property("bookId"), "bookId")
				.add(Projections.property("bookIdentity"), "bookIdentity")
				.add(Projections.property("title"), "title")
				.add(Projections.property("author"), "author")
				.add(Projections.property("language"), "language")
				.add(Projections.property("bookStatus"), "bookStatus")
				.add(Projections.property("bookRegistrationDate"), "bookRegistrationDate")
				.add(Projections.property("bookDeletedDate"), "bookDeletedDate")
				.add(Projections.property("borrowedCount"), "borrowedCount")
				.add(Projections.property("totalStock"), "totalCount"))
;

						if (order != null && !order.isEmpty()) {
							if (order.equalsIgnoreCase("ASC")) {
								criteria.addOrder(Order.asc("bookIdentity"));
						  	} else if (order.equalsIgnoreCase("DESC")) {
								criteria.addOrder(Order.desc("bookIdentity"));
							}
						}
				

						List<BookDTO> bookList = criteria
						.setResultTransformer(Transformers.aliasToBean(BookDTO.class))
						.setFirstResult(start)
						.setMaxResults(length).list();
		
		
		System.out.println("\n\nData: "+ bookList);
		Map<String, Object> result = new HashMap<>();
		result.put("totalRecords", totalCount);
		result.put("fetchedRecords", filteredCount);
		result.put("data", bookList);

		return result;
	}

	@Override
	@Transactional
	public void updateBookDetails(BookModel updateBook) {
		sessionFactory.getCurrentSession().update(updateBook);

	}

	@Override
	@Transactional
	public BookDTO getMostBorrowedBook() {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(BookModel.class);
//		criteria.addOrder(Order.desc("borrowedCount"));
//		criteria.setProjection(Projections.max("borrowedCount"));
//		criteria.setMaxResults(1);
		
		 Criteria subquery = session.createCriteria(BookModel.class);
		    subquery.setProjection(Projections.max("borrowedCount"));
		    
		    criteria.add(Restrictions.eq("borrowedCount", subquery.uniqueResult()));
		criteria.setProjection(Projections.projectionList()
				.add(Projections.property("bookId"), "bookId")
				.add(Projections.property("bookIdentity"), "bookIdentity").add(Projections.property("title"), "title")
				.add(Projections.property("author"), "author").add(Projections.property("language"), "language")
				.add(Projections.property("bookStatus"), "bookStatus")
				.add(Projections.property("bookRegistrationDate"), "bookRegistrationDate")
				.add(Projections.property("bookDeletedDate"), "bookDeletedDate")
				.add(Projections.property("borrowedCount"), "borrowedCount")
				.add(Projections.property("totalStock"), "totalCount"));

		criteria.setResultTransformer(Transformers.aliasToBean(BookDTO.class));

		BookDTO mostBorrowedBook = (BookDTO) criteria.uniqueResult();
		System.out.println("most borrowed query");
		return mostBorrowedBook;
	}

	@Override
	@Transactional
	public BookModel getBookByIdForUpdate(Long bookID) {
		return sessionFactory.getCurrentSession().get(BookModel.class, bookID);
	}

	@Override
	@Transactional
	public boolean isBookIdExists(long bookID) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(BookModel.class);
		criteria.add(Restrictions.eq("bookId", bookID));
		Long count = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();
		return count > 0;
	}

	@Override
	@Transactional
	public List<BookDTO> getBookByFields(String searchColumn, String searchValue) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(BookModel.class);
		if (searchColumn != null) {

			switch (searchColumn.toLowerCase()) {
			case "bookid":
				try {
					Long bookId = Long.parseLong(searchValue);
					criteria.add(Restrictions.eq("bookId", bookId));
				} catch (NumberFormatException e) {
					throw new IllegalArgumentException("Invalid bookId format");
				}
				break;
			case "title":
				criteria.add(Restrictions.ilike("title",searchValue ,MatchMode.ANYWHERE));
				break;
			case "author":
				criteria.add(Restrictions.ilike("author",searchValue ,MatchMode.ANYWHERE));
				break;
			default:
				throw new IllegalArgumentException("Invalid search column provided");
			}
		}
		criteria.setProjection(Projections.projectionList().add(Projections.property("bookId"), "bookId")
				.add(Projections.property("bookIdentity"), "bookIdentity").add(Projections.property("title"), "title")
				.add(Projections.property("author"), "author").add(Projections.property("language"), "language")
				.add(Projections.property("bookRegistrationDate"), "bookRegistrationDate")
				.add(Projections.property("bookStatus"), "bookStatus")
				.add(Projections.property("borrowedCount"), "borrowedCount")
				.add(Projections.property("totalStock"), "totalCount"));
		criteria.setResultTransformer(Transformers.aliasToBean(BookDTO.class));
		return criteria.list();
	}

	@Transactional
	public BookModel findBookById(Long bookId) {
		Session session = sessionFactory.getCurrentSession();
		return session.get(BookModel.class, bookId, LockMode.PESSIMISTIC_WRITE);
	}

	@Override
	@Transactional
	public Long getMaxIdentity() {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(BookModel.class)
				.setProjection(Projections.max("bookIdentity"));
		Long maxIdentity = (Long) criteria.uniqueResult();
		return (maxIdentity != null) ? maxIdentity : 0;
	}

	@Override
	@Transactional
	public BookModel getBookByIdForTransaction(Long book) {
		Session session = sessionFactory.getCurrentSession();
		return session.get(BookModel.class, book, LockMode.PESSIMISTIC_WRITE);
	}

	@Override
	@Transactional
	public List<BookDTO> getTopBooks() {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(BookModel.class)
				.setProjection(Projections.projectionList().add(Projections.property("bookId"), "bookId")
						.add(Projections.property("bookIdentity"), "bookIdentity")
						.add(Projections.property("title"), "title").add(Projections.property("author"), "author")
						.add(Projections.property("language"), "language")
						.add(Projections.property("bookRegistrationDate"), "bookRegistrationDate")
						.add(Projections.property("bookStatus"), "bookStatus")
						.add(Projections.property("borrowedCount"), "borrowedCount")
						.add(Projections.property("totalStock"), "totalCount")).addOrder(Order.desc("borrowedCount")).setMaxResults(3).
						setResultTransformer(Transformers.aliasToBean((BookDTO.class)));
		return criteria.list();
	}

}
