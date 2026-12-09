import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
    int appointmentId,
    Patient patient,
    Doctor doctor,
    LocalDate date,
    LocalTime time,
    double fee,
    Status status
) {

    public enum Status {
        BOOKED,
        CANCELLED
    }

    public Appointment cancel() {
        return new Appointment(
            appointmentId,
            patient,
            doctor,
            date,
            time,
            fee,
            Status.CANCELLED
        );
    }
}