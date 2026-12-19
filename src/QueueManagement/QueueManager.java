package QueueManagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/** Check-in, token allocation, priority ordering and call-next operations (requirement 4.4). */
public final class QueueManager {
    private final Path file; private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final List<QueueTicket> tickets = new ArrayList<>(); private final ReentrantLock lock = new ReentrantLock();
    private long nextToken = 1;
    public QueueManager(Path file) { if (file == null) throw new IllegalArgumentException("Queue data file is required"); this.file = file; }

    /** Checks in a booked appointment. Priority 0 is normal; 1-5 are increasing priority levels. */
    public QueueTicket checkIn(String doctorId, String appointmentId, String patientId, String patientName, int priority) throws IOException {
        lock.lock(); try {
            String doc = required(doctorId, "Doctor ID"), apt = required(appointmentId, "Appointment ID");
            String pid = required(patientId, "Patient ID"), name = required(patientName, "Patient name");
            if (priority < 0 || priority > 5) throw new IllegalArgumentException("Priority must be between 0 and 5");
            if (tickets.stream().anyMatch(t -> t.getAppointmentId().equals(apt) && t.getStatus() != QueueStatus.CANCELLED)) throw new IllegalStateException("Appointment has already been checked in");
            String token = String.format("Q%03d", nextToken++);
            QueueTicket ticket = new QueueTicket(token, doc, apt, pid, name, priority, LocalDateTime.now(), QueueStatus.WAITING, null);
            tickets.add(ticket); try { saveLocked(); } catch (IOException ex) { tickets.remove(ticket); nextToken--; throw ex; } return ticket;
        } finally { lock.unlock(); }
    }
    /** Selects highest priority first, then the earliest check-in. */
    public QueueTicket callNext(String doctorId) throws IOException {
        lock.lock(); try {
            QueueTicket next = tickets.stream().filter(t -> t.getDoctorId().equals(doctorId) && t.getStatus() == QueueStatus.WAITING)
                    .min(Comparator.comparingInt(QueueTicket::getPriority).reversed().thenComparing(QueueTicket::getCheckedInAt)).orElse(null);
            if (next == null) return null; next.setStatus(QueueStatus.CALLED); next.setCalledAt(LocalDateTime.now());
            try { saveLocked(); } catch (IOException ex) { next.setStatus(QueueStatus.WAITING); next.setCalledAt(null); throw ex; } return next;
        } finally { lock.unlock(); }
    }
    /** A no-response ticket is retained in history and no longer blocks calling the next patient. */
    public boolean markNoResponse(String token) throws IOException { return changeStatus(token, QueueStatus.CALLED, QueueStatus.NO_RESPONSE); }
    public boolean startConsultation(String token) throws IOException { return changeStatus(token, QueueStatus.CALLED, QueueStatus.IN_PROGRESS); }
    public boolean complete(String token) throws IOException { return changeStatus(token, QueueStatus.IN_PROGRESS, QueueStatus.COMPLETED); }
    public boolean cancel(String token) throws IOException {
        lock.lock(); try { QueueTicket t = find(token); if (t == null || t.getStatus() == QueueStatus.COMPLETED || t.getStatus() == QueueStatus.CANCELLED) return false;
            QueueStatus old = t.getStatus(); t.setStatus(QueueStatus.CANCELLED); try { saveLocked(); } catch (IOException ex) { t.setStatus(old); throw ex; } return true;
        } finally { lock.unlock(); }
    }
    private boolean changeStatus(String token, QueueStatus expected, QueueStatus target) throws IOException {
        lock.lock(); try { QueueTicket t = find(token); if (t == null || t.getStatus() != expected) return false;
            t.setStatus(target); try { saveLocked(); } catch (IOException ex) { t.setStatus(expected); throw ex; } return true;
        } finally { lock.unlock(); }
    }
    /** Active queue view for the GUI to refresh after each operation. */
    public List<QueueTicket> getQueue(String doctorId) {
        lock.lock(); try { return tickets.stream().filter(t -> t.getDoctorId().equals(doctorId))
                .filter(t -> t.getStatus() == QueueStatus.WAITING || t.getStatus() == QueueStatus.CALLED || t.getStatus() == QueueStatus.IN_PROGRESS)
                .sorted(Comparator.comparingInt(QueueTicket::getPriority).reversed().thenComparing(QueueTicket::getCheckedInAt)).toList();
        } finally { lock.unlock(); }
    }
    public List<QueueTicket> getAllTickets() { lock.lock(); try { return List.copyOf(tickets); } finally { lock.unlock(); } }
    public long countWaiting(String doctorId) { lock.lock(); try { return tickets.stream().filter(t -> t.getDoctorId().equals(doctorId) && t.getStatus() == QueueStatus.WAITING).count(); } finally { lock.unlock(); } }
    public void load() throws IOException {
        lock.lock(); try { tickets.clear(); nextToken = 1; if (!Files.exists(file)) return;
            JsonNode root = mapper.readTree(file.toFile()); nextToken = Math.max(1, root.path("nextToken").asLong(1)); JsonNode arr = root.path("tickets");
            if (!arr.isArray()) throw new IOException("Queue JSON must contain a tickets array");
            for (JsonNode n : arr) try { tickets.add(new QueueTicket(n.path("token").asText(), n.path("doctorId").asText(), n.path("appointmentId").asText(),
                    n.path("patientId").asText(), n.path("patientName").asText(), n.path("priority").asInt(), LocalDateTime.parse(n.path("checkedInAt").asText()),
                    QueueStatus.valueOf(n.path("status").asText()), n.hasNonNull("calledAt") ? LocalDateTime.parse(n.path("calledAt").asText()) : null)); }
            catch (RuntimeException ex) { throw new IOException("Invalid queue ticket record", ex); }
        } finally { lock.unlock(); }
    }
    public void save() throws IOException { lock.lock(); try { saveLocked(); } finally { lock.unlock(); } }
    private QueueTicket find(String token) { if (token == null) return null; return tickets.stream().filter(t -> t.getToken().equals(token)).findFirst().orElse(null); }
    private static String required(String value, String label) { if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " is required"); return value.trim(); }
    private void saveLocked() throws IOException {
        ObjectNode root = mapper.createObjectNode(); root.put("nextToken", nextToken); ArrayNode arr = root.putArray("tickets");
        for (QueueTicket t : tickets) { ObjectNode n = arr.addObject(); n.put("token", t.getToken()); n.put("doctorId", t.getDoctorId()); n.put("appointmentId", t.getAppointmentId());
            n.put("patientId", t.getPatientId()); n.put("patientName", t.getPatientName()); n.put("priority", t.getPriority()); n.put("checkedInAt", t.getCheckedInAt().toString()); n.put("status", t.getStatus().name());
            if (t.getCalledAt() == null) n.putNull("calledAt"); else n.put("calledAt", t.getCalledAt().toString()); }
        Path parent = file.toAbsolutePath().getParent(); if (parent != null) Files.createDirectories(parent); Path temp = Files.createTempFile(parent, "queue-", ".tmp");
        try { mapper.writeValue(temp.toFile(), root); try { Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE); } catch (java.nio.file.AtomicMoveNotSupportedException ex) { Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING); } }
        finally { Files.deleteIfExists(temp); }
    }
}
