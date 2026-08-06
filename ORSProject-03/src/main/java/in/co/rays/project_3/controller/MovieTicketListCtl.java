package in.co.rays.project_3.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import in.co.rays.project_3.dto.BaseDTO;
import in.co.rays.project_3.dto.MovieTicketDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.model.MovieTicketModelInt;
import in.co.rays.project_3.model.ModelFactory;
import in.co.rays.project_3.util.DataUtility;
import in.co.rays.project_3.util.PropertyReader;
import in.co.rays.project_3.util.ServletUtility;

@WebServlet(name = "MovieTicketListCtl", urlPatterns = { "/ctl/MovieTicketListCtl" })
public class MovieTicketListCtl extends BaseCtl {

    private static Logger log = Logger.getLogger(MovieTicketListCtl.class);

    @Override
    protected boolean validate(HttpServletRequest request) {
        return true;
    }

    @Override
    protected BaseDTO populateDTO(HttpServletRequest request) {

        MovieTicketDTO dto = new MovieTicketDTO();

        dto.setId(DataUtility.getLong(request.getParameter("id")));
        dto.setTicketNumber(DataUtility.getString(request.getParameter("ticketNumber")));
        dto.setCustomerName(DataUtility.getString(request.getParameter("customerName")));

        String movieName = request.getParameter("movieName");
        if (movieName == null || movieName.trim().startsWith("--") || movieName.trim().isEmpty()) {
            dto.setMovieName("");
        } else {
            dto.setMovieName(movieName.trim());
        }

        String theaterName = request.getParameter("theaterName");
        if (theaterName == null || theaterName.trim().startsWith("--") || theaterName.trim().isEmpty()) {
            dto.setTheaterName("");
        } else {
            dto.setTheaterName(theaterName.trim());
        }

        String bookingStatus = request.getParameter("bookingStatus");
        if (bookingStatus == null || bookingStatus.trim().startsWith("--") || bookingStatus.trim().isEmpty()) {
            dto.setBookingStatus("");
        } else {
            dto.setBookingStatus(bookingStatus.trim());
        }

        populateBean(dto, request);
        return dto;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        int pageNo = 1;
        int pageSize = DataUtility.getInt(PropertyReader.getValue("page.size"));

        MovieTicketDTO dto = (MovieTicketDTO) populateDTO(request);
        MovieTicketModelInt model = ModelFactory.getInstance().getMovieTicketModel();

        try {
            List list = model.search(dto, pageNo, pageSize);
            List next = model.search(dto, pageNo + 1, pageSize);

            ServletUtility.setList(list, request);

            if (list == null || list.size() == 0) {
                ServletUtility.setErrorMessage("No record found", request);
            }

            request.setAttribute("nextListSize",
                    (next == null || next.size() == 0) ? "0" : String.valueOf(next.size()));

            ServletUtility.setPageNo(pageNo, request);
            ServletUtility.setPageSize(pageSize, request);
            ServletUtility.forward(getView(), request, response);

        } catch (ApplicationException e) {
            log.error(e);
            ServletUtility.handleException(e, request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        List list;

        int pageNo = DataUtility.getInt(request.getParameter("pageNo"));
        int pageSize = DataUtility.getInt(request.getParameter("pageSize"));

        pageNo   = (pageNo   == 0) ? 1 : pageNo;
        pageSize = (pageSize == 0)
                ? DataUtility.getInt(PropertyReader.getValue("page.size"))
                : pageSize;

        String op = DataUtility.getString(request.getParameter("operation"));

        MovieTicketModelInt model = ModelFactory.getInstance().getMovieTicketModel();
        MovieTicketDTO dto = (MovieTicketDTO) populateDTO(request);
        String[] ids = request.getParameterValues("ids");

        try {

            if (OP_SEARCH.equalsIgnoreCase(op)) {
                pageNo = 1;
            } else if (OP_NEXT.equalsIgnoreCase(op)) {
                pageNo++;
            } else if (OP_PREVIOUS.equalsIgnoreCase(op)) {
                pageNo--;
            } else if (OP_NEW.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.MOVIE_TICKET_CTL, request, response);
                return;
            } else if (OP_RESET.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.MOVIE_TICKET_LIST_CTL, request, response);
                return;
            } else if (OP_DELETE.equalsIgnoreCase(op)) {

                pageNo = 1;

                if (ids != null && ids.length > 0) {
                    MovieTicketDTO deleteBean = new MovieTicketDTO();
                    for (String id : ids) {
                        deleteBean.setId(DataUtility.getLong(id));
                        model.delete(deleteBean);
                    }
                    ServletUtility.setSuccessMessage("Data Deleted Successfully", request);
                } else {
                    ServletUtility.setErrorMessage("Select at least one record", request);
                }
            }

            list = model.search(dto, pageNo, pageSize);
            List next = model.search(dto, pageNo + 1, pageSize);

            ServletUtility.setDto(dto, request);
            ServletUtility.setList(list, request);
            if ((list == null || list.size() == 0) && !OP_DELETE.equalsIgnoreCase(op)) {
                ServletUtility.setErrorMessage("No record found", request);
            }

            request.setAttribute("nextListSize",
                    (next == null || next.size() == 0) ? "0" : String.valueOf(next.size()));

            ServletUtility.setPageNo(pageNo, request);
            ServletUtility.setPageSize(pageSize, request);
            ServletUtility.forward(getView(), request, response);

        } catch (ApplicationException e) {
            log.error(e);
            ServletUtility.handleException(e, request, response);
        }
    }

    @Override
    protected String getView() {
        return ORSView.MOVIE_TICKET_LIST_VIEW;
    }
}