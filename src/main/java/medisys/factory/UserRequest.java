package medisys.factory;
import java.time.LocalTime;

import medisys.model.WorkingHours;
import medisys.model.enums.Department;
import medisys.model.enums.Role;;

public class UserRequest {

    private final Role role;
    private final String id;
    private final String name;
    private final String phone;
    private final String username;
    private final String password;

    private String specialty;
    private Department department;
    private WorkingHours workingHours;
    private Double consultationFee;

    public UserRequest(Role role, String id, String name, String phone, String username, String password) {
        if(role==null){
            throw new IllegalArgumentException("Role is required");
        }
        this.role = role;
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.username = username;
        this.password = password;
    }

    public UserRequest withSpecialty(String specialty){
        this.specialty=specialty;
        return this;
    }

    public UserRequest withDepartment(Department department){
        this.department=department;
        return this;
    }

    public UserRequest withWorkingHours(WorkingHours workingHours) {
        this.workingHours = workingHours;
        return this;
    }

    public UserRequest withWorkingHours(LocalTime start, LocalTime end) {
        this.workingHours = new WorkingHours(start, end);
        return this;
    }
    public UserRequest withConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
        return this;
    }

    public Role getRole() {
        return role;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getSpecialty() {
        return specialty;
    }

    public Department getDepartment() {
        return department;
    }

    public Double getConsultationFee() {
        return consultationFee;
    }

    public WorkingHours getWorkingHours() {
        return workingHours;
    }
    
    
    
}

