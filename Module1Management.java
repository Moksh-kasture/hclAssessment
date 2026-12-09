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

    // Function to format doctor details
    private final Function<Doctor, String> doctorInfo =
        d -> "ID: " + d.id()
           + " | Name: " + d.name()
           + " | Specialization: " + d.specialization()
           + " | Fee: Rs." + d.fee();

    // Consumer to print doctor details
    private final Consumer<Doctor> printDoctor =
        d -> System.out.println(doctorInfo.apply(d));

    // Supplier to provide all doctors
    private final Supplier<Collection<Doctor>> allDoctors =
        () -> doctors.values();

    // 1. Display all doctors
    public void displayAllDoctors() {

        System.out.println("\n========== ALL DOCTORS ==========");

        allDoctors.get().forEach(printDoctor);
    }

    // 2. Search doctor by specialization
    public void searchBySpecialization(String specialization) {

        Predicate<Doctor> filter =
            d -> d.specialization().equalsIgnoreCase(
                specialization.strip()
            );

        List<Doctor> result = doctors.values()
            .stream()
            .filter(filter)
            .toList();

        if (result.isEmpty()) {
            System.out.println("No doctor found!");
        } else {
            result.forEach(printDoctor);
        }
    }

    // 3. Search patient by ID
    public Optional<Patient> searchPatientById(int id) {

        return patients.stream()
            .filter(p -> p.id() == id)
            .findFirst();
    }

    // 4. Filter doctors with fee above 600
    public void filterDoctorsByFee() {

        System.out.println("\nDoctors with fees above Rs.600:");

        doctors.values()
            .stream()
            .filter(d -> d.fee() > 600)
            .forEach(printDoctor);
    }

    // 5. Sort doctors by consultation fee
    public void sortDoctorsByFee() {

        System.out.println("\nDoctors sorted by consultation fee:");

        doctors.values()
            .stream()
            .sorted(Comparator.comparingDouble(Doctor::fee))
            .forEach(printDoctor);
    }

    // Get doctor by ID
    public Optional<Doctor> getDoctorById(int id) {

        return Optional.ofNullable(doctors.get(id));
    }

}
