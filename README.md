# MediSys — Smart Hospital Management System

An object-oriented desktop Hospital and Clinic Management System developed in **Java 21** and **JavaFX 21** with local binary serialization (`data/*.dat`).

**Course:** Programming II (Fall 2026) — Alexandria University, Faculty of Engineering (SSP)  
**Team Members:**  
- Omar Gharieb Danial (ID: 10217)  
- Mohammed Amr (ID: 10358)

---

## 1. Prerequisites

Ensure the following tools are installed on your machine before running the application:

- **Java Development Kit (JDK):** Version **21** or newer (`java -version`)
- **Apache Maven:** Version **3.9+** (`mvn -version`)

*(Note: All required JavaFX 21 dependencies are managed automatically through `pom.xml`.)*

---

## 2. Setup & How to Run

### Option A — Run via Terminal (Recommended)
Open a terminal in the project root directory (the folder containing `pom.xml`) and run:

```bash
mvn clean javafx:run
```

### Option B — Run via IDE (IntelliJ IDEA / VS Code / Eclipse)
1. Open the project root folder as a **Maven Project** and allow Maven dependencies to sync.
2. Locate the entry-point class:
   ```text
   src/main/java/medisys/ui/Launcher.java
   ```
3. Run `Launcher.main(String[] args)`.  
   *(Always launch via `Launcher.java` rather than `MediSysApp.java` so Java 21 loads the JavaFX runtime classpath cleanly without manual VM module flags.)*

---

## 3. Data Persistence & Auto-Seeded Demo Accounts

On first launch, MediSys automatically creates the local `data/` directory and binary storage files (`users.dat`, `patients.dat`, `appointments.dat`, `medicines.dat`, `prescriptions.dat`, and `invoices.dat`). If the database is empty, `DataSeeder` populates initial staff, patients, and pharmacy inventory automatically.

All default accounts share the password **`1234`**:

| Role | Username | Password | Details / Shift |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `1234` | Full access to all 7 clinical, operational, and staff modules |
| **Doctor** | `doctor` | `1234` | Dr. Tarek Hassan — Cardiology (`09:00` – `16:00`, EGP 450) |
| **Doctor** | `salma` | `1234` | Dr. Salma Adel — Pediatrics (`10:00` – `18:00`, EGP 400) |
| **Receptionist** | `reception` | `1234` | Patient registration, slot booking, check-in & priority queue |
| **Pharmacist** | `pharma` | `1234` | Prescription dispensing, stock management & low-stock alerts |
| **Accountant** | `billing` | `1234` | Itemized Decorator invoice generation & Strategy payments |

*(To reset the application back to a clean initial demo state at any time, close the app and delete the `data/` folder before relaunching.)*

---

## 4. Project Structure & Design Patterns Summary

```text
src/main/java/medisys/
├── model/          # Domain entities (User hierarchy, Patient, Appointment, Medicine, Prescription, Invoice)
├── factory/        # Creational Pattern: UserFactory + fluent UserRequest builder
├── repository/     # Generic Repository<T> contract, BinaryRepository<T> (.dat I/O), DataSeeder
├── service/        # Domain services, StockObserver + LowStockNotifier (Observer), HospitalFacade (Facade)
│   ├── decorator/  # Structural Pattern: BillComponent, ConsultationBill, Medicine/ServiceFee/Discount Decorators
│   └── strategy/   # Behavioral Pattern: PaymentStrategy (CashPayment, CardPayment, InsurancePayment)
└── ui/             # JavaFX 21 presentation layer (Launcher, MediSysApp, MainLayout, UiComponents, 7 role views)
```