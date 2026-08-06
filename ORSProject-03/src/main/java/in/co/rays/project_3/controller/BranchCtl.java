package in.co.rays.project_3.controller;

import java.io.IOException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import in.co.rays.project_3.dto.BaseDTO;
import in.co.rays.project_3.dto.BranchDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.model.BranchModelInt;
import in.co.rays.project_3.model.ModelFactory;
import in.co.rays.project_3.util.DataUtility;
import in.co.rays.project_3.util.DataValidator;
import in.co.rays.project_3.util.PropertyReader;
import in.co.rays.project_3.util.ServletUtility;

/**
 * BranchCtl - Controller for Branch
 *
 * @author Sejal Chourasiya
 */
@WebServlet(name = "BranchCtl", urlPatterns = { "/ctl/BranchCtl" })
public class BranchCtl extends BaseCtl {

    private static Logger log = Logger.getLogger(BranchCtl.class);

    // Manager Name: alphabets and spaces only
    private static final Pattern MANAGER_NAME_PATTERN =
            Pattern.compile("^[a-zA-Z ]+$");

    // Contact No: 10 digit mobile number
    private static final Pattern CONTACT_NO_PATTERN =
            Pattern.compile("^[0-9]{10}$");

    @Override
    protected boolean validate(HttpServletRequest request) {

        boolean pass = true;

        // Branch Name — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("branchName"))) {
            request.setAttribute("branchName",
                    PropertyReader.getValue("error.require", "Branch Name"));
            pass = false;
        }

        // City — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("city"))) {
            request.setAttribute("city",
                    PropertyReader.getValue("error.require", "City"));
            pass = false;
        }

        // Manager Name — required + alphabets only
        if (DataValidator.isNull(request.getParameter("managerName"))) {
            request.setAttribute("managerName",
                    PropertyReader.getValue("error.require", "Manager Name"));
            pass = false;
        } else if (!MANAGER_NAME_PATTERN.matcher(
                request.getParameter("managerName").trim()).matches()) {
            request.setAttribute("managerName",
                    "Manager Name must contain alphabets only");
            pass = false;
        }

        // Contact No — required + 10 digits
        if (DataValidator.isNull(request.getParameter("contactNo"))) {
            request.setAttribute("contactNo",
                    PropertyReader.getValue("error.require", "Contact No"));
            pass = false;
        } else if (!CONTACT_NO_PATTERN.matcher(
                request.getParameter("contactNo").trim()).matches()) {
            request.setAttribute("contactNo",
                    "Contact No must be a valid 10 digit number");
            pass = false;
        }

        return pass;
    }

    @Override
    protected BaseDTO populateDTO(HttpServletRequest request) {

        BranchDTO dto = new BranchDTO();

        dto.setId(DataUtility.getLong(request.getParameter("id")));
        dto.setBranchName(DataUtility.getString(request.getParameter("branchName")));
        dto.setCity(DataUtility.getString(request.getParameter("city")));
        dto.setManagerName(DataUtility.getString(request.getParameter("managerName")));
        dto.setContactNo(DataUtility.getString(request.getParameter("contactNo")));

        populateBean(dto, request);

        return dto;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        log.debug("BranchCtl doGet Started");

        String successMsg = (String) request.getSession().getAttribute("successMessage");
        if (successMsg != null) {
            ServletUtility.setSuccessMessage(successMsg, request);
            request.getSession().removeAttribute("successMessage");
        }

        long id = DataUtility.getLong(request.getParameter("id"));
        BranchModelInt model = ModelFactory.getInstance().getBranchModel();

        if (id > 0) {
            try {
                BranchDTO dto = model.findByPK(id);
                ServletUtility.setDto(dto, request);
            } catch (ApplicationException e) {
                log.error(e);
                ServletUtility.handleException(e, request, response);
                return;
            }
        }

        ServletUtility.forward(getView(), request, response);
        log.debug("BranchCtl doGet Ended");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        log.debug("BranchCtl doPost Started");

        String op = DataUtility.getString(request.getParameter("operation"));
        BranchModelInt model = ModelFactory.getInstance().getBranchModel();
        BranchDTO dto = (BranchDTO) populateDTO(request);

        try {

            if (OP_SAVE.equalsIgnoreCase(op) || OP_UPDATE.equalsIgnoreCase(op)) {

                if (dto.getId() > 0) {
                    model.update(dto);
                    ServletUtility.setSuccessMessage("Branch Updated Successfully", request);
                    ServletUtility.setDto(dto, request);
                    ServletUtility.forward(getView(), request, response);
                    return;
                } else {
                    model.add(dto);
                    request.getSession().setAttribute("successMessage",
                            "Branch Added Successfully");
                    ServletUtility.redirect(ORSView.BRANCH_CTL, request, response);
                    return;
                }

            } else if (OP_RESET.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.BRANCH_CTL, request, response);
                return;

            } else if (OP_CANCEL.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.BRANCH_LIST_CTL, request, response);
                return;
            }

            ServletUtility.setDto(dto, request);
            ServletUtility.forward(getView(), request, response);

        } catch (ApplicationException e) {
            log.error(e);
            ServletUtility.handleDBDown(getView(), request, response);
            return;
        }catch (DuplicateRecordException e) {
            ServletUtility.setDto(dto, request);
            ServletUtility.setErrorMessage(e.getMessage(), request);
            ServletUtility.forward(getView(), request, response);
        }

        log.debug("BranchCtl doPost Ended");
    }

    @Override
    protected String getView() {
        return ORSView.BRANCH_VIEW;
    }
}