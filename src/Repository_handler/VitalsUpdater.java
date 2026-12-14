package Repository_handler;
import PatientHistory.*;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
public class VitalsUpdater {
    private final Map<String, History> records;

    public VitalsUpdater(Map<String, History> records) {
        this.records = Objects.requireNonNull(records, "records must not be null");
    }

    private boolean updateVital(String patientId, Consumer<Vitals> updater) {
        if (patientId == null) {
            return false;
        }
        History history = records.get(patientId);
        if (history == null || history.getVitals() == null) {
            return false;
        }
        updater.accept(history.getVitals());
        return true;
    }

    public boolean updateHeartRate(String patientId, Integer heartRate) {
        if (heartRate == null) {
            return false;
        }
        return updateVital(patientId, vitals -> vitals.setHeartRate(heartRate));
    }

    public boolean updateTemperature(String patientId, Float temperature) {
        if (temperature == null) {
            return false;
        }
        return updateVital(patientId, vitals -> vitals.setTemperature(temperature));
    }

    public boolean updateOxygenPercentage(String patientId, Float oxygenPercentage) {
        if (oxygenPercentage == null) {
            return false;
        }
        return updateVital(patientId, vitals -> vitals.setOxygenPercentage(oxygenPercentage));
    }

    public boolean updateBloodPressure(String patientId, String bloodPressure) {
        if (bloodPressure == null || bloodPressure.isBlank()) {
            return false;
        }
        return updateVital(patientId, vitals -> vitals.setBloodPressure(bloodPressure.trim()));
    }
}