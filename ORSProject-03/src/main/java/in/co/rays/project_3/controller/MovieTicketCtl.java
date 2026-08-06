package in.co.rays.project_3.controller;

import java.io.IOException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import in.co.rays.project_3.dto.BaseDTO;
import in.co.rays.project_3.dto.MovieTicketDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.model.MovieTicketModelInt;
import in.co.rays.project_3.model.ModelFactory;
import in.co.rays.project_3.util.DataUtility;
import in.co.rays.project_3.util.DataValidator;
import in.co.rays.project_3.util.PropertyReader;
import in.co.rays.project_3.util.ServletUtility;

@WebServlet(name = "MovieTicketCtl", urlPatterns = { "/ctl/MovieTicketCtl" })
public class MovieTicketCtl extends BaseCtl {

    private static Logger log = Logger.getLogger(MovieTicketCtl.class);

    // Ticket Number: alphanumeric, hyphens (e.g. TKT-001)
    private static final Pattern TICKET_NUMBER_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_\\-]+$");

    // Customer Name: alphabets and spaces only
    private static final Pattern CUSTOMER_NAME_PATTERN =
            Pattern.compile("^[a-zA-Z ]+$");

    // Ticket Price: numeric with optional decimal (e.g. 150, 299.50)
    private static final Pattern PRICE_PATTERN =
            Pattern.compile("^[0-9]+(\\.[0-9]{1,2})?$");

    @Override
    protected boolean validate(HttpServletRequest request) {

        boolean pass = true;

        // Ticket Number — required + valid format
        if (DataValidator.isNull(request.getParameter("ticketNumber"))) {
            request.setAttribute("ticketNumber",
                    PropertyReader.getValue("error.require", "Ticket Number"));
            pass = false;
        } else if (!TICKET_NUMBER_PATTERN.matcher(
                request.getParameter("ticketNumber").trim()).matches()) {
            request.setAttribute("ticketNumber",
                    "Ticket Number must be alphanumeric (e.g. TKT-001)");
            pass = false;
        }

        // Movie Name — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("movieName"))) {
            request.setAttribute("movieName",
                    PropertyReader.getValue("error.require", "Movie Name"));
            pass = false;
        }

        // Customer Name — required + alphabets only
        if (DataValidator.isNull(request.getParameter("customerName"))) {
            request.setAttribute("customerName",
                    PropertyReader.getValue("error.require", "Customer Name"));
            pass = false;
        } else if (!CUSTOMER_NAME_PATTERN.matcher(
                request.getParameter("customerName").trim()).matches()) {
            request.setAttribute("customerName",
                    "Customer Name must contain alphabets only");
            pass = false;
        }

        // Theater Name — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("theaterName"))) {
            request.setAttribute("theaterName",
                    PropertyReader.getValue("error.require", "Theater Name"));
            pass = false;
        }

        // Seat Number — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("seatNumber"))) {
            request.setAttribute("seatNumber",
                    PropertyReader.getValue("error.require", "Seat Number"));
            pass = false;
        }

        // Ticket Price — required + numeric
        if (DataValidator.isNull(request.getParameter("ticketPrice"))) {
            request.setAttribute("ticketPrice",
                    PropertyReader.getValue("error.require", "Ticket Price"));
            pass = false;
        } else if (!PRICE_PATTERN.matcher(
                request.getParameter("ticketPrice").trim()).matches()) {
            request.setAttribute("ticketPrice",
                    "Ticket Price must be a valid number (e.g. 150 or 299.50)");
            pass = false;
        }

        // Booking Status — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("bookingStatus"))) {
            request.setAttribute("bookingStatus",
                    PropertyReader.getValue("error.require", "Booking Status"));
            pass = false;
        }

        return pass;
    }

    @Override
    protected BaseDTO populateDTO(HttpServletRequest request) {

        MovieTicketDTO dto = new MovieTicketDTO();

        dto.setId(DataUtility.getLong(request.getParameter("id")));
        dto.setTicketNumber(DataUtility.getString(request.getParameter("ticketNumber")));
        dto.setMovieName(DataUtility.getString(request.getParameter("movieName")));
        dto.setCustomerName(DataUtility.getString(request.getParameter("customerName")));
        dto.setTheaterName(DataUtility.getString(request.getParameter("theaterName")));
        dto.setSeatNumber(DataUtility.getString(request.getParameter("seatNumber")));
        dto.setTicketPrice(DataUtility.getString(request.getParameter("ticketPrice")));
        dto.setBookingStatus(DataUtility.getString(request.getParameter("bookingStatus")));

        populateBean(dto, request);

        return dto;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        String successMsg = (String) request.getSession().getAttribute("successMessage");
        if (successMsg != null) {
            ServletUtility.setSuccessMessage(successMsg, request);
            request.getSession().removeAttribute("successMessage");
        }

        long id = DataUtility.getLong(request.getParameter("id"));
        MovieTicketModelInt model = ModelFactory.getInstance().getMovieTicketModel();

        if (id > 0) {
            try {
                MovieTicketDTO dto = model.findByPK(id);
                ServletUtility.setDto(dto, request);
            } catch (ApplicationException e) {
                log.error(e);
                ServletUtility.handleException(e, request, response);
                return;
            }
        }

        ServletUtility.forward(getView(), request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        String op = DataUtility.getString(request.getParameter("operation"));

        MovieTicketModelInt model = ModelFactory.getInstance().getMovieTicketModel();
        MovieTicketDTO dto = (MovieTicketDTO) populateDTO(request);

        try {

            if (OP_SAVE.equalsIgnoreCase(op) || OP_UPDATE.equalsIgnoreCase(op)) {

                if (dto.getId() > 0) {
                    model.update(dto);
                    ServletUtility.setSuccessMessage("Movie Ticket Updated Successfully", request);
                    ServletUtility.setDto(dto, request);
                    ServletUtility.forward(getView(), request, response);
                    return;
                } else {
                    model.add(dto);
                    request.getSession().setAttribute("successMessage",
                            "Movie Ticket Added Successfully");
                    ServletUtility.redirect(ORSView.MOVIE_TICKET_CTL, request, response);
                    return;
                }

            } else if (OP_RESET.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.MOVIE_TICKET_CTL, request, response);
                return;

            } else if (OP_CANCEL.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.MOVIE_TICKET_LIST_CTL, request, response);
                return;
            }

            ServletUtility.setDto(dto, request);
            ServletUtility.forward(getView(), request, response);

        } catch (ApplicationException e) {
            log.error(e);
            ServletUtility.handleException(e, request, response);
        } catch (DuplicateRecordException e) {
            ServletUtility.setDto(dto, request);
            ServletUtility.setErrorMessage(e.getMessage(), request);
            ServletUtility.forward(getView(), request, response);
        }
    }

    @Override
    protected String getView() {
        return ORSView.MOVIE_TICKET_VIEW;
    }
}