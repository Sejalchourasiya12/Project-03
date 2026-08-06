package in.co.rays.project_3.model;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import in.co.rays.project_3.dto.ResultDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.util.HibDataSource;

/**
 * ResultModelHibImpl - Hibernate Implementation for Result
 *
 * @author Sejal Chourasiya
 */
public class ResultModelHibImpl implements ResultModelInt {

    @Override
    public long add(ResultDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        ResultDTO duplicate = findByStudentId(dto.getStudentId());
        if (duplicate != null) {
            throw new DuplicateRecordException("Student ID already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.save(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in add Result: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto.getId();
    }

    @Override
    public void delete(ResultDTO dto) throws ApplicationException {

        Session session = null;
        Transaction tx = null;

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.delete(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in delete Result: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    @Override
    public void update(ResultDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        ResultDTO duplicate = findByStudentId(dto.getStudentId());
        if (duplicate != null && !duplicate.getId().equals(dto.getId())) {
            throw new DuplicateRecordException("Student ID already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.saveOrUpdate(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in update Result: " + e.getMessage());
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
            Criteria criteria = session.createCriteria(ResultDTO.class);
            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }
            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in list Result: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public List search(ResultDTO dto) throws ApplicationException {
        return search(dto, 0, 0);
    }

    @Override
    public List search(ResultDTO dto, int pageNo, int pageSize) throws ApplicationException {

        Session session = null;
        List list = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(ResultDTO.class);

            if (dto.getStudentId() != null && dto.getStudentId().trim().length() > 0) {
                criteria.add(Restrictions.like("studentId", dto.getStudentId().trim() + "%"));
            }
            if (dto.getPercentage() != null && dto.getPercentage().trim().length() > 0) {
                criteria.add(Restrictions.like("percentage", dto.getPercentage().trim() + "%"));
            }
            if (dto.getGrade() != null && dto.getGrade().trim().length() > 0) {
                criteria.add(Restrictions.like("grade", dto.getGrade().trim() + "%"));
            }
            if (dto.getResultStatus() != null && dto.getResultStatus().trim().length() > 0) {
                criteria.add(Restrictions.like("resultStatus", dto.getResultStatus().trim() + "%"));
            }

            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }

            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in search Result: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public ResultDTO findByPK(long pk) throws ApplicationException {

        Session session = null;
        ResultDTO dto = null;

        try {
            session = HibDataSource.getSession();
            dto = (ResultDTO) session.get(ResultDTO.class, pk);
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByPK Result: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }

    @Override
    public ResultDTO findByStudentId(String studentId) throws ApplicationException {

        Session session = null;
        ResultDTO dto = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(ResultDTO.class);
            criteria.add(Restrictions.eq("studentId", studentId));
            List list = criteria.list();
            if (list.size() == 1) {
                dto = (ResultDTO) list.get(0);
            }
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByStudentId: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }
}