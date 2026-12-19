package medisys.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import medisys.model.Appointment;
import medisys.model.Patient;
import medisys.model.enums.AppointmentStatus;
import medisys.model.enums.Priority;
import medisys.model.enums.Role;
import medisys.model.user.Doctor;
import medisys.model.user.User;
import medisys.repository.Repository;

public class AppointmentService {
    private final Repository<Appointment> appointmentRepo;
    private final Repository<Patient> patientRepo;
    private final Repository<User> userRepo;

    public AppointmentService(
            Repository<Appointment> appointmentRepo,
            Repository<Patient> patientRepo,
            Repository<User> userRepo) {
        if (appointmentRepo == null || patientRepo == null || userRepo == null) {
            throw new IllegalArgumentException("Repositories cannot be null");
        }
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.userRepo = userRepo;
    }

    // --- Patient Operations ---

    public void savePatient(Patient patient) {
        patientRepo.save(patient);
    }

    public Patient findPatientById(String patientId) {
        return patientRepo.findById(patientId);
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public List<Patient> searchPatients(String query) {
        if (query == null || query.isBlank()) {
            return getAllPatients();
        }
        String q = query.trim().toLowerCase();
        List<Patient> matches = new ArrayList<>();
        for (Patient p : patientRepo.findAll()) {
            if (p.getId().toLowerCase().contains(q)
                    || p.getName().toLowerCase().contains(q)
                    || p.getPhone().toLowerCase().contains(q)) {
                matches.add(p);
            }
        }
        return matches;
    }

    // --- Booking & Scheduling Validation ---

    private Doctor findActiveDoctor(String doctorId) {
        User u = userRepo.findById(doctorId);
        if (u == null || u.getRole() != Role.DOCTOR) {
            return null;
        }
        Doctor doc = (Doctor) u;
        return doc.isActive() ? doc : null;
    }

    private boolean isWithinDoctorHours(Doctor doctor, LocalTime time) {
        return doctor.getWorkingHours().includes(time);
    }

    private boolean hasSlotConflict(String doctorId, LocalDate date, LocalTime time, String excludeAppointmentId) {
        for (Appointment existing : appointmentRepo.findAll()) {
            if (excludeAppointmentId != null && existing.getId().equals(excludeAppointmentId)) {
                continue;
            }
            if (existing.getStatus() == AppointmentStatus.CANCELLED
                    || existing.getStatus() == AppointmentStatus.NO_SHOW) {
                continue;
            }
            if (existing.getDoctorId().equals(doctorId)
                    && existing.getDate().equals(date)
                    && existing.getTime().equals(time)) {
                return true;
            }
        }
        return false;
    }

    public String getBookingError(String patientId, String doctorId, LocalDate date, LocalTime time) {
        if (patientId == null || patientRepo.findById(patientId) == null) {
            return "Patient not found: " + patientId;
        }
        Doctor doctor = findActiveDoctor(doctorId);
        if (doctor == null) {
            return "Doctor does not exist or is currently inactive";
        }
        if (date == null || time == null) {
            return "Date and time are required";
        }
        if (date.isBefore(LocalDate.now())) {
            return "Cannot book an appointment in the past";
        }
        if (!isWithinDoctorHours(doctor, time)) {
            return "Selected time is outside " + doctor.getName() + "'s working hours (" + doctor.getWorkingHours() + ")";
        }
        if (hasSlotConflict(doctorId, date, time, null)) {
            return "Doctor already has an appointment booked at " + time + " on " + date;
        }
        return null;
    }

    public boolean canBook(String patientId, String doctorId, LocalDate date, LocalTime time) {
        return getBookingError(patientId, doctorId, date, time) == null;
    }

    public Appointment bookAppointment(
            String appointmentId,
            String patientId,
            String doctorId,
            LocalDate date,
            LocalTime time,
            String notes) {
        String error = getBookingError(patientId, doctorId, date, time);
        if (error != null) {
            throw new IllegalStateException(error);
        }
        Appointment appointment = new Appointment(
                appointmentId,
                patientId,
                doctorId,
                date,
                time,
                AppointmentStatus.BOOKED,
                notes
        );
        appointmentRepo.save(appointment);
        return appointment;
    }

    public void rescheduleAppointment(String appointmentId, LocalDate newDate, LocalTime newTime) {
        Appointment appt = appointmentRepo.findById(appointmentId);
        if (appt == null) {
            throw new IllegalArgumentException("Appointment not found: " + appointmentId);
        }
        if (appt.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only BOOKED appointments can be rescheduled");
        }
        if (newDate == null || newTime == null || newDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid reschedule date or time");
        }
        Doctor doctor = findActiveDoctor(appt.getDoctorId());
        if (doctor == null) {
            throw new IllegalStateException("Assigned doctor is inactive");
        }
        if (!isWithinDoctorHours(doctor, newTime)) {
            throw new IllegalStateException("New time is outside doctor's working hours (" + doctor.getWorkingHours() + ")");
        }
        if (hasSlotConflict(appt.getDoctorId(), newDate, newTime, appointmentId)) {
            throw new IllegalStateException("Doctor already has an appointment at that date and time");
        }
        appt.setDate(newDate);
        appt.setTime(newTime);
        appointmentRepo.save(appt);
    }

    public void cancelAppointment(String appointmentId) {
        Appointment appt = appointmentRepo.findById(appointmentId);
        if (appt == null) {
            throw new IllegalArgumentException("Appointment not found: " + appointmentId);
        }
        appt.transitionTo(AppointmentStatus.CANCELLED);
        appointmentRepo.save(appt);
    }

    public void markNoShow(String appointmentId) {
        Appointment appt = appointmentRepo.findById(appointmentId);
        if (appt == null) {
            throw new IllegalArgumentException("Appointment not found: " + appointmentId);
        }
        appt.transitionTo(AppointmentStatus.NO_SHOW);
        appointmentRepo.save(appt);
    }

    // --- Live Queue & Check-In ---

    public void checkInPatient(String appointmentId, Priority priority) {
        Appointment appt = appointmentRepo.findById(appointmentId);
        if (appt == null) {
            throw new IllegalArgumentException("Appointment not found: " + appointmentId);
        }
        appt.transitionTo(AppointmentStatus.CHECKED_IN);
        appt.setPriority(priority == null ? Priority.NORMAL : priority);

        int dailyCount = 1;
        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getDate().equals(appt.getDate()) && !a.getQueueToken().isBlank()) {
                dailyCount++;
            }
        }
        appt.setQueueToken(String.format("Q-%03d", dailyCount));
        appointmentRepo.save(appt);
    }

    public List<Appointment> getWaitingQueue(LocalDate date, String doctorId) {
        List<Appointment> queue = new ArrayList<>();
        for (Appointment appt : appointmentRepo.findAll()) {
            boolean sameDate = appt.getDate().equals(date);
            boolean matchesDoctor = (doctorId == null || doctorId.isBlank() || appt.getDoctorId().equals(doctorId));
            if (sameDate && matchesDoctor && appt.getStatus() == AppointmentStatus.CHECKED_IN) {
                queue.add(appt);
            }
        }
        queue.sort(Comparator
                .comparingInt((Appointment a) -> a.getPriority().getWeight()).reversed()
                .thenComparing(Appointment::getTime));
        return queue;
    }

    public Appointment callNextPatient(LocalDate date, String doctorId) {
        for (Appointment active : appointmentRepo.findAll()) {
            if (active.getDate().equals(date)
                    && active.getDoctorId().equals(doctorId)
                    && active.getStatus() == AppointmentStatus.IN_PROGRESS) {
                throw new IllegalStateException(
                        "Doctor already has a consultation IN_PROGRESS (" + active.getId() + ")");
            }
        }
        List<Appointment> waiting = getWaitingQueue(date, doctorId);
        if (waiting.isEmpty()) {
            return null;
        }
        Appointment next = waiting.get(0);
        next.transitionTo(AppointmentStatus.IN_PROGRESS);
        appointmentRepo.save(next);
        return next;
    }

    // --- Consultations ---

    public void completeConsultation(
            String appointmentId, String vitals, String diagnosis, String medicalNotes) {
        Appointment appt = appointmentRepo.findById(appointmentId);
        if (appt == null) {
            throw new IllegalArgumentException("Appointment not found: " + appointmentId);
        }
        if (appt.getStatus() != AppointmentStatus.IN_PROGRESS) {
            throw new IllegalStateException("Appointment must be IN_PROGRESS before completing consultation");
        }
        appt.setVitals(vitals);
        appt.setDiagnosis(diagnosis);
        appt.setMedicalNotes(medicalNotes);
        appt.transitionTo(AppointmentStatus.COMPLETED);
        appointmentRepo.save(appt);
    }

    // --- Lookups ---

    public Appointment findAppointmentById(String id) {
        return appointmentRepo.findById(id);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getDoctorId().equals(doctorId)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getPatientId().equals(patientId)) {
                result.add(a);
            }
        }
        return result;
    }
}