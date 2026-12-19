package medisys;

import medisys.model.Medicine;
import medisys.model.Patient;
import medisys.model.user.User;
import medisys.repository.BinaryRepository;
import medisys.repository.DataSeeder;
import medisys.repository.Repository;

public class MainTest {
    public static void main(String[] args) {
        Repository<User> users = new BinaryRepository<>("data/users.dat");
        Repository<Patient> patients = new BinaryRepository<>("data/patients.dat");
        Repository<Medicine> medicines = new BinaryRepository<>("data/medicines.dat");

        DataSeeder.seedIfEmpty(users, patients, medicines);

        System.out.println("Loaded users: " + users.findAll().size());
        System.out.println("Loaded patients: " + patients.findAll().size());
        System.out.println("Loaded medicines: " + medicines.findAll().size());
    }
}