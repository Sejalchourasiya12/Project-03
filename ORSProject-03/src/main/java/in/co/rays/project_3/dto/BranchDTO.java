package in.co.rays.project_3.dto;

/**
 * BranchDTO - Data Transfer Object for Branch
 *
 * @author Sejal Chourasiya
 */
public class BranchDTO extends BaseDTO {

    private String branchName;
    private String city;
    private String managerName;
    private String contactNo;

    public String getBranchName() {
        return branchName;
    }
    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getCity() {
        return city;
    }
    public void setCity(String city) {
        this.city = city;
    }

    public String getManagerName() {
        return managerName;
    }
    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getContactNo() {
        return contactNo;
    }
    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    @Override
    public String getKey() {
        return id + "";
    }

    @Override
    public String getValue() {
        return branchName;
    }
}