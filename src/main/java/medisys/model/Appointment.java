package medisys.model;

import java.time.LocalDate;
import java.time.LocalTime;

import medisys.model.enums.AppointmentStatus;
import medisys.model.enums.Identifiable;
import medisys.model.enums.Priority;
public class Appointment implements Identifiable {
    private final String id;
    private final String patientId;
    private final String doctorId;
    private LocalDate date;
    private LocalTime time;
    private AppointmentStatus status;
    private String medicalNotes;
    private String queueToken = "";
    private Priority priority = Priority.NORMAL;
    private String vitals = "";
    private String diagnosis = "";
    public Appointment(
            String id, String patientId, String doctorId,
            LocalDate date, LocalTime time, AppointmentStatus status, String medicalNotes) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Appointment ID is required");
        if (patientId == null || patientId.isBlank())
            throw new IllegalArgumentException("Patient ID is required");
        if (doctorId == null || doctorId.isBlank())
            throw new IllegalArgumentException("Doctor ID is required");
        if (date == null || time == null || status == null) {
            throw new IllegalArgumentException("Date, time, and status are required");
        }

        this.id = id.trim();
        this.patientId = patientId.trim();
        this.doctorId = doctorId.trim();
        this.date = date;
        this.time = time;
        this.status = status;
        this.medicalNotes = (medicalNotes == null) ? "" : medicalNotes.trim();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Date cannot be null");
        if (status != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Cannot reschedule a " + status + " appointment");
        }
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        if (time == null) throw new IllegalArgumentException("Time cannot be null");
        if (status != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Cannot reschedule a " + status + " appointment");
        }
        this.time = time;
    }
    public AppointmentStatus getStatus() {
        return status;
    }

    public boolean canTransitionTo(AppointmentStatus nextStatus) {
        return this.status.canTransitionTo(nextStatus);
    }

    public void transitionTo(AppointmentStatus nextStatus) {
        if (!canTransitionTo(nextStatus)) {
            throw new IllegalStateException(
                "Invalid status transition from " + this.status + " to " + nextStatus
            );
        }
        this.status = nextStatus;
    }

  
    public String getMedicalNotes() {
        return medicalNotes;
    }

    public void setMedicalNotes(String medicalNotes) {
        this.medicalNotes = (medicalNotes == null) ? "" : medicalNotes.trim();
    }

    public String getQueueToken() {
        return queueToken;
    }

    public void setQueueToken(String queueToken) {
        this.queueToken = (queueToken == null) ? "" : queueToken.trim();
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        if (priority == null) throw new IllegalArgumentException("Priority cannot be null");
        this.priority = priority;
    }

    public String getVitals() {
        return vitals;
    }

    public void setVitals(String vitals) {
        this.vitals = (vitals == null) ? "" : vitals.trim();
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = (diagnosis == null) ? "" : diagnosis.trim();
    }
}