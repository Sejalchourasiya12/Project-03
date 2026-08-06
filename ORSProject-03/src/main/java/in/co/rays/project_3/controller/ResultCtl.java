package in.co.rays.project_3.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import in.co.rays.project_3.dto.BaseDTO;
import in.co.rays.project_3.dto.ResultDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.model.ResultModelInt;
import in.co.rays.project_3.model.StudentModelInt;
import in.co.rays.project_3.model.ModelFactory;
import in.co.rays.project_3.util.DataUtility;
import in.co.rays.project_3.util.DataValidator;
import in.co.rays.project_3.util.PropertyReader;
import in.co.rays.project_3.util.ServletUtility;

/**
 * ResultCtl - Controller for Result
 *
 * @author Sejal Chourasiya
 */
@WebServlet(name = "ResultCtl", urlPatterns = { "/ctl/ResultCtl" })
public class ResultCtl extends BaseCtl {

    private static Logger log = Logger.getLogger(ResultCtl.class);

    // preload() - StudentList for dropdown (same as UserCtl roleList pattern)
    @Override
    protected void preload(HttpServletRequest request) {
        StudentModelInt studentModel = ModelFactory.getInstance().getStudentModel();
        try {
            List list = studentModel.list();
            request.setAttribute("studentList", list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected boolean validate(HttpServletRequest request) {

        boolean pass = true;

        // Student ID — required
        if (DataValidator.isNull(request.getParameter("studentId"))) {
            request.setAttribute("studentId",
                    PropertyReader.getValue("error.require", "Student ID"));
            pass = false;
        }

        // Percentage — required + valid numeric (0-100)
        if (DataValidator.isNull(request.getParameter("percentage"))) {
            request.setAttribute("percentage",
                    PropertyReader.getValue("error.require", "Percentage"));
            pass = false;
        } else {
            try {
                double pct = Double.parseDouble(request.getParameter("percentage").trim());
                if (pct < 0 || pct > 100) {
                    request.setAttribute("percentage", "Percentage must be between 0 and 100");
                    pass = false;
                }
            } catch (NumberFormatException e) {
                request.setAttribute("percentage", "Percentage must be a valid number (e.g. 75.50)");
                pass = false;
            }
        }

        // Grade — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("grade"))) {
            request.setAttribute("grade",
                    PropertyReader.getValue("error.require", "Grade"));
            pass = false;
        }

        // Result Status — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("resultStatus"))) {
            request.setAttribute("resultStatus",
                    PropertyReader.getValue("error.require", "Result Status"));
            pass = false;
        }

        return pass;
    }

    @Override
    protected BaseDTO populateDTO(HttpServletRequest request) {

        ResultDTO dto = new ResultDTO();

        dto.setId(DataUtility.getLong(request.getParameter("id")));
        dto.setStudentId(DataUtility.getString(request.getParameter("studentId")));
        dto.setPercentage(DataUtility.getString(request.getParameter("percentage")));
        dto.setGrade(DataUtility.getString(request.getParameter("grade")));
        dto.setResultStatus(DataUtility.getString(request.getParameter("resultStatus")));

        populateBean(dto, request);

        return dto;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        log.debug("ResultCtl doGet Started");

        String successMsg = (String) request.getSession().getAttribute("successMessage");
        if (successMsg != null) {
            ServletUtility.setSuccessMessage(successMsg, request);
            request.getSession().removeAttribute("successMessage");
        }

        long id = DataUtility.getLong(request.getParameter("id"));
        ResultModelInt model = ModelFactory.getInstance().getResultModel();

        if (id > 0) {
            try {
                ResultDTO dto = model.findByPK(id);
                ServletUtility.setDto(dto, request);
            } catch (ApplicationException e) {
                log.error(e);
                ServletUtility.handleException(e, request, response);
                return;
            }
        }

        ServletUtility.forward(getView(), request, response);
        log.debug("ResultCtl doGet Ended");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        log.debug("ResultCtl doPost Started");

        String op = DataUtility.getString(request.getParameter("operation"));
        ResultModelInt model = ModelFactory.getInstance().getResultModel();

        if (OP_CANCEL.equalsIgnoreCase(op)) {
            ServletUtility.redirect(ORSView.RESULT_LIST_CTL, request, response);
            return;
        }

        if (OP_RESET.equalsIgnoreCase(op)) {
            ServletUtility.redirect(ORSView.RESULT_CTL, request, response);
            return;
        }

        ResultDTO dto = (ResultDTO) populateDTO(request);

        if (OP_DELETE.equalsIgnoreCase(op)) {
            try {
                model.delete(dto);
                ServletUtility.redirect(ORSView.RESULT_LIST_CTL, request, response);
                return;
            } catch (ApplicationException e) {
                log.error(e);
                ServletUtility.handleException(e, request, response);
                return;
            }
        }

        if (OP_SAVE.equalsIgnoreCase(op) || OP_UPDATE.equalsIgnoreCase(op)) {
            try {
                if (dto.getId() > 0) {
                    model.update(dto);
                    ServletUtility.setSuccessMessage("Result Updated Successfully", request);
                    ServletUtility.setDto(dto, request);
                    ServletUtility.forward(getView(), request, response);
                    return;
                } else {
                    model.add(dto);
                    request.getSession().setAttribute("successMessage",
                            "Result Added Successfully");
                    ServletUtility.redirect(ORSView.RESULT_CTL, request, response);
                    return;
                }
            } catch (DuplicateRecordException e) {
                ServletUtility.setDto(dto, request);
                ServletUtility.setErrorMessage("Student ID already exists", request);
            } catch (ApplicationException e) {
                log.error(e);
                ServletUtility.handleDBDown(getView(), request, response);
                return;
            }
        }

        ServletUtility.forward(getView(), request, response);
        log.debug("ResultCtl doPost Ended");
    }

    @Override
    protected String getView() {
        return ORSView.RESULT_VIEW;
    }
}