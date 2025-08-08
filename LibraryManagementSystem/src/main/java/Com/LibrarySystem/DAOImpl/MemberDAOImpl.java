package Com.LibrarySystem.DAOImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.hibernate.transform.Transformers;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import Com.LibrarySystem.DAO.MemberDAO;
import Com.LibrarySystem.DTO.MemberDTO;
import Com.LibrarySystem.EncryptorDecryptor.EncryptionDecryption;
import Com.LibrarySystem.Model.MemberEntity;
import jakarta.transaction.Transactional;

@Repository
public class MemberDAOImpl implements MemberDAO {

	@Autowired
	private SessionFactory sessionFactory;

	@Override
	public String greet() {
		return "Hello, world!";
	}

	@Override
	@Transactional
	public void saveMember(MemberEntity member) {
		try {
			sessionFactory.getCurrentSession().persist(member);
		} catch (Exception e) {
			throw new RuntimeException("Database error: " + e.getMessage(), e);
		}
	}

	@Override
	@Transactional
	public MemberEntity findMemberById(Long memberId) {
		Session session = sessionFactory.getCurrentSession();
		return (MemberEntity) session.get(MemberEntity.class, memberId);
	}

	@Override
	@Transactional
	public void updateMemberDetails(Long id, MemberEntity entity) {
			entity.setUpdatedDate(LocalDateTime.now());
			sessionFactory.getCurrentSession().update(entity);
	}

	@Transactional
	@Override
	public List<MemberDTO> findExpiredMembers(LocalDate currentDate) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class)
				.add(Restrictions.le("memberShipEndDate", currentDate))
				.add(Restrictions.ne("memberShipStatus", "DEACTIVE"));
		
		criteria.setProjection(Projections.projectionList()
				.add(Projections.property("memberId"), "memberId")
		        .add(Projections.property("memberIdentity"),"memberIdentity")
				.add(Projections.property("memberName"), "memberName")
				.add(Projections.property("memberEmail"), "memberEmail")
				.add(Projections.property("memberMobileNumber"), "memberMobileNumber")
				.add(Projections.property("memberWorkStatus"), "memberWorkStatus")
				.add(Projections.property("memberShipStatus"), "memberShipStatus")
				.add(Projections.property("memberShipStartDate"), "memberShipStartDate")
				.add(Projections.property("memberShipEndDate"), "memberShipEndDate")
				.add(Projections.property("memberaddress"), "memberaddress"));


		criteria.setResultTransformer(Transformers.aliasToBean(MemberDTO.class));

		return criteria.list();
	}

	@Override
	@Transactional
	public List<MemberDTO> getMemberByStatus(String memberShipStatus) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class)
				.add(Restrictions.eq("memberShipStatus", memberShipStatus));

		criteria.setProjection(Projections.projectionList().add(Projections.property("memberId"), "memberId")
		        .add(Projections.property("memberIdentity"),"memberIdentity")
				.add(Projections.property("memberName"), "memberName")
				.add(Projections.property("memberEmail"), "memberEmail")
				.add(Projections.property("memberMobileNumber"), "memberMobileNumber")
				.add(Projections.property("memberWorkStatus"), "memberWorkStatus")
				.add(Projections.property("memberShipStatus"), "memberShipStatus")
				.add(Projections.property("memberShipStartDate"), "memberShipStartDate")
				.add(Projections.property("memberShipEndDate"), "memberShipEndDate")
				.add(Projections.property("memberaddress"), "memberaddress"));

		criteria.setResultTransformer(Transformers.aliasToBean(MemberDTO.class));

		List<MemberDTO> memberDTOs = criteria.list();

		return memberDTOs;
	}

	@Override
	@Transactional
	public boolean isEmailregistered(String memberEmail) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class).add(Restrictions.eq("memberEmail", memberEmail))
				.setProjection(Projections.rowCount());
		Long count = (Long) criteria.uniqueResult();
		return count != null && count > 0;
	}

	@Override
	@Transactional
	public boolean isMobileNumberRegistered(String mobileNumber) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class)
				.add(Restrictions.eq("memberMobileNumber", mobileNumber)).setProjection(Projections.rowCount());
		Long count = (Long) criteria.uniqueResult();
		return count != null && count > 0;
	}
	
	@Override
	@Transactional
	public boolean isMobileNumberRegisteredExceptId(String mobileNumber, Long memberId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class)
	            .add(Restrictions.eq("memberMobileNumber", mobileNumber))
	            .add(Restrictions.ne("memberId", memberId));
	    return criteria.uniqueResult() != null; 
	}

	@Override
	@Transactional
	public boolean isEmailRegisteredExceptId(String email, Long memberId) {
		Criteria criteria=sessionFactory.getCurrentSession().createCriteria(MemberEntity.class)
				.add(Restrictions.eq("memberEmail", email))
	            .add(Restrictions.ne("memberId", memberId)); 
	    return criteria.uniqueResult() != null;
	}

	@Transactional
	@Override
	public Map<String, Object> getAllMemberDetails(int length, int start, String search, String order, String memberStatusFilter) {
	    Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class);
	    EncryptionDecryption encryptDecrypt = new EncryptionDecryption("abcdefghijklmnr");
	    String encryptedSearchTerm = "";
	    
	    Long totalCount = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();
	    
	    if (search != null && !search.isEmpty()) {
	        encryptedSearchTerm = encryptDecrypt.encrypt(search);
	    }
	    
	    if (search != null && !search.isEmpty()) {
	        criteria.add(Restrictions.or(
	            Restrictions.like("memberName", encryptedSearchTerm, MatchMode.ANYWHERE),
	            Restrictions.like("memberEmail", encryptedSearchTerm, MatchMode.ANYWHERE),
	            Restrictions.like("memberMobileNumber", search, MatchMode.ANYWHERE),
	            Restrictions.like("memberWorkStatus", search, MatchMode.ANYWHERE)
	        ));
	    }

	    if (memberStatusFilter != null && !memberStatusFilter.isEmpty()) {
	        criteria.add(Restrictions.eq("memberShipStatus", memberStatusFilter));
	    }
	    
	    Long filterCount = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();

	    criteria.setProjection(Projections.projectionList()
	        .add(Projections.property("memberId"), "memberId")
	        .add(Projections.property("memberIdentity"), "memberIdentity")
	        .add(Projections.property("memberName"), "memberName")
	        .add(Projections.property("memberEmail"), "memberEmail")
	        .add(Projections.property("memberMobileNumber"), "memberMobileNumber")
	        .add(Projections.property("memberWorkStatus"), "memberWorkStatus")
	        .add(Projections.property("memberShipStatus"), "memberShipStatus")
	        .add(Projections.property("memberShipStartDate"), "memberShipStartDate")
	        .add(Projections.property("memberShipEndDate"), "memberShipEndDate")
	        .add(Projections.property("memberaddress"), "memberaddress")
	    )
	    .setFirstResult(start)
	    .setMaxResults(length);

	    criteria.setResultTransformer(Transformers.aliasToBean(MemberDTO.class));
	    
	    if (order != null && !order.isEmpty()) {
	        if (order.equalsIgnoreCase("asc")) {
	            criteria.addOrder(Order.asc("memberIdentity"));
	        } else if (order.equalsIgnoreCase("desc")) {
	            criteria.addOrder(Order.desc("memberIdentity"));
	        }	
	    }

	    List<MemberDTO> data = criteria.list();
	    	    
	    Map<String, Object> result = new HashMap<>();
	    result.put("totalRecords", totalCount);
	    result.put("fetchedRecords", filterCount);
	    result.put("data", data);

	    return result;
	}


	@Override
	@Transactional
	public boolean isMemberIdExists(long memberId) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class);
	    criteria.add(Restrictions.eq("memberId", memberId));
	    Long count = (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();
	    return count > 0;
	}

	@Override
	@Transactional
	public long maxIdentity() {
		 Criteria criteria = sessionFactory.getCurrentSession().createCriteria(MemberEntity.class)
		            .setProjection(Projections.max("memberIdentity"));
		    Long maxIdentity = (Long) criteria.uniqueResult();
		    return (maxIdentity != null) ? maxIdentity : 0;
	}

	@Override
	@Transactional
	public void updateMemeberStatus(MemberEntity memberEntity) {
	sessionFactory.getCurrentSession().update(memberEntity);
	}


}
