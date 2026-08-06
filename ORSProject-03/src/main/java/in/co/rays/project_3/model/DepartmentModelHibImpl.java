package in.co.rays.project_3.model;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import in.co.rays.project_3.dto.DepartmentDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.util.HibDataSource;

/**
 * DepartmentModelHibImpl - Hibernate Implementation for Department
 *
 * @author Sejal Chourasiya
 */
public class DepartmentModelHibImpl implements DepartmentModelInt {

    @Override
    public long add(DepartmentDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        DepartmentDTO duplicate = findByDepartmentName(dto.getDepartmentName());
        if (duplicate != null) {
            throw new DuplicateRecordException("Department Name already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.save(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in add Department: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto.getId();
    }

    @Override
    public void delete(DepartmentDTO dto) throws ApplicationException {

        Session session = null;
        Transaction tx = null;

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.delete(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in delete Department: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    @Override
    public void update(DepartmentDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        DepartmentDTO duplicate = findByDepartmentName(dto.getDepartmentName());
        if (duplicate != null && !duplicate.getId().equals(dto.getId())) {
            throw new DuplicateRecordException("Department Name already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.saveOrUpdate(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in update Department: " + e.getMessage());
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
            Criteria criteria = session.createCriteria(DepartmentDTO.class);
            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }
            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in list Department: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public List search(DepartmentDTO dto) throws ApplicationException {
        return search(dto, 0, 0);
    }

    @Override
    public List search(DepartmentDTO dto, int pageNo, int pageSize) throws ApplicationException {

        Session session = null;
        List list = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(DepartmentDTO.class);

            if (dto.getDepartmentName() != null && dto.getDepartmentName().trim().length() > 0) {
                criteria.add(Restrictions.like("departmentName", dto.getDepartmentName().trim() + "%"));
            }
            if (dto.getHodName() != null && dto.getHodName().trim().length() > 0) {
                criteria.add(Restrictions.like("hodName", dto.getHodName().trim() + "%"));
            }
            if (dto.getTotalFaculty() != null && dto.getTotalFaculty().trim().length() > 0) {
                criteria.add(Restrictions.like("totalFaculty", dto.getTotalFaculty().trim() + "%"));
            }
            if (dto.getLocation() != null && dto.getLocation().trim().length() > 0) {
                criteria.add(Restrictions.like("location", dto.getLocation().trim() + "%"));
            }

            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }

            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in search Department: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public DepartmentDTO findByPK(long pk) throws ApplicationException {

        Session session = null;
        DepartmentDTO dto = null;

        try {
            session = HibDataSource.getSession();
            dto = (DepartmentDTO) session.get(DepartmentDTO.class, pk);
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByPK Department: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }

    @Override
    public DepartmentDTO findByDepartmentName(String departmentName) throws ApplicationException {

        Session session = null;
        DepartmentDTO dto = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(DepartmentDTO.class);
            criteria.add(Restrictions.eq("departmentName", departmentName));
            List list = criteria.list();
            if (list.size() == 1) {
                dto = (DepartmentDTO) list.get(0);
            }
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByDepartmentName: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }
}