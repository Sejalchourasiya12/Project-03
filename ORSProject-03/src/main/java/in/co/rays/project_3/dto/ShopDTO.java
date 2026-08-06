package in.co.rays.project_3.dto;

/**
 * ShopDTO - Data Transfer Object for Shop
 *
 * @author Sejal Chourasiya
 */
public class ShopDTO extends BaseDTO {

    private String shopName;
    private String ownerName;
    private String address;
    private String contactNo;

    public String getShopName() {
        return shopName;
    }
    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getOwnerName() {
        return ownerName;
    }
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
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
        return shopName;
    }
}