
import java.util.*;
import java.time.*;

public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        Module1Management m1 = new Module1Management();
        Module2Appointment m2 = new Module2Appointment(m1);
        Module3Analytics m3 = new Module3Analytics(m2.getAppointments());

        int choice;

        do {
            System.out.println("\n1. Display All Doctors");
            System.out.println("2. Search Doctor By Specialization");
            System.out.println("3. Search Patient By ID");
            System.out.println("4. Book Appointment");
            System.out.println("5. Display All Appointments");
            System.out.println("6. Search Appointment By ID");
            System.out.println("7. Cancel Appointment");
            System.out.println("8. Display Today's Appointments");
            System.out.println("9. Generate Hospital Report");
            System.out.println("10. Generate Async Report");
            System.out.println("11. Exit");

            System.out.print("Enter Your Choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {

                case 1 -> m1.displayAllDoctors();

                case 2 -> {
                    System.out.print("Enter Specialization: ");
                    String specialization = sc.nextLine().strip();
                    m1.searchBySpecialization(specialization);
                }

                case 3 -> {
                    System.out.print("Enter Patient ID: ");
                    int id = Integer.parseInt(sc.nextLine());

                    m1.searchPatientById(id).ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Patient not found!")
                    );
                }

                case 4 -> {
                    System.out.print("Enter Patient ID: ");
                    int patientId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Doctor ID: ");
                    int doctorId = Integer.parseInt(sc.nextLine());

                    try {
                        System.out.print("Enter Date (yyyy-MM-dd): ");
                        LocalDate date = LocalDate.parse(sc.nextLine().strip());

                        System.out.print("Enter Time (HH:mm): ");
                        LocalTime time = LocalTime.parse(sc.nextLine().strip());

                        BookingResult result = m2.bookAppointment(
                            patientId, doctorId, date, time
                        );

                        if (result instanceof BookingResult.Success success) {
                            System.out.println("Appointment booked successfully!");
                            m2.printAppointment(success.appointment());
                        } else if (result instanceof BookingResult.Failure failure) {
                            System.out.println(failure.message());
                        }

                    } catch (DateTimeException e) {
                        System.out.println("Invalid date or time!");
                    }
                }

                case 5 -> m2.displayAllAppointments();

                case 6 -> {
                    System.out.print("Enter Appointment ID: ");
                    int id = Integer.parseInt(sc.nextLine());

                    m2.searchAppointmentById(id).ifPresentOrElse(
                        m2::printAppointment,
                        () -> System.out.println("Appointment not found!")
                    );
                }

                case 7 -> {
                    System.out.print("Enter Appointment ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    m2.cancelAppointment(id);
                }

                case 8 -> m2.displayTodayAppointments();

                case 9 -> m3.generateReport();

                case 10 -> m3.generateAsyncReport().join();

                case 11 -> System.out.println("Exiting Hospital Management System!");

                default -> System.out.println("Invalid choice!");
            }

        } while (choice != 11);

        sc.close();
    }
}