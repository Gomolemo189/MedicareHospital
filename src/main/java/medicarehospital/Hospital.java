/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medicarehospital;

/**
 *
 * @author Gomolemo
 */

import java.util.ArrayList;
import java.util.Comparator;

public class Hospital {

    // List to store all registered patients
    private ArrayList<Patient> patients;

    // List to store the 20 hospital beds
    private ArrayList<Bed> beds;

    // Constructor
    public Hospital() {

        patients = new ArrayList<>();
        beds = new ArrayList<>();

        // Create 20 beds: B01 to B20
        for (int i = 1; i <= 20; i++) {

            String bedNumber = String.format("B%02d", i);

            beds.add(new Bed(bedNumber));
        }
    }

    // =========================================
    // REGISTER PATIENT
    // =========================================

    public boolean registerPatient(Patient patient) {

        // Do not allow empty patient
        if (patient == null) {
            return false;
        }

        // Do not allow duplicate Patient IDs
        if (searchPatient(patient.getPatientId()) != null) {
            return false;
        }

        patients.add(patient);

        return true;
    }

    // =========================================
    // SEARCH PATIENT
    // =========================================

    public Patient searchPatient(String patientId) {

        for (Patient patient : patients) {

            if (patient.getPatientId().equalsIgnoreCase(patientId)) {
                return patient;
            }
        }

        return null;
    }

    // =========================================
    // UPDATE PATIENT
    // =========================================

    public boolean updatePatient(
            String patientId,
            String firstName,
            String lastName,
            int age,
            String gender,
            String medicalCondition,
            PatientCategory category) {

        Patient patient = searchPatient(patientId);

        if (patient == null) {
            return false;
        }

        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setAge(age);
        patient.setGender(gender);
        patient.setMedicalCondition(medicalCondition);
        patient.setCategory(category);

        return true;
    }

    // =========================================
    // DELETE PATIENT
    // =========================================

    public boolean deletePatient(String patientId) {

        Patient patient = searchPatient(patientId);

        if (patient == null) {
            return false;
        }

        // If the patient is an inpatient,
        // release their bed before deleting them.
        if (patient instanceof Inpatient) {

            Inpatient inpatient = (Inpatient) patient;

            String bedNumber = inpatient.getBedNumber();

            if (bedNumber != null && !bedNumber.isEmpty()) {
                releaseBed(bedNumber);
            }
        }

        patients.remove(patient);

        return true;
    }

    // =========================================
    // GET NUMBER OF PATIENTS
    // =========================================

    public int getPatientCount() {

        return patients.size();
    }

    // =========================================
    // DISPLAY ALL PATIENTS
    // =========================================

    public void displayAllPatients() {

        if (patients.isEmpty()) {

            System.out.println("No patients registered.");

            return;
        }

        System.out.println();
        System.out.println("========== ALL PATIENTS ==========");

        for (Patient patient : patients) {

            System.out.println("----------------------------------");

            patient.displayDetails();
        }

        System.out.println("----------------------------------");
    }

    // =========================================
    // FIND BED
    // =========================================

    private Bed findBed(String bedNumber) {

        for (Bed bed : beds) {

            if (bed.getBedNumber().equalsIgnoreCase(bedNumber)) {
                return bed;
            }
        }

        return null;
    }

    // =========================================
    // ALLOCATE SPECIFIC BED
    // =========================================

    public boolean allocateBed(
            String patientId,
            String bedNumber) {

        Patient patient = searchPatient(patientId);

        // Patient must exist
        if (patient == null) {
            return false;
        }

        // Only inpatients can have beds
        if (!(patient instanceof Inpatient)) {
            return false;
        }

        Bed bed = findBed(bedNumber);

        // Bed must exist
        if (bed == null) {
            return false;
        }

        // Bed must not already be occupied
        if (bed.isOccupied()) {
            return false;
        }

        // Allocate the bed
        bed.allocate(patientId);

        // Store bed information in inpatient object
        Inpatient inpatient = (Inpatient) patient;

        inpatient.setBedNumber(bedNumber);
        inpatient.setWardNumber("Ward 1");

        return true;
    }

    // =========================================
    // ALLOCATE FIRST AVAILABLE BED
    // =========================================

    public boolean allocateAvailableBed(String patientId) {

        Patient patient = searchPatient(patientId);

        if (patient == null) {
            return false;
        }

        // Only inpatients can receive beds
        if (!(patient instanceof Inpatient)) {
            return false;
        }

        // Search for an available bed
        for (Bed bed : beds) {

            if (!bed.isOccupied()) {

                bed.allocate(patientId);

                Inpatient inpatient = (Inpatient) patient;

                inpatient.setBedNumber(
                        bed.getBedNumber()
                );

                inpatient.setWardNumber("Ward 1");

                return true;
            }
        }

        // All beds are occupied
        return false;
    }

    // =========================================
    // RELEASE BED
    // =========================================

    public boolean releaseBed(String bedNumber) {

        Bed bed = findBed(bedNumber);

        // Bed does not exist or is already free
        if (bed == null || !bed.isOccupied()) {
            return false;
        }

        String patientId = bed.getPatientId();

        Patient patient = searchPatient(patientId);

        // Remove bed information from inpatient
        if (patient instanceof Inpatient) {

            Inpatient inpatient = (Inpatient) patient;

            inpatient.setBedNumber("");
            inpatient.setWardNumber("");
        }

        // Release the bed
        bed.release();

        return true;
    }

    // =========================================
    // CHECK IF BED IS OCCUPIED
    // =========================================

    public boolean isBedOccupied(String bedNumber) {

        Bed bed = findBed(bedNumber);

        if (bed == null) {
            return false;
        }

        return bed.isOccupied();
    }

    // =========================================
    // COUNT OCCUPIED BEDS
    // =========================================

    public int getOccupiedBedCount() {

        int count = 0;

        for (Bed bed : beds) {

            if (bed.isOccupied()) {
                count++;
            }
        }

        return count;
    }

    // =========================================
    // COUNT AVAILABLE BEDS
    // =========================================

    public int getAvailableBedCount() {

        return beds.size() - getOccupiedBedCount();
    }

    // =========================================
    // DISPLAY WARD LAYOUT
    // =========================================

    public void displayWardLayout() {

        System.out.println();
        System.out.println("========== WARD LAYOUT ==========");

        for (int i = 0; i < beds.size(); i++) {

            Bed bed = beds.get(i);

            if (bed.isOccupied()) {

                System.out.print(
                        "[" + bed.getBedNumber()
                        + " OCCUPIED] "
                );

            } else {

                System.out.print(
                        "[" + bed.getBedNumber()
                        + " AVAILABLE] "
                );
            }

            // 5 beds per row
            if ((i + 1) % 5 == 0) {
                System.out.println();
            }
        }
    }

    // =========================================
    // DISPLAY AVAILABLE BEDS
    // =========================================

    public void displayAvailableBeds() {

        System.out.println();
        System.out.println("========== AVAILABLE BEDS ==========");

        boolean found = false;

        for (Bed bed : beds) {

            if (!bed.isOccupied()) {

                System.out.print(
                        bed.getBedNumber() + " "
                );

                found = true;
            }
        }

        if (!found) {

            System.out.println(
                    "No beds are available."
            );

        } else {

            System.out.println();
        }
    }

    // =========================================
    // DISPLAY OCCUPIED BEDS
    // =========================================

    public void displayOccupiedBeds() {

        System.out.println();
        System.out.println("========== OCCUPIED BEDS ==========");

        boolean found = false;

        for (Bed bed : beds) {

            if (bed.isOccupied()) {

                System.out.println(
                        bed.getBedNumber()
                        + " - Patient ID: "
                        + bed.getPatientId()
                );

                found = true;
            }
        }

        if (!found) {

            System.out.println(
                    "No beds are occupied."
            );
        }
    }

    // =========================================
    // REPORT
    // =========================================

    public void displayReports() {

        int totalPatients = getPatientCount();
        int occupiedBeds = getOccupiedBedCount();
        int availableBeds = getAvailableBedCount();

        double occupancyPercentage =
                (occupiedBeds / 20.0) * 100;

        System.out.println();
        System.out.println("======================================");
        System.out.println("       MEDICARE HOSPITAL REPORT");
        System.out.println("======================================");

        System.out.println(
                "Total Registered Patients: "
                + totalPatients
        );

        System.out.println(
                "Total Occupied Beds: "
                + occupiedBeds
        );

        System.out.println(
                "Total Available Beds: "
                + availableBeds
        );

        System.out.printf(
                "Ward Occupancy: %.2f%%%n",
                occupancyPercentage
        );

        System.out.println("======================================");
    }

    // =========================================
    // SORT BY SURNAME
    // =========================================

    public ArrayList<Patient> sortPatientsBySurname() {

        ArrayList<Patient> sortedPatients =
                new ArrayList<>(patients);

        sortedPatients.sort(
                Comparator.comparing(
                        Patient::getLastName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        return sortedPatients;
    }

    // =========================================
    // SORT BY PATIENT ID
    // =========================================

    public ArrayList<Patient> sortPatientsByPatientId() {

        ArrayList<Patient> sortedPatients =
                new ArrayList<>(patients);

        sortedPatients.sort(
                Comparator.comparing(
                        Patient::getPatientId,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        return sortedPatients;
    }

    // =========================================
    // DISPLAY SORTED BY SURNAME
    // =========================================

    public void displayPatientsBySurname() {

        ArrayList<Patient> sortedPatients =
                sortPatientsBySurname();

        System.out.println();
        System.out.println(
                "========== SORTED BY SURNAME =========="
        );

        for (Patient patient : sortedPatients) {

            System.out.println(
                    patient.getPatientId()
                    + " - "
                    + patient.getFirstName()
                    + " "
                    + patient.getLastName()
            );
        }
    }

    // =========================================
    // DISPLAY SORTED BY PATIENT ID
    // =========================================

    public void displayPatientsByPatientId() {

        ArrayList<Patient> sortedPatients =
                sortPatientsByPatientId();

        System.out.println();
        System.out.println(
                "========== SORTED BY PATIENT ID =========="
        );

        for (Patient patient : sortedPatients) {

            System.out.println(
                    patient.getPatientId()
                    + " - "
                    + patient.getFirstName()
                    + " "
                    + patient.getLastName()
            );
        }
    }
}
    

