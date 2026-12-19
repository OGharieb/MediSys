package medisys.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import medisys.model.Appointment;
import medisys.model.Invoice;
import medisys.model.Medicine;
import medisys.model.Patient;
import medisys.model.Prescription;
import medisys.model.enums.Identifiable;
import medisys.model.enums.Permission;
import medisys.model.enums.Priority;
import medisys.model.user.Doctor;
import medisys.model.user.User;
import medisys.repository.BinaryRepository;
import medisys.repository.DataSeeder;
import medisys.repository.Repository;
import medisys.service.decorator.BillComponent;
import medisys.service.strategy.PaymentStrategy;

public class HospitalFacade {
    private final Repository<User> userRepo;
    private final Repository<Patient> patientRepo;
    private final Repository<Appointment> appointmentRepo;
    private final Repository<Medicine> medicineRepo;
    private final Repository<Prescription> prescriptionRepo;
    private final Repository<Invoice> invoiceRepo;

    private final AuthService authService;
    private final AppointmentService appointmentService;
    private final PharmacyService pharmacyService;
    private final BillingService billingService;
    private final LowStockNotifier lowStockNotifier;

    private User currentUser;

    public HospitalFacade() {
        this.userRepo = new BinaryRepository<>("data/users.dat");
        this.patientRepo = new BinaryRepository<>("data/patients.dat");
        this.appointmentRepo = new BinaryRepository<>("data/appointments.dat");
        this.medicineRepo = new BinaryRepository<>("data/medicines.dat");
        this.prescriptionRepo = new BinaryRepository<>("data/prescriptions.dat");
        this.invoiceRepo = new BinaryRepository<>("data/invoices.dat");

        DataSeeder.seedIfEmpty(userRepo, patientRepo, medicineRepo);

        this.authService = new AuthService(userRepo);
        this.appointmentService = new AppointmentService(appointmentRepo, patientRepo, userRepo);
        this.pharmacyService = new PharmacyService(medicineRepo, prescriptionRepo);
        this.billingService = new BillingService(invoiceRepo);

        this.lowStockNotifier = new LowStockNotifier();
        this.pharmacyService.addObserver(lowStockNotifier);

        for (Medicine m : pharmacyService.getLowStockMedicines()) {
            lowStockNotifier.onLowStock(m);
        }
    }


    public <T extends Identifiable> String generateId(String prefix, List<T> existingItems) {
        int max = existingItems.size();
        String candidate;
        do {
            max++;
            candidate = String.format("%s-%02d", prefix, max);
        } while (existsId(candidate, existingItems));
        return candidate;
    }

    private <T extends Identifiable> boolean existsId(String id, List<T> items) {
        for (T item : items) {
            if (item.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }


    public User login(String username, String password) {
        this.currentUser = authService.login(username, password);
        return this.currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean currentUserHas(Permission permission) {
        return currentUser != null && currentUser.hasPermission(permission);
    }

    public List<User> getAllUsers() {
        return authService.getAllUsers();
    }

    public List<Doctor> getAllDoctors() {
        return authService.getAllDoctors();
    }

    public List<Doctor> getActiveDoctors() {
        return authService.getActiveDoctors();
    }

    public User findUserById(String id) {
        return authService.findUserById(id);
    }

    public void saveUser(User user) {
        authService.saveUser(user);
    }

    // --- Patients ---

    public void savePatient(Patient patient) {
        appointmentService.savePatient(patient);
    }

    public Patient findPatientById(String id) {
        return appointmentService.findPatientById(id);
    }

    public List<Patient> getAllPatients() {
        return appointmentService.getAllPatients();
    }

    public List<Patient> searchPatients(String query) {
        return appointmentService.searchPatients(query);
    }


    public String getBookingError(String patientId, String doctorId, LocalDate date, LocalTime time) {
        return appointmentService.getBookingError(patientId, doctorId, date, time);
    }

    public Appointment bookAppointment(
            String patientId, String doctorId, LocalDate date, LocalTime time, String notes) {
        String id = generateId("APT", appointmentService.getAllAppointments());
        return appointmentService.bookAppointment(id, patientId, doctorId, date, time, notes);
    }

    public void rescheduleAppointment(String appointmentId, LocalDate newDate, LocalTime newTime) {
        appointmentService.rescheduleAppointment(appointmentId, newDate, newTime);
    }

    public void cancelAppointment(String appointmentId) {
        appointmentService.cancelAppointment(appointmentId);
    }

    public void markNoShow(String appointmentId) {
        appointmentService.markNoShow(appointmentId);
    }

    public void checkInPatient(String appointmentId, Priority priority) {
        appointmentService.checkInPatient(appointmentId, priority);
    }

    public List<Appointment> getWaitingQueue(LocalDate date, String doctorId) {
        return appointmentService.getWaitingQueue(date, doctorId);
    }

    public Appointment callNextPatient(LocalDate date, String doctorId) {
        return appointmentService.callNextPatient(date, doctorId);
    }

    public void completeConsultation(
            String appointmentId, String vitals, String diagnosis, String notes) {
        appointmentService.completeConsultation(appointmentId, vitals, diagnosis, notes);
    }

    public Appointment findAppointmentById(String id) {
        return appointmentService.findAppointmentById(id);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return appointmentService.getAppointmentsByDoctor(doctorId);
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointmentService.getAppointmentsByPatient(patientId);
    }



    public void addStockObserver(StockObserver observer) {
        pharmacyService.addObserver(observer);
    }

    public List<String> getLowStockAlerts() {
        return lowStockNotifier.getAlerts();
    }

    public void saveMedicine(Medicine medicine) {
        pharmacyService.saveMedicine(medicine);
    }

    public void addStock(String medicineId, int quantity) {
        pharmacyService.addStock(medicineId, quantity);
        Medicine updated = pharmacyService.findMedicineById(medicineId);
        if (updated != null && !updated.isLowStock()) {
            lowStockNotifier.clearAlertFor(updated.getName());
        }
    }

    public boolean canDispense(String prescriptionId) {
        return pharmacyService.canDispense(prescriptionId);
    }

    public void dispensePrescription(String prescriptionId) {
        pharmacyService.dispensePrescription(prescriptionId);
    }

    public void rejectPrescription(String prescriptionId) {
        pharmacyService.rejectPrescription(prescriptionId);
    }

    public void addPrescription(Prescription prescription) {
        pharmacyService.addPrescription(prescription);
    }

    public Medicine findMedicineById(String id) {
        return pharmacyService.findMedicineById(id);
    }

    public List<Medicine> getAllMedicines() {
        return pharmacyService.getAllMedicines();
    }

    public List<Medicine> getLowStockMedicines() {
        return pharmacyService.getLowStockMedicines();
    }

    public List<Prescription> getAllPrescriptions() {
        return pharmacyService.getAllPrescriptions();
    }

    public List<Prescription> getPendingPrescriptions() {
        return pharmacyService.getPendingPrescriptions();
    }


    public Invoice createInvoice(String patientId, String appointmentId, BillComponent bill) {
        String id = generateId("INV", billingService.getAllInvoices());
        return billingService.createInvoice(id, patientId, appointmentId, bill);
    }

    public boolean canPay(String invoiceId, double amount) {
        return billingService.canPay(invoiceId, amount);
    }

    public void processPayment(String invoiceId, double amount, PaymentStrategy strategy) {
        billingService.processPayment(invoiceId, amount, strategy);
    }

    public List<Invoice> getAllInvoices() {
        return billingService.getAllInvoices();
    }

    public List<Invoice> getUnpaidInvoices() {
        return billingService.getUnpaidInvoices();
    }

    public double getTotalRevenueCollected() {
        return billingService.getTotalRevenueCollected();
    }
}