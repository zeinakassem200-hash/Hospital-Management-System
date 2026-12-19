package Pharmacy;

import java.time.LocalDateTime;
import java.util.UUID;

public class Prescription {
    private final String id;
    private final String patientId;
    private final String medicineId;
    private final String dosage;
    private final String frequency;
    private final String instructions;
    private final int quantity;
    private final LocalDateTime createdAt;
    private String status;
    private int fulfilledQuantity;
    private String rejectionReason = "";

    public Prescription(String patientId, String medicineId, String dosage,
                        String frequency, int quantity, String instructions) {
        this(UUID.randomUUID().toString(), patientId, medicineId, dosage,
             frequency, quantity, instructions, LocalDateTime.now(), "PENDING");
    }

    Prescription(String id, String patientId, String medicineId, String dosage,
                 String frequency, int quantity, String instructions,
                 LocalDateTime createdAt, String status) {
        if (id == null || id.isBlank() || patientId == null || patientId.isBlank()
                || medicineId == null || medicineId.isBlank()) {
            throw new IllegalArgumentException("Prescription ID, patient, and medicine are required");
        }
        if (dosage == null || dosage.isBlank() || frequency == null || frequency.isBlank()
                || quantity <= 0) {
            throw new IllegalArgumentException("Enter dosage, frequency, and a positive quantity");
        }
        if (createdAt == null || status == null || status.isBlank()) {
            throw new IllegalArgumentException("Prescription date and status are required");
        }

        this.id = id;
        this.patientId = patientId.trim();
        this.medicineId = medicineId.trim();
        this.dosage = dosage.trim();
        this.frequency = frequency.trim();
        this.quantity = quantity;
        this.instructions = instructions == null ? "" : instructions.trim();
        this.createdAt = createdAt;
        this.status = status;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getMedicineId() { return medicineId; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public int getQuantity() { return quantity; }
    public String getInstructions() { return instructions; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public int getFulfilledQuantity() { return fulfilledQuantity; }
    public String getRejectionReason() { return rejectionReason; }
    public int getRemainingQuantity() { return quantity - fulfilledQuantity; }

    public void addFulfilledQuantity(int amount) {
        if (!"PENDING".equals(status) && !"PARTIALLY_FULFILLED".equals(status)) throw new IllegalStateException("Prescription is not open");
        if (amount <= 0 || amount > getRemainingQuantity()) throw new IllegalArgumentException("Enter a valid quantity");
        fulfilledQuantity += amount;
        status = fulfilledQuantity == quantity ? "DISPENSED" : "PARTIALLY_FULFILLED";
    }

    public void markDispensed() {
        if (!"PENDING".equals(status)) {
            throw new IllegalStateException("Only pending prescriptions can be dispensed");
        }
        status = "DISPENSED";
    }

    public void reject(String reason) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Rejection reason is required");
        if (!"PENDING".equals(status) && !"PARTIALLY_FULFILLED".equals(status)) throw new IllegalStateException("Only open prescriptions can be rejected");
        rejectionReason = reason.trim();
        status = "REJECTED";
    }

    public void reject() {
        if (!"PENDING".equals(status)) {
            throw new IllegalStateException("Only pending prescriptions can be rejected");
        }
        status = "REJECTED";
    }

    // Used by PharmacyService to restore the previous status if saving fails.
    void restoreFulfillment(int quantity, String oldStatus, String reason) {
        fulfilledQuantity = quantity; status = oldStatus; rejectionReason = reason;
    }

    void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }
        this.status = status;
    }
}
