
import java.util.*;
import java.time.*;

public class Module2Appointment {

    private final Module1Management management;

    // Shared appointment list
    private final List<Appointment> appointments = new ArrayList<>();

    // Appointment IDs start from 5001
    private int nextAppointmentId = 5001;

    public Module2Appointment(Module1Management management) {
        this.management = management;
    }

    // 1. Book an appointment
    public BookingResult bookAppointment(
        int patientId,
        int doctorId,
        LocalDate date,
        LocalTime time
    ) {

        // Find patient using Optional
        Optional<Patient> patient =
            management.searchPatientById(patientId);

        // Find doctor using Optional
        Optional<Doctor> doctor =
            management.getDoctorById(doctorId);

        // Validate patient
        if (patient.isEmpty()) {
            return new BookingResult.Failure(
                "Invalid Patient ID!"
            );
        }

        // Validate doctor
        if (doctor.isEmpty()) {
            return new BookingResult.Failure(
                "Invalid Doctor ID!"
            );
        }

        // Prevent duplicate booking
        boolean duplicate = appointments.stream()
            .anyMatch(a ->
                a.doctor().id() == doctorId
                && a.date().equals(date)
                && a.time().equals(time)
                && a.status() == Appointment.Status.BOOKED
            );

        if (duplicate) {
            return new BookingResult.Failure(
                "Doctor already has an appointment at this date and time!"
            );
        }

        // Automatically calculate fee
        double fee = doctor.get().fee();

        // Create appointment
        Appointment appointment = new Appointment(
            nextAppointmentId++,
            patient.get(),
            doctor.get(),
            date,
            time,
            fee,
            Appointment.Status.BOOKED
        );

        // Store appointment
        appointments.add(appointment);

        return new BookingResult.Success(appointment);
    }

    // 2. Search appointment by ID
    public Optional<Appointment> searchAppointmentById(int id) {

        return appointments.stream()
            .filter(a -> a.appointmentId() == id)
            .findFirst();
    }

    // 3. Display all appointments
    public void displayAllAppointments() {

        System.out.println("\n========== ALL APPOINTMENTS ==========");

        if (appointments.isEmpty()) {
            System.out.println("No appointments available!");
            return;
        }

        appointments.forEach(this::printAppointment);
    }

    // 4. Cancel appointment
    public boolean cancelAppointment(int id) {

        Optional<Appointment> result =
            searchAppointmentById(id);

        if (result.isEmpty()) {
            System.out.println("Appointment not found!");
            return false;
        }

        Appointment oldAppointment = result.get();

        if (oldAppointment.status() == Appointment.Status.CANCELLED) {
            System.out.println("Appointment already cancelled!");
            return false;
        }

        Appointment cancelled = oldAppointment.cancel();

        int index = appointments.indexOf(oldAppointment);

        appointments.set(index, cancelled);

        System.out.println("Appointment cancelled successfully!");

        return true;
    }

    // 5. Display today's appointments
    public void displayTodayAppointments() {

        LocalDate today = LocalDate.now();

        System.out.println("\n========== TODAY'S APPOINTMENTS ==========");

        List<Appointment> todayAppointments = appointments.stream()
            .filter(a -> a.date().equals(today))
            .toList();

        if (todayAppointments.isEmpty()) {
            System.out.println("No appointments scheduled for today!");
            return;
        }

        todayAppointments.forEach(this::printAppointment);
    }

    // Display a single appointment
    public void printAppointment(Appointment a) {

        // Switch expression
        String status = switch (a.status()) {
            case BOOKED -> "BOOKED";
            case CANCELLED -> "CANCELLED";
        };

        System.out.println("--------------------------------");
        System.out.println("Appointment ID : " + a.appointmentId());
        System.out.println("Patient Name   : " + a.patient().name());
        System.out.println("Doctor Name    : " + a.doctor().name());
        System.out.println("Date           : " + a.date());
        System.out.println("Time           : " + a.time());
        System.out.println("Fee            : Rs." + a.fee());
        System.out.println("Status         : " + status);
        System.out.println("--------------------------------");
    }

    // Provide appointments to Module 3
    public List<Appointment> getAppointments() {

        return appointments;
    }

}
