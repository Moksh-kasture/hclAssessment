import java.util.*;
import java.util.function.*;

public class Module1Management {

    private final Map<Integer, Doctor> doctors = Map.of(
        101, new Doctor(101, "Dr. Amit", "Cardiologist", 800),
        102, new Doctor(102, "Dr. Priya", "Dermatologist", 600),
        103, new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
        104, new Doctor(104, "Dr. Neha", "Dentist", 500),
        105, new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    private final List<Patient> patients = List.of(
        new Patient(201, "Rahul", 25, "Male"),
        new Patient(202, "Priya", 30, "Female"),
        new Patient(203, "Amit", 40, "Male"),
        new Patient(204, "Neha", 28, "Female"),
        new Patient(205, "Karan", 35, "Male")
    );

    private Function<Doctor, String> doctorInfo = d ->
        "ID: " + d.id() + " | Name: " + d.name() +
        " | Specialization: " + d.specialization() +
        " | Fee: Rs." + d.fee();

    private Consumer<Doctor> printDoctor = d ->
        System.out.println(doctorInfo.apply(d));

    private Supplier<Collection<Doctor>> allDoctors = () ->
        doctors.values();

    public void displayAllDoctors() {
        System.out.println("All Doctors:");
        allDoctors.get().forEach(printDoctor);
    }

    public void searchBySpecialization(String specialization) {
        List<Doctor> result = doctors.values().stream()
            .filter(d -> d.specialization().equalsIgnoreCase(specialization.strip()))
            .toList();

        if (result.isEmpty()) {
            System.out.println("No doctor found!");
        } else {
            result.forEach(printDoctor);
        }
    }

    public Optional<Patient> searchPatientById(int id) {
        return patients.stream()
            .filter(p -> p.id() == id)
            .findFirst();
    }

    public void filterDoctorsByFee() {
        System.out.println("Doctors with fees above Rs.600:");

        doctors.values().stream()
            .filter(d -> d.fee() > 600)
            .forEach(printDoctor);
    }

    public void sortDoctorsByFee() {
        System.out.println("Doctors sorted by fee:");

        doctors.values().stream()
            .sorted(Comparator.comparingDouble(Doctor::fee))
            .forEach(printDoctor);
    }

    public Optional<Doctor> getDoctorById(int id) {
        return Optional.ofNullable(doctors.get(id));
    }
}