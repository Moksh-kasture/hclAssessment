import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

import javax.print.Doc;

class Doctor{
    int id,fee;
    String name , specialization;
    public Doctor(int id,String name, int fee, String specialization) {
        this.id = id;
        this.fee = fee;
        this.name = name;
        this.specialization = specialization;
    }
}
class Patient{
    int id;
    String name;
    public Patient(int id, String name) {
        this.id = id;
        this.name = name;
    }
}
public class DoctorAndPatientManagement{
    private static void DisplayAll(List<Doctor> list){

        Consumer<Doctor>DisplayDoctor = System.out::println;

        list.forEach(DisplayDoctor);
    }
    private static void SearchDoctorBySpecialization(List<Doctor> list , String specialization){
        list.stream()
        .filter(x -> x.specialization == specialization)
        .forEach(System.out::println);
    }
    private static void SearchDoctorByConsultationFee(List<Doctor> list , int fee){
        list.stream()
        .filter(x -> x.fee > fee)
        .forEach(System.out::println);
    }
    private static void SearchByPatientID(int id){

    }
    public static void main(String[] args) {
        List<Doctor> Doctors = List.of(
            new Doctor(101, "Dr. Amit", 800 , "Cardiologist"),
            new Doctor(102, "Dr. Priya", 600 , "Dermatologist"),
            new Doctor(103, "Dr. Rahul", 1000 , "Neurologist"),
            new Doctor(104, "Dr. Neha", 500 , "Dentist"),
            new Doctor(105, "Dr. Karan", 700 , "Orthopedic")
        );
        List<Patient> Patients = List.of(
            new Patient(101, "Moksh"),
            new Patient(102, "Mradul"),
            new Patient(103, "Pallavi"),
            new Patient(104, "Swejal"),
            new Patient(105, "Mohit")
        );

        DisplayAll(Doctors);
        SearchDoctorBySpecialization(Doctors,"Neurologist");
        SearchDoctorByConsultationFee(Doctors,600);
        SearchByPatientID(103);
        Doctors.stream()
        .sorted(Comparator.comparing(x -> x.fee))
        .forEach(System.out::println);
    }
}