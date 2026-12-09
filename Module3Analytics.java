
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

public class Module3Analytics {

    private final List<Appointment> appointments;

    public Module3Analytics(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    // Store appointment statistics
    private record Statistics(
        long total,
        long booked,
        long cancelled,
        Map<String, Long> doctorWise
    ) {}

    // Calculate statistics using Stream API
    private Statistics calculateStatistics() {

        long total = appointments.size();

        long booked = appointments.stream()
            .filter(a -> a.status() == Appointment.Status.BOOKED)
            .count();

        long cancelled = appointments.stream()
            .filter(a -> a.status() == Appointment.Status.CANCELLED)
            .count();

        // Group appointments by doctor
        Map<String, Long> doctorWise = appointments.stream()
            .collect(Collectors.groupingBy(
                a -> a.doctor().name(),
                TreeMap::new,
                Collectors.counting()
            ));

        return new Statistics(
            total,
            booked,
            cancelled,
            doctorWise
        );
    }

    // Calculate revenue from booked appointments only
    private double calculateRevenue() {

        return appointments.stream()
            .filter(a -> a.status() == Appointment.Status.BOOKED)
            .mapToDouble(Appointment::fee)
            .sum();
    }

    // Find doctor with maximum appointments
    private void displayTopDoctor(Map<String, Long> doctorWise) {

        Optional<Map.Entry<String, Long>> topDoctor =
            doctorWise.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());

        if (topDoctor.isPresent()) {

            var doctor = topDoctor.get();

            System.out.println(
                "Doctor with highest appointments: "
                + doctor.getKey()
                + " (" + doctor.getValue() + ")"
            );

        } else {
            System.out.println("No appointments available.");
        }
    }

    // 1. Generate normal hospital report
    public void generateReport() {

        Statistics stats = calculateStatistics();

        double revenue = calculateRevenue();

        String report = formatReport(stats, revenue);

        System.out.println(report);
    }

    // Format report using Java Text Blocks
    private String formatReport(
        Statistics stats,
        double revenue
    ) {

        StringBuilder sb = new StringBuilder();

        sb.append("""
            
            ========== HOSPITAL REPORT ==========
            """);

        sb.append("Total Appointments : ")
            .append(stats.total()).append("\n");

        sb.append("Booked Appointments : ")
            .append(stats.booked()).append("\n");

        sb.append("Cancelled Appointments : ")
            .append(stats.cancelled()).append("\n");

        sb.append("Total Revenue : Rs.")
            .append(revenue).append("\n");

        sb.append("\nDoctor Wise Appointments:\n");

        stats.doctorWise().forEach((doctor, count) -> {
            sb.append(doctor)
                .append(" : ")
                .append(count)
                .append("\n");
        });

        sb.append("\n");

        return sb.toString();
    }

    // 2. Generate asynchronous hospital report
    public CompletableFuture<Void> generateAsyncReport() {

        ExecutorService executor =
            Executors.newFixedThreadPool(3);

        // First asynchronous task: Calculate statistics
        Callable<Statistics> statisticsTask =
            () -> calculateStatistics();

        // Second asynchronous task: Calculate revenue
        Callable<Double> revenueTask =
            () -> calculateRevenue();

        // Submit both tasks
        Future<Statistics> statisticsFuture =
            executor.submit(statisticsTask);

        Future<Double> revenueFuture =
            executor.submit(revenueTask);

        System.out.println("\nGenerating Async Report...");

        // Combine results asynchronously
        return CompletableFuture
            .supplyAsync(() -> {

                try {

                    Statistics stats = statisticsFuture.get();

                    Double revenue = revenueFuture.get();

                    return formatReport(stats, revenue);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    throw new CompletionException(e);

                } catch (ExecutionException e) {

                    throw new CompletionException(e);
                }

            }, executor)

            // thenApply transforms the report
            .thenApply(report -> {

                return """
                    ========== ASYNC HOSPITAL REPORT ==========
                    """ + report
                    + "Report Generated Successfully!\n";

            })

            // thenAccept consumes and displays the report
            .thenAccept(System.out::println)

            // Close executor after completion
            .whenComplete((result, error) -> {

                executor.shutdown();

                if (error != null) {
                    System.out.println(
                        "Error generating report: " + error.getMessage()
                    );
                }
            });
    }
}