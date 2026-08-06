package in.co.rays.project_3.controller;

import java.io.IOException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import in.co.rays.project_3.dto.BaseDTO;
import in.co.rays.project_3.dto.DepartmentDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.model.DepartmentModelInt;
import in.co.rays.project_3.model.ModelFactory;
import in.co.rays.project_3.util.DataUtility;
import in.co.rays.project_3.util.DataValidator;
import in.co.rays.project_3.util.PropertyReader;
import in.co.rays.project_3.util.ServletUtility;

@WebServlet(name = "DepartmentCtl", urlPatterns = { "/ctl/DepartmentCtl" })
public class DepartmentCtl extends BaseCtl {

    private static Logger log = Logger.getLogger(DepartmentCtl.class);

    // HOD Name: alphabets and spaces only
    private static final Pattern HOD_NAME_PATTERN =
            Pattern.compile("^[a-zA-Z ]+$");

    // Total Faculty: numeric only (e.g. 10, 25)
    private static final Pattern TOTAL_FACULTY_PATTERN =
            Pattern.compile("^[0-9]+$");

    @Override
    protected boolean validate(HttpServletRequest request) {

        boolean pass = true;

        // Department Name — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("departmentName"))) {
            request.setAttribute("departmentName",
                    PropertyReader.getValue("error.require", "Department Name"));
            pass = false;
        }

        // HOD Name — required + alphabets only
        if (DataValidator.isNull(request.getParameter("hodName"))) {
            request.setAttribute("hodName",
                    PropertyReader.getValue("error.require", "HOD Name"));
            pass = false;
        } else if (!HOD_NAME_PATTERN.matcher(
                request.getParameter("hodName").trim()).matches()) {
            request.setAttribute("hodName",
                    "HOD Name must contain alphabets only");
            pass = false;
        }

        // Total Faculty — required + numeric
        if (DataValidator.isNull(request.getParameter("totalFaculty"))) {
            request.setAttribute("totalFaculty",
                    PropertyReader.getValue("error.require", "Total Faculty"));
            pass = false;
        } else if (!TOTAL_FACULTY_PATTERN.matcher(
                request.getParameter("totalFaculty").trim()).matches()) {
            request.setAttribute("totalFaculty",
                    "Total Faculty must be a valid number (e.g. 10)");
            pass = false;
        }

        // Location — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("location"))) {
            request.setAttribute("location",
                    PropertyReader.getValue("error.require", "Location"));
            pass = false;
        }

        return pass;
    }

    @Override
    protected BaseDTO populateDTO(HttpServletRequest request) {

        DepartmentDTO dto = new DepartmentDTO();

        dto.setId(DataUtility.getLong(request.getParameter("id")));
        dto.setDepartmentName(DataUtility.getString(request.getParameter("departmentName")));
        dto.setHodName(DataUtility.getString(request.getParameter("hodName")));
        dto.setTotalFaculty(DataUtility.getString(request.getParameter("totalFaculty")));
        dto.setLocation(DataUtility.getString(request.getParameter("location")));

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
        DepartmentModelInt model = ModelFactory.getInstance().getDepartmentModel();

        if (id > 0) {
            try {
                DepartmentDTO dto = model.findByPK(id);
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

        DepartmentModelInt model = ModelFactory.getInstance().getDepartmentModel();
        DepartmentDTO dto = (DepartmentDTO) populateDTO(request);

        try {

            if (OP_SAVE.equalsIgnoreCase(op) || OP_UPDATE.equalsIgnoreCase(op)) {

                if (dto.getId() > 0) {
                    model.update(dto);
                    ServletUtility.setSuccessMessage("Department Updated Successfully", request);
                    ServletUtility.setDto(dto, request);
                    ServletUtility.forward(getView(), request, response);
                    return;
                } else {
                    model.add(dto);
                    request.getSession().setAttribute("successMessage",
                            "Department Added Successfully");
                    ServletUtility.redirect(ORSView.DEPARTMENT_CTL, request, response);
                    return;
                }

            } else if (OP_RESET.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.DEPARTMENT_CTL, request, response);
                return;

            } else if (OP_CANCEL.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.DEPARTMENT_LIST_CTL, request, response);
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
        return ORSView.DEPARTMENT_VIEW;
    }
}