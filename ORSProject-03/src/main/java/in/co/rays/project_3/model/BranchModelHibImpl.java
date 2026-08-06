package in.co.rays.project_3.model;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import in.co.rays.project_3.dto.BranchDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.util.HibDataSource;

/**
 * BranchModelHibImpl - Hibernate Implementation for Branch
 *
 * @author Sejal Chourasiya
 */
public class BranchModelHibImpl implements BranchModelInt {

    @Override
    public long add(BranchDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        BranchDTO duplicate = findByBranchName(dto.getBranchName());
        if (duplicate != null) {
            throw new DuplicateRecordException("Branch Name already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.save(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in add Branch: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto.getId();
    }

    @Override
    public void delete(BranchDTO dto) throws ApplicationException {

        Session session = null;
        Transaction tx = null;

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.delete(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in delete Branch: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    @Override
    public void update(BranchDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        BranchDTO duplicate = findByBranchName(dto.getBranchName());
        if (duplicate != null && !duplicate.getId().equals(dto.getId())) {
            throw new DuplicateRecordException("Branch Name already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.saveOrUpdate(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in update Branch: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    @Override
    public List list() throws ApplicationException {
        return list(0, 0);
    }

    @Override
    public List list(int pageNo, int pageSize) throws ApplicationException {

        Session session = null;
        List list = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(BranchDTO.class);
            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }
            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in list Branch: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public List search(BranchDTO dto) throws ApplicationException {
        return search(dto, 0, 0);
    }

    @Override
    public List search(BranchDTO dto, int pageNo, int pageSize) throws ApplicationException {

        Session session = null;
        List list = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(BranchDTO.class);

            if (dto.getBranchName() != null && dto.getBranchName().trim().length() > 0) {
                criteria.add(Restrictions.like("branchName", dto.getBranchName().trim() + "%"));
            }
            if (dto.getCity() != null && dto.getCity().trim().length() > 0) {
                criteria.add(Restrictions.like("city", dto.getCity().trim() + "%"));
            }
            if (dto.getManagerName() != null && dto.getManagerName().trim().length() > 0) {
                criteria.add(Restrictions.like("managerName", dto.getManagerName().trim() + "%"));
            }
            if (dto.getContactNo() != null && dto.getContactNo().trim().length() > 0) {
                criteria.add(Restrictions.like("contactNo", dto.getContactNo().trim() + "%"));
            }

            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }

            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in search Branch: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public BranchDTO findByPK(long pk) throws ApplicationException {

        Session session = null;
        BranchDTO dto = null;

        try {
            session = HibDataSource.getSession();
            dto = (BranchDTO) session.get(BranchDTO.class, pk);
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByPK Branch: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }

    @Override
    public BranchDTO findByBranchName(String branchName) throws ApplicationException {

        Session session = null;
        BranchDTO dto = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(BranchDTO.class);
            criteria.add(Restrictions.eq("branchName", branchName));
            List list = criteria.list();
            if (list.size() == 1) {
                dto = (BranchDTO) list.get(0);
            }
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByBranchName: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }
}