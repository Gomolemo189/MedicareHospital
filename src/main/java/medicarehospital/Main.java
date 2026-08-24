/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package medicarehospital;

/**
 *
 * @author Gomolemo
 */
import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static Hospital hospital = new Hospital();

    public static void main(String[] args) {

        int choice;

        do {

            displayMenu();

            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    registerPatient();
                    break;

                case 2:
                    searchPatient();
                    break;

                case 3:
                    updatePatient();
                    break;

                case 4:
                    deletePatient();
                    break;

                case 5:
                    hospital.displayAllPatients();
                    break;

                case 6:
                    allocateBed();
                    break;

                case 7:
                    releaseBed();
                    break;

                case 8:
                    hospital.displayWardLayout();
                    break;

                case 9:
                    hospital.displayAvailableBeds();
                    break;

                case 10:
                    hospital.displayOccupiedBeds();
                    break;

                case 11:
                    hospital.displayReports();
                    break;

                case 12:
                    hospital.displayPatientsBySurname();
                    break;

                case 13:
                    hospital.displayPatientsByPatientId();
                    break;

                case 0:
                    System.out.println();
                    System.out.println(
                            "Thank you for using Medicare Hospital System."
                    );
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Please try again."
                    );
            }

        } while (choice != 0);
    }

    // =========================================
    // MENU
    // =========================================

    private static void displayMenu() {

        System.out.println();
        System.out.println("==========================================");
        System.out.println("       MEDICARE HOSPITAL SYSTEM");
        System.out.println("==========================================");

        System.out.println("PATIENT MANAGEMENT");
        System.out.println("1. Register Patient");
        System.out.println("2. Search Patient");
        System.out.println("3. Update Patient");
        System.out.println("4. Delete Patient");
        System.out.println("5. Display All Patients");

        System.out.println();
        System.out.println("BED MANAGEMENT");
        System.out.println("6. Allocate Bed");
        System.out.println("7. Release Bed");
        System.out.println("8. Display Ward Layout");
        System.out.println("9. Display Available Beds");
        System.out.println("10. Display Occupied Beds");

        System.out.println();
        System.out.println("REPORTS");
        System.out.println("11. Display Hospital Report");
        System.out.println("12. Sort Patients by Surname");
        System.out.println("13. Sort Patients by Patient ID");

        System.out.println();
        System.out.println("0. Exit");

        System.out.println("==========================================");
    }

    // =========================================
    // REGISTER PATIENT
    // =========================================

    private static void registerPatient() {

        System.out.println();
        System.out.println("========== REGISTER PATIENT ==========");

        String patientId =
                readString("Enter Patient ID: ");

        // Check duplicate ID
        if (hospital.searchPatient(patientId) != null) {

            System.out.println(
                    "Error: Patient ID already exists."
            );

            return;
        }

        String firstName =
                readString("Enter First Name: ");

        String lastName =
                readString("Enter Last Name: ");

        int age =
                readInt("Enter Age: ");

        String gender =
                readString("Enter Gender: ");

        String condition =
                readString("Enter Medical Condition: ");

        PatientCategory category =
                readCategory();

        Patient patient;

        // Create Inpatient object if category is INPATIENT
        if (category == PatientCategory.INPATIENT) {

            patient = new Inpatient(
                    patientId,
                    firstName,
                    lastName,
                    age,
                    gender,
                    condition,
                    category,
                    "",
                    ""
            );

        } else {

            // Outpatient and Emergency use Patient class
            patient = new Patient(
                    patientId,
                    firstName,
                    lastName,
                    age,
                    gender,
                    condition,
                    category
            );
        }

        // Register patient
        if (hospital.registerPatient(patient)) {

            System.out.println();
            System.out.println(
                    "Patient successfully registered."
            );

            // Automatically give an inpatient
            // the first available bed
            if (category == PatientCategory.INPATIENT) {

                if (hospital.allocateAvailableBed(patientId)) {

                    Inpatient inpatient =
                            (Inpatient) patient;

                    System.out.println(
                            "Bed allocated: "
                            + inpatient.getBedNumber()
                    );

                } else {

                    System.out.println(
                            "WARNING: No beds are available."
                    );
                }
            }

        } else {

            System.out.println(
                    "Patient registration failed."
            );
        }
    }

    // =========================================
    // SEARCH PATIENT
    // =========================================

    private static void searchPatient() {

        System.out.println();
        System.out.println("========== SEARCH PATIENT ==========");

        String patientId =
                readString("Enter Patient ID: ");

        Patient patient =
                hospital.searchPatient(patientId);

        if (patient != null) {

            System.out.println();
            System.out.println("Patient found:");
            System.out.println("--------------------------------");

            patient.displayDetails();

        } else {

            System.out.println(
                    "Patient not found."
            );
        }
    }

    // =========================================
    // UPDATE PATIENT
    // =========================================

    private static void updatePatient() {

        System.out.println();
        System.out.println("========== UPDATE PATIENT ==========");

        String patientId =
                readString("Enter Patient ID: ");

        Patient patient =
                hospital.searchPatient(patientId);

        if (patient == null) {

            System.out.println(
                    "Patient not found."
            );

            return;
        }

        String firstName =
                readString("Enter First Name: ");

        String lastName =
                readString("Enter Last Name: ");

        int age =
                readInt("Enter Age: ");

        String gender =
                readString("Enter Gender: ");

        String condition =
                readString("Enter Medical Condition: ");

        PatientCategory category =
                readCategory();

        boolean updated =
                hospital.updatePatient(
                        patientId,
                        firstName,
                        lastName,
                        age,
                        gender,
                        condition,
                        category
                );

        if (updated) {

            System.out.println(
                    "Patient updated successfully."
            );

        } else {

            System.out.println(
                    "Patient update failed."
            );
        }
    }

    // =========================================
    // DELETE PATIENT
    // =========================================

    private static void deletePatient() {

        System.out.println();
        System.out.println("========== DELETE PATIENT ==========");

        String patientId =
                readString("Enter Patient ID: ");

        boolean deleted =
                hospital.deletePatient(patientId);

        if (deleted) {

            System.out.println(
                    "Patient deleted successfully."
            );

        } else {

            System.out.println(
                    "Patient not found."
            );
        }
    }

    // =========================================
    // ALLOCATE BED
    // =========================================

    private static void allocateBed() {

        System.out.println();
        System.out.println("========== ALLOCATE BED ==========");

        String patientId =
                readString("Enter Patient ID: ");

        Patient patient =
                hospital.searchPatient(patientId);

        if (patient == null) {

            System.out.println(
                    "Patient not found."
            );

            return;
        }

        // Check that patient is an inpatient
        if (!(patient instanceof Inpatient)) {

            System.out.println(
                    "Only inpatient patients can have a bed."
            );

            return;
        }

        Inpatient inpatient =
                (Inpatient) patient;

        // Check if patient already has a bed
        if (inpatient.getBedNumber() != null
                && !inpatient.getBedNumber().isEmpty()) {

            System.out.println(
                    "Patient already has bed "
                    + inpatient.getBedNumber()
            );

            return;
        }

        hospital.displayAvailableBeds();

        String bedNumber =
                readString("Enter Bed Number: ");

        if (hospital.allocateBed(
                patientId,
                bedNumber)) {

            System.out.println(
                    "Bed " + bedNumber
                    + " allocated successfully."
            );

        } else {

            System.out.println(
                    "Bed allocation failed."
            );
        }
    }

    // =========================================
    // RELEASE BED
    // =========================================

    private static void releaseBed() {

        System.out.println();
        System.out.println("========== RELEASE BED ==========");

        String bedNumber =
                readString("Enter Bed Number: ");

        if (hospital.releaseBed(bedNumber)) {

            System.out.println(
                    "Bed " + bedNumber
                    + " released successfully."
            );

        } else {

            System.out.println(
                    "Could not release the bed."
            );
        }
    }

    // =========================================
    // PATIENT CATEGORY
    // =========================================

    private static PatientCategory readCategory() {

        while (true) {

            System.out.println();
            System.out.println("Patient Category");
            System.out.println("1. Inpatient");
            System.out.println("2. Outpatient");
            System.out.println("3. Emergency");

            int choice =
                    readInt("Enter category: ");

            switch (choice) {

                case 1:
                    return PatientCategory.INPATIENT;

                case 2:
                    return PatientCategory.OUTPATIENT;

                case 3:
                    return PatientCategory.EMERGENCY;

                default:
                    System.out.println(
                            "Invalid category. Try again."
                    );
            }
        }
    }

    // =========================================
    // READ STRING
    // =========================================

    private static String readString(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    // =========================================
    // READ INTEGER
    // =========================================

    private static int readInt(String message) {

        while (true) {

            try {

                System.out.print(message);

                return Integer.parseInt(
                        scanner.nextLine().trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }
}
