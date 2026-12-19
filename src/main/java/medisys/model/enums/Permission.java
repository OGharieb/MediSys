package medisys.model.enums;

public enum Permission {
    MANAGE_USERS,
    VIEW_SYSTEM_REPORTS,

    // Receptionist
    MANAGE_PATIENTS,
    SCHEDULE_APPOINTMENTS,

    // Doctor
    VIEW_CLINICAL_RECORDS,
    WRITE_MEDICAL_NOTES,
    PRESCRIBE_MEDICATION,

    // Pharmacist
    MANAGE_INVENTORY,
    DISPENSE_MEDICATION,

    // Accountant
    MANAGE_BILLING,
    PROCESS_PAYMENTS
    
}