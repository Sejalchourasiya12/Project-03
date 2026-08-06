package in.co.rays.project_3.dto;

/**
 * ResultDTO - Data Transfer Object for Result
 *
 * @author Sejal Chourasiya
 */
public class ResultDTO extends BaseDTO {

    private String studentId;
    private String percentage;
    private String grade;
    private String resultStatus;

    public String getStudentId() {
        return studentId;
    }
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getPercentage() {
        return percentage;
    }
    public void setPercentage(String percentage) {
        this.percentage = percentage;
    }

    public String getGrade() {
        return grade;
    }
    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getResultStatus() {
        return resultStatus;
    }
    public void setResultStatus(String resultStatus) {
        this.resultStatus = resultStatus;
    }

    @Override
    public String getKey() {
        return id + "";
    }

    @Override
    public String getValue() {
        return resultStatus;
    }
}