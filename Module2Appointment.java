import java.util.*;
import java.time.*;

public class Module2Appointment {

    private final Module1Management management;
    private final List<Appointment> appointments = new ArrayList<>();
    private int nextAppointmentId = 5001;

    public Module2Appointment(Module1Management management) {
        this.management = management;
    }

    public BookingResult bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time) {

        Optional<Patient> patient = management.searchPatientById(patientId);
        Optional<Doctor> doctor = management.getDoctorById(doctorId);

        if (patient.isEmpty()) {
            return new BookingResult.Failure("Invalid Patient ID!");
        }

        if (doctor.isEmpty()) {
            return new BookingResult.Failure("Invalid Doctor ID!");
        }

        boolean duplicate = appointments.stream()
            .anyMatch(a -> a.doctor().id() == doctorId
                && a.date().equals(date)
                && a.time().equals(time)
                && a.status() == Appointment.Status.BOOKED);

        if (duplicate) {
            return new BookingResult.Failure("Doctor already has an appointment at this date and time!");
        }

        Appointment appointment = new Appointment(
            nextAppointmentId++,
            patient.get(),
            doctor.get(),
            date,
            time,
            doctor.get().fee(),
            Appointment.Status.BOOKED
        );

        appointments.add(appointment);

        return new BookingResult.Success(appointment);
    }

    public Optional<Appointment> searchAppointmentById(int id) {
        return appointments.stream()
            .filter(a -> a.appointmentId() == id)
            .findFirst();
    }

    public void displayAllAppointments() {
        System.out.println("All Appointments:");

        if (appointments.isEmpty()) {
            System.out.println("No appointments available!");
            return;
        }

        appointments.forEach(this::printAppointment);
    }

    public boolean cancelAppointment(int id) {

        Optional<Appointment> result = searchAppointmentById(id);

        if (result.isEmpty()) {
            System.out.println("Appointment not found!");
            return false;
        }

        Appointment appointment = result.get();

        if (appointment.status() == Appointment.Status.CANCELLED) {
            System.out.println("Appointment already cancelled!");
            return false;
        }

        int index = appointments.indexOf(appointment);
        appointments.set(index, appointment.cancel());

        System.out.println("Appointment cancelled successfully!");
        return true;
    }

    public void displayTodayAppointments() {

        LocalDate today = LocalDate.now();

        System.out.println("Today's Appointments:");

        List<Appointment> todayAppointments = appointments.stream()
            .filter(a -> a.date().equals(today))
            .toList();

        if (todayAppointments.isEmpty()) {
            System.out.println("No appointments scheduled for today!");
            return;
        }

        todayAppointments.forEach(this::printAppointment);
    }

    public void printAppointment(Appointment a) {

        String status = switch (a.status()) {
            case BOOKED -> "BOOKED";
            case CANCELLED -> "CANCELLED";
        };

        System.out.println("Appointment ID: " + a.appointmentId());
        System.out.println("Patient Name: " + a.patient().name());
        System.out.println("Doctor Name: " + a.doctor().name());
        System.out.println("Date: " + a.date());
        System.out.println("Time: " + a.time());
        System.out.println("Fee: Rs." + a.fee());
        System.out.println("Status: " + status);
        System.out.println();
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}