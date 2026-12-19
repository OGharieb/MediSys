package medisys.model;

import java.time.LocalDate;

import medisys.model.enums.Identifiable;

public class Patient implements Identifiable {
    private final String id;
    private String name;
    private String phone;
    private LocalDate dateOfBirth;
    private String address;
    private String emergencyContact;

    public Patient(
            String id, String name, String phone,
            LocalDate dateOfBirth, String address, String emergencyContact) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Patient ID is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patient name is required");
        }
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }

        this.id = id.trim();
        this.name = name.trim();
        this.phone = (phone == null) ? "" : phone.trim();
        this.dateOfBirth = dateOfBirth;
        this.address = (address == null) ? "" : address.trim();
        this.emergencyContact = (emergencyContact == null) ? "" : emergencyContact.trim();
    }

    @Override
    public String getId() {
        return id;

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank");
        this.name = name.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = (phone == null) ? "" : phone.trim();
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null)
            throw new IllegalArgumentException("Date of birth cannot be null");
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = (address == null) ? "" : address.trim();
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = (emergencyContact == null) ? "" : emergencyContact.trim();
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}