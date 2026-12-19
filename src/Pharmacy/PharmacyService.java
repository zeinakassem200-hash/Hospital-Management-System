package Pharmacy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PharmacyService {
    private final PharmacyRepository repository;
    private final List<Medicine> medicines;
    private final List<Prescription> prescriptions = new ArrayList<>();

    public PharmacyService(Path dataDirectory) throws IOException {
        repository = new PharmacyRepository(dataDirectory);
        medicines = new ArrayList<>(repository.loadMedicines());

        for (String[] row : repository.loadPrescriptionRows()) {
            if (row.length >= 9) {
                prescriptions.add(new Prescription(
                    PharmacyRepository.dec(row[0]),
                    PharmacyRepository.dec(row[1]),
                    PharmacyRepository.dec(row[2]),
                    PharmacyRepository.dec(row[3]),
                    PharmacyRepository.dec(row[4]),
                    Integer.parseInt(row[5]),
                    PharmacyRepository.dec(row[6]),
                    java.time.LocalDateTime.parse(row[8]),
                    row[7]
                ));
                Prescription loaded = prescriptions.get(prescriptions.size() - 1);
                if (row.length >= 11) {
                    loaded.restoreFulfillment(Integer.parseInt(row[9]), row[7], PharmacyRepository.dec(row[10]));
                }
            }
        }
    }

    public synchronized List<Medicine> getMedicines() {
        return List.copyOf(medicines);
    }

    public synchronized List<Prescription> getPrescriptions() {
        return List.copyOf(prescriptions);
    }

    public synchronized Medicine addMedicine(String name, String category,
            int stock, int reorder, double price, java.time.LocalDate expiry)
            throws IOException {
        if (medicines.stream().anyMatch(m ->
                m.getName().equalsIgnoreCase(name == null ? "" : name.trim()))) {
            throw new IllegalArgumentException("Medicine already exists");
        }

        Medicine medicine = new Medicine(name, category, stock, reorder, price, expiry);
        medicines.add(medicine);
        try {
            saveMedicines();
        } catch (IOException ex) {
            medicines.remove(medicine);
            throw ex;
        }
        return medicine;
    }

    public synchronized void addStock(String id, int quantity) throws IOException {
        Medicine medicine = findMedicine(id);
        if (medicine == null) throw new IllegalArgumentException("Medicine not found");

        int oldStock = medicine.getStock();
        medicine.addStock(quantity);
        try {
            saveMedicines();
        } catch (IOException ex) {
            medicine.restoreStock(oldStock);
            throw ex;
        }
    }

    public synchronized void dispense(String id, int quantity) throws IOException {
        Medicine medicine = findMedicine(id);
        if (medicine == null) throw new IllegalArgumentException("Medicine not found");

        int oldStock = medicine.getStock();
        medicine.dispense(quantity);
        try {
            saveMedicines();
        } catch (IOException ex) {
            medicine.restoreStock(oldStock);
            throw ex;
        }
    }

    public synchronized Prescription createPrescription(String patientId,
            String medicineId, String dosage, String frequency,
            int quantity, String instructions) throws IOException {
        if (findMedicine(medicineId) == null) {
            throw new IllegalArgumentException("Medicine not found");
        }

        Prescription prescription = new Prescription(
            patientId, medicineId, dosage, frequency, quantity, instructions
        );
        prescriptions.add(prescription);
        try {
            savePrescriptions();
        } catch (IOException ex) {
            prescriptions.remove(prescription);
            throw ex;
        }
        return prescription;
    }

    public synchronized void dispensePrescription(String prescriptionId) throws IOException {
        Prescription p = findPrescription(prescriptionId);
        dispensePrescriptionQuantity(prescriptionId, p.getRemainingQuantity());
    }

    public synchronized void dispensePrescriptionQuantity(String prescriptionId, int quantity) throws IOException {
        Prescription prescription = findPrescription(prescriptionId);
        if (!"PENDING".equals(prescription.getStatus()) && !"PARTIALLY_FULFILLED".equals(prescription.getStatus()))
            throw new IllegalStateException("Prescription is not open");
        Medicine medicine = findMedicine(prescription.getMedicineId());
        if (medicine == null) throw new IllegalStateException("Medicine not found");
        int oldStock = medicine.getStock();
        int oldFulfilled = prescription.getFulfilledQuantity();
        String oldStatus = prescription.getStatus();
        String oldReason = prescription.getRejectionReason();
        medicine.dispense(quantity);
        prescription.addFulfilledQuantity(quantity);
        try { saveMedicines(); savePrescriptions(); }
        catch (IOException ex) {
            medicine.restoreStock(oldStock);
            prescription.restoreFulfillment(oldFulfilled, oldStatus, oldReason);
            throw ex;
        }
    }

    public synchronized void rejectPrescription(String prescriptionId, String reason) throws IOException {
        Prescription p = findPrescription(prescriptionId);
        String oldStatus = p.getStatus();
        String oldReason = p.getRejectionReason();
        p.reject(reason);
        try { savePrescriptions(); }
        catch (IOException ex) { p.restoreFulfillment(p.getFulfilledQuantity(), oldStatus, oldReason); throw ex; }
    }

    private Prescription findPrescription(String id) {
        return prescriptions.stream().filter(p -> p.getId().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Prescription not found"));
    }

    private Medicine findMedicine(String id) {
        if (id == null) return null;
        return medicines.stream()
            .filter(m -> m.getId().equals(id))
            .findFirst()
            .orElse(null);
    }

    private void saveMedicines() throws IOException {
        repository.saveMedicines(medicines);
    }

    private void savePrescriptions() throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (Prescription p : prescriptions) {
            rows.add(new String[] {
                PharmacyRepository.enc(p.getId()),
                PharmacyRepository.enc(p.getPatientId()),
                PharmacyRepository.enc(p.getMedicineId()),
                PharmacyRepository.enc(p.getDosage()),
                PharmacyRepository.enc(p.getFrequency()),
                String.valueOf(p.getQuantity()),
                PharmacyRepository.enc(p.getInstructions()),
                p.getStatus(),
                p.getCreatedAt().toString(),
                String.valueOf(p.getFulfilledQuantity()),
                PharmacyRepository.enc(p.getRejectionReason())
            });
        }
        repository.savePrescriptionRows(rows);
    }
}
