package in.co.rays.project_3.controller;

import java.io.IOException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import in.co.rays.project_3.dto.BaseDTO;
import in.co.rays.project_3.dto.ShopDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.model.ShopModelInt;
import in.co.rays.project_3.model.ModelFactory;
import in.co.rays.project_3.util.DataUtility;
import in.co.rays.project_3.util.DataValidator;
import in.co.rays.project_3.util.PropertyReader;
import in.co.rays.project_3.util.ServletUtility;

/**
 * ShopCtl - Controller for Shop
 *
 * @author Sejal Chourasiya
 */
@WebServlet(name = "ShopCtl", urlPatterns = { "/ctl/ShopCtl" })
public class ShopCtl extends BaseCtl {

    private static Logger log = Logger.getLogger(ShopCtl.class);

    // Owner Name: alphabets and spaces only
    private static final Pattern OWNER_NAME_PATTERN =
            Pattern.compile("^[a-zA-Z ]+$");

    // Contact No: 10 digit mobile number
    private static final Pattern CONTACT_NO_PATTERN =
            Pattern.compile("^[0-9]{10}$");

    @Override
    protected boolean validate(HttpServletRequest request) {

        boolean pass = true;

        // Shop Name — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("shopName"))) {
            request.setAttribute("shopName",
                    PropertyReader.getValue("error.require", "Shop Name"));
            pass = false;
        }

        // Owner Name — required + alphabets only
        if (DataValidator.isNull(request.getParameter("ownerName"))) {
            request.setAttribute("ownerName",
                    PropertyReader.getValue("error.require", "Owner Name"));
            pass = false;
        } else if (!OWNER_NAME_PATTERN.matcher(
                request.getParameter("ownerName").trim()).matches()) {
            request.setAttribute("ownerName",
                    "Owner Name must contain alphabets only");
            pass = false;
        }

        // Address — required (preloaded dropdown)
        if (DataValidator.isNull(request.getParameter("address"))) {
            request.setAttribute("address",
                    PropertyReader.getValue("error.require", "Address"));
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

        ShopDTO dto = new ShopDTO();

        dto.setId(DataUtility.getLong(request.getParameter("id")));
        dto.setShopName(DataUtility.getString(request.getParameter("shopName")));
        dto.setOwnerName(DataUtility.getString(request.getParameter("ownerName")));
        dto.setAddress(DataUtility.getString(request.getParameter("address")));
        dto.setContactNo(DataUtility.getString(request.getParameter("contactNo")));

        populateBean(dto, request);

        return dto;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        log.debug("ShopCtl doGet Started");

        String successMsg = (String) request.getSession().getAttribute("successMessage");
        if (successMsg != null) {
            ServletUtility.setSuccessMessage(successMsg, request);
            request.getSession().removeAttribute("successMessage");
        }

        long id = DataUtility.getLong(request.getParameter("id"));
        ShopModelInt model = ModelFactory.getInstance().getShopModel();

        if (id > 0) {
            try {
                ShopDTO dto = model.findByPK(id);
                ServletUtility.setDto(dto, request);
            } catch (ApplicationException e) {
                log.error(e);
                ServletUtility.handleException(e, request, response);
                return;
            }
        }

        ServletUtility.forward(getView(), request, response);
        log.debug("ShopCtl doGet Ended");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        log.debug("ShopCtl doPost Started");

        String op = DataUtility.getString(request.getParameter("operation"));
        ShopModelInt model = ModelFactory.getInstance().getShopModel();
        ShopDTO dto = (ShopDTO) populateDTO(request);

        try {

            if (OP_SAVE.equalsIgnoreCase(op) || OP_UPDATE.equalsIgnoreCase(op)) {

                if (dto.getId() > 0) {
                    model.update(dto);
                    ServletUtility.setSuccessMessage("Shop Updated Successfully", request);
                    ServletUtility.setDto(dto, request);
                    ServletUtility.forward(getView(), request, response);
                    return;
                } else {
                    model.add(dto);
                    request.getSession().setAttribute("successMessage",
                            "Shop Added Successfully");
                    ServletUtility.redirect(ORSView.SHOP_CTL, request, response);
                    return;
                }

            } else if (OP_RESET.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.SHOP_CTL, request, response);
                return;

            } else if (OP_CANCEL.equalsIgnoreCase(op)) {
                ServletUtility.redirect(ORSView.SHOP_LIST_CTL, request, response);
                return;
            }

            ServletUtility.setDto(dto, request);
            ServletUtility.forward(getView(), request, response);

        } catch (ApplicationException e) {
            log.error(e);
            ServletUtility.handleDBDown(getView(), request, response);
            return;
        } catch (DuplicateRecordException e) {
            ServletUtility.setDto(dto, request);
            ServletUtility.setErrorMessage(e.getMessage(), request);
            ServletUtility.forward(getView(), request, response);
        }

        log.debug("ShopCtl doPost Ended");
    }

    @Override
    protected String getView() {
        return ORSView.SHOP_VIEW;
    }
}