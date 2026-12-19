package medisys.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import medisys.factory.UserFactory;
import medisys.factory.UserRequest;
import medisys.model.Medicine;
import medisys.model.Patient;
import medisys.model.enums.Department;
import medisys.model.enums.Role;
import medisys.model.user.User;

public class DataSeeder {

    private DataSeeder() {}

    public static void seedIfEmpty(
        Repository<User> userRepo,
        Repository<Patient> patientRepo,
        Repository<Medicine> medicineRepo
    ) {
        if (userRepo.findAll().isEmpty()) {
            userRepo.save(UserFactory.createUser(
                new UserRequest(Role.ADMIN, "U-01", "Omar Admin", "01000000001", "admin", "1234")
            ));
            userRepo.save(UserFactory.createUser(
                new UserRequest(Role.DOCTOR, "D-01", "Dr. Tarek Hassan", "01200000002", "doctor", "1234")
                    .withSpecialty("Interventional Cardiology")
                    .withDepartment(Department.CARDIOLOGY)
                    .withWorkingHours(LocalTime.of(9, 0), LocalTime.of(16, 0))
                    .withConsultationFee(450.0)
            ));
            userRepo.save(UserFactory.createUser(
                new UserRequest(Role.DOCTOR, "D-02", "Dr. Salma Adel", "01200000006", "salma", "1234")
                    .withSpecialty("Pediatric Neurology")
                    .withDepartment(Department.PEDIATRICS)
                    .withWorkingHours(LocalTime.of(10, 0), LocalTime.of(18, 0))
                    .withConsultationFee(400.0)
            ));
            userRepo.save(UserFactory.createUser(
                new UserRequest(Role.RECEPTIONIST, "R-01", "Mona Reception", "01100000003", "reception", "1234")
            ));
            userRepo.save(UserFactory.createUser(
                new UserRequest(Role.PHARMACIST, "PH-01", "Karim Pharmacy", "01500000004", "pharma", "1234")
            ));
            userRepo.save(UserFactory.createUser(
                new UserRequest(Role.ACCOUNTANT, "AC-01", "Youssef Billing", "01000000005", "billing", "1234")
            ));
        }

        if (patientRepo.findAll().isEmpty()) {
            patientRepo.save(new Patient(
                "P-01", "Ahmed Mahmoud", "01012345678",
                LocalDate.of(1988, 5, 14), "Smouha, Alexandria", "01098765432"
            ));
            patientRepo.save(new Patient(
                "P-02", "Nourhan Ibrahim", "01223344556",
                LocalDate.of(1999, 11, 2), "Gleem, Alexandria", "01299887766"
            ));
        }

        if (medicineRepo.findAll().isEmpty()) {
            medicineRepo.save(new Medicine("M-01", "Panadol Extra 500mg", 50, 45.0, 10));
            medicineRepo.save(new Medicine("M-02", "Augmentin 1g", 8, 135.0, 10)); // Starts in Low Stock to demo Observer alert!
            medicineRepo.save(new Medicine("M-03", "Concor 5mg", 25, 90.0, 5));
        }
    }
}