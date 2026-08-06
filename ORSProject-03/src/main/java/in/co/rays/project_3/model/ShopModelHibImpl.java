package in.co.rays.project_3.model;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import in.co.rays.project_3.dto.ShopDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.util.HibDataSource;

/**
 * ShopModelHibImpl - Hibernate Implementation for Shop
 *
 * @author Sejal Chourasiya
 */
public class ShopModelHibImpl implements ShopModelInt {

    @Override
    public long add(ShopDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        ShopDTO duplicate = findByShopName(dto.getShopName());
        if (duplicate != null) {
            throw new DuplicateRecordException("Shop Name already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.save(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in add Shop: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto.getId();
    }

    @Override
    public void delete(ShopDTO dto) throws ApplicationException {

        Session session = null;
        Transaction tx = null;

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.delete(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in delete Shop: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    @Override
    public void update(ShopDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        ShopDTO duplicate = findByShopName(dto.getShopName());
        if (duplicate != null && !duplicate.getId().equals(dto.getId())) {
            throw new DuplicateRecordException("Shop Name already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.saveOrUpdate(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in update Shop: " + e.getMessage());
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
            Criteria criteria = session.createCriteria(ShopDTO.class);
            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }
            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in list Shop: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public List search(ShopDTO dto) throws ApplicationException {
        return search(dto, 0, 0);
    }

    @Override
    public List search(ShopDTO dto, int pageNo, int pageSize) throws ApplicationException {

        Session session = null;
        List list = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(ShopDTO.class);

            if (dto.getShopName() != null && dto.getShopName().trim().length() > 0) {
                criteria.add(Restrictions.like("shopName", dto.getShopName().trim() + "%"));
            }
            if (dto.getOwnerName() != null && dto.getOwnerName().trim().length() > 0) {
                criteria.add(Restrictions.like("ownerName", dto.getOwnerName().trim() + "%"));
            }
            if (dto.getAddress() != null && dto.getAddress().trim().length() > 0) {
                criteria.add(Restrictions.like("address", dto.getAddress().trim() + "%"));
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
            throw new ApplicationException("Exception in search Shop: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public ShopDTO findByPK(long pk) throws ApplicationException {

        Session session = null;
        ShopDTO dto = null;

        try {
            session = HibDataSource.getSession();
            dto = (ShopDTO) session.get(ShopDTO.class, pk);
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByPK Shop: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }

    @Override
    public ShopDTO findByShopName(String shopName) throws ApplicationException {

        Session session = null;
        ShopDTO dto = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(ShopDTO.class);
            criteria.add(Restrictions.eq("shopName", shopName));
            List list = criteria.list();
            if (list.size() == 1) {
                dto = (ShopDTO) list.get(0);
            }
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByShopName: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }
}