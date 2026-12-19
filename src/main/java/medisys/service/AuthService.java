package medisys.service;

import java.util.ArrayList;
import java.util.List;

import medisys.model.enums.Role;
import medisys.model.user.Doctor;
import medisys.model.user.User;
import medisys.repository.Repository;

public class AuthService {
    private final Repository<User> userRepo;

    public AuthService(Repository<User> userRepo) {
        if (userRepo == null) {
            throw new IllegalArgumentException("User repository cannot be null");
        }
        this.userRepo = userRepo;
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String cleanUsername = username.trim();
        for (User user : userRepo.findAll()) {
            if (user.getUsername().equals(cleanUsername) && user.getPassword().equals(password)) {
                if (user.getRole() == Role.DOCTOR && !((Doctor) user).isActive()) {
                    return null;
                }
                return user;
            }
        }
        return null;
    }

    public void saveUser(User user) {
        userRepo.save(user);
    }

    public User findUserById(String id) {
        return userRepo.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        for (User user : userRepo.findAll()) {
            if (user.getRole() == Role.DOCTOR) {
                doctors.add((Doctor) user);
            }
        }
        return doctors;
    }

    public List<Doctor> getActiveDoctors() {
        List<Doctor> activeDoctors = new ArrayList<>();
        for (Doctor doctor : getAllDoctors()) {
            if (doctor.isActive()) {
                activeDoctors.add(doctor);
            }
        }
        return activeDoctors;
    }
}