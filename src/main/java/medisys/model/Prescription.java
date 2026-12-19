package medisys.model;

import medisys.model.enums.Identifiable;

public class Prescription implements Identifiable {
    private final String id;
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final String medicineId;
    private final int quantity;
    private final String dosageInstructions;
    private boolean dispensed;

    public Prescription(
            String id, String appointmentId, String patientId, String doctorId,
            String medicineId, int quantity, String dosageInstructions, boolean dispensed) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Prescription ID is required");
        if (appointmentId == null || patientId == null || doctorId == null || medicineId == null) {
            throw new IllegalArgumentException("Appointment, patient, doctor, and medicine IDs are required");
        }
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be greater than zero");

        this.id = id.trim();
        this.appointmentId = appointmentId.trim();
        this.patientId = patientId.trim();
        this.doctorId = doctorId.trim();
        this.medicineId = medicineId.trim();
        this.quantity = quantity;
        this.dosageInstructions = (dosageInstructions == null) ? "" : dosageInstructions.trim();
        this.dispensed = dispensed;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDosageInstructions() {
        return dosageInstructions;
    }

    public boolean isDispensed() {
        return dispensed;
    }

    public void setDispensed(boolean dispensed) {
        this.dispensed = dispensed;
    }
}