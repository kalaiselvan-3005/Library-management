package Com.LibrarySystem.DAOImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Criteria;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.hibernate.transform.Transformers;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Projections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import Com.LibrarySystem.DAO.RentalPenaltyDAO;
import Com.LibrarySystem.DTO.AddExtraPenaltyDTO;
import Com.LibrarySystem.DTO.PenaltyAddingDTO;
import Com.LibrarySystem.DTO.PenaltyDTO;
import Com.LibrarySystem.Model.RentalPenalty;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

@Repository
public class RentalPenaltyDAOImpl implements RentalPenaltyDAO {

	@Autowired
	private SessionFactory sessionFactory;

	@Override
	@Transactional
	public RentalPenalty saveRentalPenalty(RentalPenalty penalty) {
	    sessionFactory.getCurrentSession().save(penalty);
	    	    return penalty;
	}

	@Override
	@Transactional
	public List<AddExtraPenaltyDTO> getNotPaidPenaltyForAddExtra() {
	    Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalPenalty.class)
	            .createAlias("rentalTransaction", "rentaltransaction", Criteria.INNER_JOIN)
	            .createAlias("rentaltransaction.member", "member", Criteria.INNER_JOIN)
	            .createAlias("rentaltransaction.book", "book", Criteria.INNER_JOIN);

	    criteria.add(Restrictions.ne("status", "Paid"))
	            .setProjection(Projections.projectionList()
	                .add(Projections.property("penaltyId"), "penaltyId")
	                .add(Projections.property("amount"), "amount")
	                .add(Projections.property("rentaltransaction.returnDueDate"), "returnDueDate").add(Projections.property("ExtraPenaltyAddedFlag"),"extraPenaltyAddedFlg")
	                .add(Projections.property("member.memberEmail"), "memberEmail")); 

	    criteria.setResultTransformer(Transformers.aliasToBean(AddExtraPenaltyDTO.class));

	    return criteria.list();
	}

	
	@Transactional
	@Override
	public void updatePenaltyAmount(RentalPenalty rentalPenalty) {
		sessionFactory.getCurrentSession().update(rentalPenalty);
	}
	
//	@Override
//	@Transactional
//	public void addExtraDao() {
//		String hql = "UPDATE RentalPenalty rp SET rp.amount = rp.amount + 100 WHERE rp.status = 'Pending'";
//		Query query = sessionFactory.getCurrentSession().createQuery(hql);
//		query.executeUpdate();
//	}

	@Override
	@Transactional
	public boolean isRentalTransactionExist(Long rentalTransactionId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalPenalty.class)
				.createAlias("rentalTransaction", "rentaltransaction").add(Restrictions.eq("rentaltransaction.transactionId", rentalTransactionId))
				.setProjection(Projections.rowCount());
		Long count = (Long) criteria.uniqueResult();
		return count > 0;
	}
	
	@Transactional
	public RentalPenalty findPenaltyByTransactionId(Long rentalTransactionId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalPenalty.class)

		.createAlias("rentalTransaction", "rentaltransaction")
		.add(Restrictions.eq("rentaltransaction.transactionId", rentalTransactionId));
		try {
			return (RentalPenalty) criteria.setMaxResults(1).uniqueResult();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	@Override
	@Transactional
	public void payPenalty(Long penaltyId, BigDecimal amount) {
		LocalDateTime localdateNow=LocalDateTime.now();
	    RentalPenalty penalty = (RentalPenalty) sessionFactory.getCurrentSession()
	        .createCriteria(RentalPenalty.class)
	        .add(Restrictions.eq("penaltyId", penaltyId)) 
	        .add(Restrictions.eq("status", "Pending"))     
	        .uniqueResult();
	    if (penalty != null) {
	        penalty.setStatus("Paid");
	        penalty.setUpdatedDate(localdateNow);
	        penalty.setPaymentDate(LocalDate.now());
	        sessionFactory.getCurrentSession().update(penalty);
	    }
	}

	@Override
	@Transactional
	public RentalPenalty findbyTransactionId(Long rentalTransactionId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalPenalty.class)
				.createAlias("rentalTransaction", "rentaltransaction").add(Restrictions.eq("rentaltransaction.transactionId", rentalTransactionId));
		return (RentalPenalty) criteria.uniqueResult();
	}
	
	
	@Override
	@Transactional
	public Map<String, Object> findAllPenalty(int length, int start, String searchColumn, String searchValue, String order, String paymentStatus) {
	    Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalPenalty.class)
	            .createAlias("rentalTransaction", "rentaltransaction")
	            .createAlias("rentalTransaction.member", "member")
	            .createAlias("rentalTransaction.book", "book");
	    
	    Long totalCount = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();

	    if (searchColumn != null) {
	        switch (searchColumn.toLowerCase()) {
	            case "transactionid":
	                try {
	                    Long transactionId = Long.parseLong(searchValue);
	                    criteria.add(Restrictions.eq("rentalTransaction.transactionId", transactionId));
	                } catch (NumberFormatException e) {
	                    throw new IllegalArgumentException("Invalid transactionId format");
	                }
	                break;
	            case "memberid":
	            	Long memberId = Long.parseLong(searchValue);
	                criteria.add(Restrictions.eq("member.memberId", memberId));
	                break;
	            case "reason":
	                criteria.add(Restrictions.ilike("reason", searchValue, MatchMode.ANYWHERE));
	                break;
	            default:
	                throw new IllegalArgumentException("Invalid search column provided");
	        }
	    }

	    if (paymentStatus != null && !paymentStatus.isEmpty()) {
	        criteria.add(Restrictions.eq("status", paymentStatus));
	    }
	    
	    Long fetchedRecords = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();

	    criteria.setProjection(Projections.projectionList()
	            .add(Projections.property("penaltyId"), "penaltyId")
	            .add(Projections.property("amount"), "amount")
	            .add(Projections.property("reason"), "reason")
	            .add(Projections.property("status"),"status")
	            .add(Projections.property("paymentDate"), "paymentDate")
	            .add(Projections.property("rentalTransaction.transactionId"), "transactionId")
	            .add(Projections.property("ExtraPenaltyAddedFlag"),"penaltyAddedFlag")
	            .add(Projections.property("member.memberId"), "memberId")
	            .add(Projections.property("book.bookId"), "bookId"))
	            .setFirstResult(start)
	            .setMaxResults(length);

	    criteria.setResultTransformer(Transformers.aliasToBean(PenaltyDTO.class));

	    if (order != null && !order.isEmpty()) {
	        if (order.equalsIgnoreCase("asc")) {
	            criteria.addOrder(org.hibernate.criterion.Order.asc("penaltyId"));
	        } else if (order.equalsIgnoreCase("desc")) {
	            criteria.addOrder(org.hibernate.criterion.Order.desc("penaltyId"));
	        }
	    }

	    List<PenaltyDTO> penaltyDTO = criteria.list();


	    Map<String, Object> result = new HashMap<>();
	    result.put("totalRecords", totalCount);
	    result.put("fetchedRecords", fetchedRecords);
	    result.put("data", penaltyDTO);

	    return result;
	}



	@Override
	@Transactional
	public boolean isPenaltyIdExists(long penaltyID) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalPenalty.class)
		.add(Restrictions.eq("penaltyId", penaltyID));
		Long count = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();
		return count > 0;
	}

	@Override
	@Transactional
	public RentalPenalty findById(Long penaltyId) {
		return sessionFactory.getCurrentSession().get(RentalPenalty.class, penaltyId);
	}

	@Override
	@Transactional
	public RentalPenalty getPenaltyByID(Long penaltyId) {
		RentalPenalty penalty= sessionFactory.getCurrentSession().get(RentalPenalty.class, penaltyId);
		return penalty;
	}

	@Transactional
	public RentalPenalty findByTransactionIdAndDate(Long transactionId, LocalDate date) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(RentalPenalty.class);

		criteria.add(Restrictions.eq("rentalTransaction.transactionId", transactionId));
//		criteria.add(Restrictions.eq("paymentInitializedDate", date));
		criteria.add(Restrictions.isNotNull("paymentInitializedDate"));
		return (RentalPenalty) criteria.uniqueResult();
	}


}
