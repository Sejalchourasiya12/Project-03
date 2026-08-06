package in.co.rays.project_3.model;

import java.util.List;
import in.co.rays.project_3.dto.MovieTicketDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;

/**
 * MovieTicketModelInt - Interface for Movie Ticket Model
 *
 * @author Sejal Chourasiya
 */
public interface MovieTicketModelInt {

    public long add(MovieTicketDTO dto) throws ApplicationException, DuplicateRecordException;

    public void delete(MovieTicketDTO dto) throws ApplicationException;

    public void update(MovieTicketDTO dto) throws ApplicationException, DuplicateRecordException;

    public List list() throws ApplicationException;

    public List list(int pageNo, int pageSize) throws ApplicationException;

    public List search(MovieTicketDTO dto) throws ApplicationException;

    public List search(MovieTicketDTO dto, int pageNo, int pageSize) throws ApplicationException;

    public MovieTicketDTO findByPK(long pk) throws ApplicationException;

    public MovieTicketDTO findByTicketNumber(String ticketNumber) throws ApplicationException;
}