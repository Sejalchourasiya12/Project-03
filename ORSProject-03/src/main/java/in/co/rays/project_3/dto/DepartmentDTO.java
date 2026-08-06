package in.co.rays.project_3.dto;

public class DepartmentDTO extends BaseDTO {

	private String departmentName;
	private String hodName;
	private String totalFaculty;
	private String location;

	public String getDepartmentName() {
		return departmentName;
	}
	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}
	public String getHodName() {
		return hodName;
	}
	public void setHodName(String hodName) {
		this.hodName = hodName;
	}
	public String getTotalFaculty() {
		return totalFaculty;
	}
	public void setTotalFaculty(String totalFaculty) {
		this.totalFaculty = totalFaculty;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}

	@Override
	public String getKey() {
		return getId() + "";
	}

	@Override
	public String getValue() {
		return location;
	}

}