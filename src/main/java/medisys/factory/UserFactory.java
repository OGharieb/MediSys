

package medisys.factory;

import medisys.model.user.Accountant;
import medisys.model.user.Administrator;
import medisys.model.user.Doctor;
import medisys.model.user.Pharmacist;
import medisys.model.user.Receptionist;
import medisys.model.user.User;

public class UserFactory{
    private UserFactory() {}

    public static User createUser(UserRequest request){
        if(request==null){
            throw new IllegalArgumentException("UserRequest cant be null");
        
        }

        switch (request.getRole()) {
            case ADMIN:
                return new Administrator(request.getId(), request.getName(), request.getPhone(), request.getUsername(), request.getPassword());
            case RECEPTIONIST:
                return new Receptionist(request.getId(), request.getName(), request.getPhone(), request.getUsername(), request.getPassword()) ;
            case PHARMACIST:
                return new Pharmacist(request.getId(), request.getName(), request.getPhone(), request.getUsername(), request.getPassword());
            case ACCOUNTANT:
                return new Accountant(request.getId(), request.getName(), request.getPhone(), request.getUsername(), request.getPassword());
            case DOCTOR:
                if(request.getSpecialty()==null||request.getDepartment()==null||request.getWorkingHours()==null||request.getConsultationFee()==null){
                    throw new IllegalArgumentException("Doctor requres specialty,department,working hours, and consultation fee");
                }
                return new Doctor(request.getId(), request.getName(), request.getPhone(), request.getUsername(),
                 request.getPassword(),request.getSpecialty(), request.getDepartment(), request.getWorkingHours(), request.getConsultationFee());
            default:
                throw new IllegalArgumentException("Unsupported role: " + request.getRole());
        }
    }

}