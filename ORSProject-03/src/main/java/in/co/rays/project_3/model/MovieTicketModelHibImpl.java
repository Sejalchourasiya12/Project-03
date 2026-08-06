package in.co.rays.project_3.model;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import in.co.rays.project_3.dto.MovieTicketDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.util.HibDataSource;

/**
 * MovieTicketModelHibImpl - Hibernate Implementation for Movie Ticket
 *
 * @author Sejal Chourasiya
 */
public class MovieTicketModelHibImpl implements MovieTicketModelInt {

    @Override
    public long add(MovieTicketDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        MovieTicketDTO duplicate = findByTicketNumber(dto.getTicketNumber());
        if (duplicate != null) {
            throw new DuplicateRecordException("Ticket Number already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.save(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in add MovieTicket: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto.getId();
    }

    @Override
    public void delete(MovieTicketDTO dto) throws ApplicationException {

        Session session = null;
        Transaction tx = null;

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.delete(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in delete MovieTicket: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    @Override
    public void update(MovieTicketDTO dto) throws ApplicationException, DuplicateRecordException {

        Session session = null;
        Transaction tx = null;

        MovieTicketDTO duplicate = findByTicketNumber(dto.getTicketNumber());
        if (duplicate != null && !duplicate.getId().equals(dto.getId())) {
            throw new DuplicateRecordException("Ticket Number already exists");
        }

        try {
            session = HibDataSource.getSession();
            tx = session.beginTransaction();
            session.saveOrUpdate(dto);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new ApplicationException("Exception in update MovieTicket: " + e.getMessage());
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
            Criteria criteria = session.createCriteria(MovieTicketDTO.class);
            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }
            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in list MovieTicket: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public List search(MovieTicketDTO dto) throws ApplicationException {
        return search(dto, 0, 0);
    }

    @Override
    public List search(MovieTicketDTO dto, int pageNo, int pageSize) throws ApplicationException {

        Session session = null;
        List list = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(MovieTicketDTO.class);

            if (dto.getTicketNumber() != null && dto.getTicketNumber().trim().length() > 0) {
                criteria.add(Restrictions.like("ticketNumber", dto.getTicketNumber().trim() + "%"));
            }
            if (dto.getMovieName() != null && dto.getMovieName().trim().length() > 0) {
                criteria.add(Restrictions.like("movieName", dto.getMovieName().trim() + "%"));
            }
            if (dto.getCustomerName() != null && dto.getCustomerName().trim().length() > 0) {
                criteria.add(Restrictions.like("customerName", dto.getCustomerName().trim() + "%"));
            }
            if (dto.getTheaterName() != null && dto.getTheaterName().trim().length() > 0) {
                criteria.add(Restrictions.like("theaterName", dto.getTheaterName().trim() + "%"));
            }
            if (dto.getSeatNumber() != null && dto.getSeatNumber().trim().length() > 0) {
                criteria.add(Restrictions.like("seatNumber", dto.getSeatNumber().trim() + "%"));
            }
            if (dto.getTicketPrice() != null && dto.getTicketPrice().trim().length() > 0) {
                criteria.add(Restrictions.like("ticketPrice", dto.getTicketPrice().trim() + "%"));
            }
            if (dto.getBookingStatus() != null && dto.getBookingStatus().trim().length() > 0) {
                criteria.add(Restrictions.like("bookingStatus", dto.getBookingStatus().trim() + "%"));
            }

            if (pageSize > 0) {
                criteria.setFirstResult((pageNo - 1) * pageSize);
                criteria.setMaxResults(pageSize);
            }

            list = criteria.list();
        } catch (Exception e) {
            throw new ApplicationException("Exception in search MovieTicket: " + e.getMessage());
        } finally {
            session.close();
        }

        return list;
    }

    @Override
    public MovieTicketDTO findByPK(long pk) throws ApplicationException {

        Session session = null;
        MovieTicketDTO dto = null;

        try {
            session = HibDataSource.getSession();
            dto = (MovieTicketDTO) session.get(MovieTicketDTO.class, pk);
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByPK MovieTicket: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }

    @Override
    public MovieTicketDTO findByTicketNumber(String ticketNumber) throws ApplicationException {

        Session session = null;
        MovieTicketDTO dto = null;

        try {
            session = HibDataSource.getSession();
            Criteria criteria = session.createCriteria(MovieTicketDTO.class);
            criteria.add(Restrictions.eq("ticketNumber", ticketNumber));
            List list = criteria.list();
            if (list.size() == 1) {
                dto = (MovieTicketDTO) list.get(0);
            }
        } catch (Exception e) {
            throw new ApplicationException("Exception in findByTicketNumber: " + e.getMessage());
        } finally {
            session.close();
        }

        return dto;
    }
}