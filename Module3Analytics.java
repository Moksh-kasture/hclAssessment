import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

public class Module3Analytics {

    private final List<Appointment> appointments;

    public Module3Analytics(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    private record Statistics(
        long total,
        long booked,
        long cancelled,
        Map<String, Long> doctorWise
    ) {}

    private Statistics calculateStatistics() {

        long total = appointments.size();

        long booked = appointments.stream()
            .filter(a -> a.status() == Appointment.Status.BOOKED)
            .count();

        long cancelled = appointments.stream()
            .filter(a -> a.status() == Appointment.Status.CANCELLED)
            .count();

        Map<String, Long> doctorWise = appointments.stream()
            .collect(Collectors.groupingBy(
                a -> a.doctor().name(),
                TreeMap::new,
                Collectors.counting()
            ));

        return new Statistics(total, booked, cancelled, doctorWise);
    }

    private double calculateRevenue() {
        return appointments.stream()
            .filter(a -> a.status() == Appointment.Status.BOOKED)
            .mapToDouble(Appointment::fee)
            .sum();
    }

    private void displayTopDoctor(Map<String, Long> doctorWise) {

        Optional<Map.Entry<String, Long>> topDoctor = doctorWise.entrySet()
            .stream()
            .max(Map.Entry.comparingByValue());

        if (topDoctor.isPresent()) {
            var doctor = topDoctor.get();

            System.out.println("Top Doctor: " + doctor.getKey());
            System.out.println("Appointments: " + doctor.getValue());
        } else {
            System.out.println("No appointments available.");
        }
    }

    public void generateReport() {

        Statistics stats = calculateStatistics();
        double revenue = calculateRevenue();

        System.out.println("Hospital Report");
        System.out.println("Total Appointments: " + stats.total());
        System.out.println("Booked Appointments: " + stats.booked());
        System.out.println("Cancelled Appointments: " + stats.cancelled());
        System.out.println("Total Revenue: Rs." + revenue);

        System.out.println("Doctor Wise Appointments:");

        stats.doctorWise().forEach((doctor, count) ->
            System.out.println(doctor + ": " + count)
        );

        displayTopDoctor(stats.doctorWise());
    }

    public CompletableFuture<Void> generateAsyncReport() {

        ExecutorService executor = Executors.newFixedThreadPool(3);

        Callable<Statistics> statisticsTask = () -> calculateStatistics();
        Callable<Double> revenueTask = () -> calculateRevenue();

        Future<Statistics> statisticsFuture = executor.submit(statisticsTask);
        Future<Double> revenueFuture = executor.submit(revenueTask);

        System.out.println("Generating Async Report...");

        return CompletableFuture.supplyAsync(() -> {

            try {
                Statistics stats = statisticsFuture.get();
                double revenue = revenueFuture.get();

                return "Hospital Report\n" +
                    "Total Appointments: " + stats.total() + "\n" +
                    "Booked Appointments: " + stats.booked() + "\n" +
                    "Cancelled Appointments: " + stats.cancelled() + "\n" +
                    "Total Revenue: Rs." + revenue + "\n" +
                    "Doctor Wise Appointments:\n" +
                    stats.doctorWise().entrySet().stream()
                        .map(e -> e.getKey() + ": " + e.getValue())
                        .collect(Collectors.joining("\n"));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CompletionException(e);

            } catch (ExecutionException e) {
                throw new CompletionException(e);
            }

        }, executor)

        .thenApply(report -> report + "\nAsync Report Generated Successfully!")

        .thenAccept(System.out::println)

        .whenComplete((result, error) -> {
            executor.shutdown();

            if (error != null) {
                System.out.println("Error: " + error.getMessage());
            }
        });
    }
}