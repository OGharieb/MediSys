package medisys.model.user;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import medisys.model.WorkingHours;
import medisys.model.enums.Department;
import medisys.model.enums.Permission;
import medisys.model.enums.Role;

public class Doctor extends User{
    String specialty;
    Department department;
    private WorkingHours workingHours;
    Double consultationFee;
    private boolean active = true;


    private static final Set<Permission> PERMISSIONS = Collections.unmodifiableSet(
        EnumSet.of(Permission.VIEW_CLINICAL_RECORDS,Permission.WRITE_MEDICAL_NOTES,Permission.PRESCRIBE_MEDICATION));

    public Doctor(String id, String name, String phone, String username, String password,String specialty,Department department,WorkingHours workingHours,Double consultationFee) {
        super(id, name, phone, username, password);
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("Specialty is required");
        }
        if (department == null) {
            throw new IllegalArgumentException("Department is required");
        }
        if (workingHours == null) {
            throw new IllegalArgumentException("Working hours are required");
        }
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative");
        }

        this.specialty = specialty.trim();
        this.department = department;
        this.workingHours = workingHours;
        this.consultationFee = consultationFee;
    }


    

    @Override
    public Role getRole(){
        return Role.DOCTOR;
    }

    @Override
    public Set<Permission> getPermissions(){
        return PERMISSIONS;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("Specialty cannot be blank");
        }
        this.specialty = specialty.trim();
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null");
        }
        this.department = department;
    }

    public WorkingHours getWorkingHours() {
        return workingHours;
    }

    public void setWorkingHours(WorkingHours workingHours) {
        if (workingHours == null) {
            throw new IllegalArgumentException("Working hours cannot be null");
        }
        this.workingHours = workingHours;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative");
        }
        this.consultationFee = consultationFee;
    }
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    

    
    



}