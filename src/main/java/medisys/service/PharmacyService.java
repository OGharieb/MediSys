package medisys.service;

import java.util.ArrayList;
import java.util.List;

import medisys.model.Medicine;
import medisys.model.Prescription;
import medisys.repository.Repository;

public class PharmacyService {
    private final Repository<Medicine> medicineRepo;
    private final Repository<Prescription> prescriptionRepo;
    private final List<StockObserver> observers = new ArrayList<>();

    public PharmacyService(Repository<Medicine> medicineRepo,Repository<Prescription> prescriptionRepo){
        if(medicineRepo==null||prescriptionRepo==null){
            throw new IllegalArgumentException("Repositories cannot be null");
        }
        this.medicineRepo=medicineRepo;
        this.prescriptionRepo=prescriptionRepo;
    }

    public void addObserver(StockObserver observer){
        if(observer!=null&&!observers.contains(observer)){
            observers.add(observer);
        }
    }

    public void removeObserver(StockObserver observer){
        observers.remove(observer); 
    }

    private void notifyLowStock(Medicine medicine){
        for(StockObserver observer : observers){
            observer.onLowStock(medicine);
        }
    }

    public void saveMedicine(Medicine medicine){
        medicineRepo.save(medicine);
        if(medicine.isLowStock()){
            notifyLowStock(medicine);
        }
    }

    public void addStock(String medicineId, int addedQuantity) {
        if (addedQuantity <= 0) {
            throw new IllegalArgumentException("Added quantity must be positive");
        }
        Medicine medicine = medicineRepo.findById(medicineId);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine not found: " + medicineId);
        }
        medicine.setStockQuantity(medicine.getStockQuantity() + addedQuantity);
        medicineRepo.save(medicine);
    }
    
    public boolean canDispense(String prescriptionId) {
        Prescription p = prescriptionRepo.findById(prescriptionId);
        if (p == null || p.isDispensed()) {
            return false;
        }
        Medicine m = medicineRepo.findById(p.getMedicineId());
        return m != null && m.getStockQuantity() >= p.getQuantity();
    }

    public void dispensePrescription(String presprictionId){
        if(!canDispense(presprictionId)){
            throw new IllegalStateException("Cannot dispense prescription:"+ presprictionId);
        }

        Prescription p = prescriptionRepo.findById(presprictionId);
        Medicine m = medicineRepo.findById(p.getMedicineId());

        m.setStockQuantity(m.getStockQuantity()-p.getQuantity());
        medicineRepo.save(m);

        p.setDispensed(true);
        prescriptionRepo.save(p);
        if(m.isLowStock()){
            notifyLowStock(m);
        }
    }

    public void rejectPrescription(String prescriptionId) {
        Prescription p = prescriptionRepo.findById(prescriptionId);
        if (p == null) {
            throw new IllegalArgumentException("Prescription not found: " + prescriptionId);
        }
        if (p.isDispensed()) {
            throw new IllegalStateException("Cannot reject an already dispensed prescription");
        }
        prescriptionRepo.deleteById(prescriptionId);
    }

    public void addPrescription(Prescription prescription) {
        prescriptionRepo.save(prescription);
    }

    public Medicine findMedicineById(String id) {
        return medicineRepo.findById(id);
    }

    public List<Medicine> getAllMedicines() {
        return medicineRepo.findAll();
    }

    public List<Medicine> getLowStockMedicines() {
        List<Medicine> low = new ArrayList<>();
        for (Medicine m : medicineRepo.findAll()) {
            if (m.isLowStock()) {
                low.add(m);
            }
        }
        return low;
    }

    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepo.findAll();
    }

    public List<Prescription> getPendingPrescriptions() {
        List<Prescription> pending = new ArrayList<>();
        for (Prescription p : prescriptionRepo.findAll()) {
            if (!p.isDispensed()) {
                pending.add(p);
            }
        }
        return pending;
    }


}
