package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.ResourceAlreadyExistsException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.*;
import system.hospital.repositories.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

//done
@Service
public class DiagnosticReportService {
    @Autowired
    private MedicalRecordEntryRepository medicalRecordEntryRepository;

    @Autowired
    private TestRequestRepository testRequestRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private TestTypeRepository testTypeRepository;

    @Autowired
    private LabTechnicianRepository labTechnicianRepository;

    @Autowired
    private DiagnosticReportRepository diagnosticReportRepository;

    @Autowired
    private ActivityLogService activityLogService;

    public DiagnosticReportResponseDTO addDiagnosticReport(DiagnosticReportDTO dto) {
        if (diagnosticReportRepository.existsByTestRequest_RequestId(dto.getRequestId())) {
            throw new ResourceAlreadyExistsException("Report already generated for this request.");
        }
        TestRequest testRequest = testRequestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + dto.getRequestId() + " not found."));

        if (!testRequest.getStatus().equalsIgnoreCase("assigned")) {
            throw new AccessDeniedException("Report generation denied: A lab technician has not yet been assigned to this test request.");
        }

        LabTechnician labTechnician = labTechnicianRepository.findById(dto.getLabTechId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab Technician with ID: " + dto.getLabTechId() + " not found."));
        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(testRequest.getMedicalRecordEntry().getRecordEntryId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + testRequest.getMedicalRecordEntry().getRecordEntryId() + " not found."));
        Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
        User doctorUser = userRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        User patientUser = userRepository.findById(recordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
        TestType testType = testTypeRepository.findById(dto.getTestTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Test Type with ID: " + dto.getTestTypeId() + " not found."));
        List<Prescription> prescriptions = prescriptionRepository.findByMedicalRecordEntry(recordEntry);
        User labTechUser = userRepository.findById(dto.getLabTechId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab Tech with ID: " + dto.getLabTechId() + " not found."));

        if (!labTechnician.getApprovalStatus().equalsIgnoreCase("approved")) {
            throw new AccessDeniedException("Lab Technician with ID: " + labTechnician.getLabTechId() + " and Username: " + labTechUser.getUsername() + " is not approved yet.");
        }
        DiagnosticReport diagnosticReport = DiagnosticReportMapper.toEntity(dto, labTechnician, testRequest);

        DiagnosticReport savedReport = diagnosticReportRepository.save(diagnosticReport);
        testRequest.setStatus("Completed");
        testRequestRepository.save(testRequest);

        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");


        List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }
        // Notification messages
        String patientMessage = "Your diagnostic report for test request ID " + testRequest.getRequestId() + " is now available.";
        String doctorMessage = "Diagnostic report for your patient (ID " + patient.getPatientId() + ") and test request ID " + testRequest.getRequestId() + " has been completed.";
        String labTechMessage = "You have successfully completed the diagnostic report for test request ID " + testRequest.getRequestId() + ".";


        String ipAddress = "192.168.1.100"; // You can dynamically fetch this if needed

// Log activity for Lab Technician
        activityLogService.logAppointmentUpdate(labTechUser, testRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), "ReportCompleted", ipAddress);

// Log activity for Doctor
        activityLogService.logAppointmentAccess(doctorUser, testRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);

// Log activity for Patient
        activityLogService.logAppointmentAccess(patientUser, testRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);
// Send notifications
        notificationService.createAppointmentUpdateNotification2(patientUser, patientMessage);
        notificationService.createAppointmentUpdateNotification2(doctorUser, doctorMessage);
        notificationService.createAppointmentUpdateNotification2(labTechUser, labTechMessage);
        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
        LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
        return DiagnosticReportMapper.toDto(savedReport, labTechDetailsDTO, responseDTO);
    }

    public DiagnosticReportResponseDTO updateDiagnosticReport(int reportId, DiagnosticReportDTO dto) {
        DiagnosticReport diagnosticReport = diagnosticReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnostic Report not found."));
        TestRequest testRequest = testRequestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + dto.getRequestId() + " does not exist."));

        if (!testRequest.getStatus().equalsIgnoreCase("completed")) {
            throw new AccessDeniedException("Report Updation denied: First generate a report before updating or assign a lab technician.");
        }

        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(testRequest.getMedicalRecordEntry().getRecordEntryId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + testRequest.getMedicalRecordEntry().getRecordEntryId() + " not found."));
        Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
        User doctorUser = userRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        User patientUser = userRepository.findById(recordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
        TestType testType = testTypeRepository.findById(dto.getTestTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Test Type with ID: " + dto.getTestTypeId() + " not found."));
        List<Prescription> prescriptions = prescriptionRepository.findByMedicalRecordEntry(recordEntry);
        LabTechnician labTechnician = labTechnicianRepository.findById(dto.getLabTechId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab Technician with ID: " + dto.getLabTechId() + " not found."));
        User labTechUser = userRepository.findById(dto.getLabTechId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab Tech with ID: " + dto.getLabTechId() + " not found."));

        if (!labTechnician.getApprovalStatus().equalsIgnoreCase("approved")) {
            throw new AccessDeniedException("Lab Technician with ID: " + labTechnician.getLabTechId() + " and Username: " + labTechUser.getUsername() + " is not approved yet.");
        }
        List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }

        diagnosticReport.setTestRequest(testRequest);
        diagnosticReport.setLabTechnician(labTechnician);
        diagnosticReport.setTestType(testType);
        diagnosticReport.setResultsSummary(dto.getResultsSummary());
        diagnosticReport.setDetailedResults(dto.getDetailedResults());

        DiagnosticReport updatedReport = diagnosticReportRepository.save(diagnosticReport);
        testRequest.setStatus("Completed");
        testRequestRepository.save(testRequest);

        // Notification Messages
        String patientMessage = "Your diagnostic report for test request ID " + testRequest.getRequestId() + " has been updated.";
        String doctorMessage = "Diagnostic report for your patient (ID " + patient.getPatientId() + ") and test request ID " + testRequest.getRequestId() + " has been updated.";
        String labTechMessage = "You have successfully updated the diagnostic report for test request ID " + testRequest.getRequestId() + ".";

// Send Notifications
        notificationService.createAppointmentUpdateNotification2(patientUser, patientMessage);
        notificationService.createAppointmentUpdateNotification2(doctorUser, doctorMessage);
        notificationService.createAppointmentUpdateNotification2(labTechUser, labTechMessage);

        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        // Activity Logging
        activityLogService.logAppointmentUpdate(labTechUser, testRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), "ReportUpdated", ipAddress);
        activityLogService.logAppointmentAccess(doctorUser, testRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);
        activityLogService.logAppointmentAccess(patientUser, testRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);
        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
        LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
        return DiagnosticReportMapper.toDto(updatedReport, labTechDetailsDTO, responseDTO);
    }

    public List<DiagnosticReportResponseDTO> getAllDiagnosticReports() {
        List<DiagnosticReportResponseDTO> result = diagnosticReportRepository.findAll().stream()
                .map(diagnosticReport -> {
                    TestRequest testRequest = testRequestRepository.findById(diagnosticReport.getTestRequest().getRequestId())
                            .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + diagnosticReport.getTestRequest().getRequestId() + " does not exist."));
                    MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(testRequest.getMedicalRecordEntry().getRecordEntryId())
                            .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + testRequest.getMedicalRecordEntry().getRecordEntryId() + " not found."));
                    Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
                    Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
                    User doctorUser = userRepository.findById(recordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
                    User patientUser = userRepository.findById(recordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
                    List<Prescription> prescriptions = prescriptionRepository.findByMedicalRecordEntry(recordEntry);
                    User labTechUser = userRepository.findById(diagnosticReport.getLabTechnician().getLabTechId())
                            .orElseThrow(() -> new ResourceNotFoundException("Lab Tech with ID: " + diagnosticReport.getLabTechnician().getLabTechId() + " not found."));

                    List<PrescriptionResponseDTO> dtoList = prescriptions.stream()
                            .map(PrescriptionMapper::toDto)
                            .collect(Collectors.toList());

                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
                    MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
                    TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
                    LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);

                    return DiagnosticReportMapper.toDto(diagnosticReport, labTechDetailsDTO, responseDTO);
                })
                .collect(Collectors.toList());

        // Log access by admin
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        activityLogService.logAllDiagnosticReportsAccess(admin, result.size(), ipAddress);

        return result;
    }

    public List<DiagnosticReportResponseDTO> getAllDiagnosticReportsByLabTechId(int labTechId) {
        LabTechnician labTechnician = labTechnicianRepository.findById(labTechId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab Tech with ID: " + labTechId + " not found."));
        List<DiagnosticReport> diagnosticReports = diagnosticReportRepository.findAllByLabTechnician_LabTechId(labTechId);
        if (diagnosticReports.isEmpty()) {
            throw new ResourceNotFoundException("No reports exist.");
        }
        User user=userRepository.findById(labTechId)
                .orElseThrow(()->new ResourceNotFoundException("Lab Tech not found"));
        List<DiagnosticReportResponseDTO> reportResponseDTOS=diagnosticReports.stream()
                .map(diagnosticReport -> {
                    TestRequest testRequest = testRequestRepository.findById(diagnosticReport.getTestRequest().getRequestId())
                            .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + diagnosticReport.getTestRequest().getRequestId() + " does not exist."));
                    MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(testRequest.getMedicalRecordEntry().getRecordEntryId())
                            .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + testRequest.getMedicalRecordEntry().getRecordEntryId() + " not found."));
                    Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
                    Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
                    User doctorUser = userRepository.findById(recordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
                    User patientUser = userRepository.findById(recordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
                    List<Prescription> prescriptions = prescriptionRepository.findByMedicalRecordEntry(recordEntry);
                    User labTechUser = userRepository.findById(diagnosticReport.getLabTechnician().getLabTechId())
                            .orElseThrow(() -> new ResourceNotFoundException("Lab Tech with ID: " + diagnosticReport.getLabTechnician().getLabTechId() + " not found."));

                    List<PrescriptionResponseDTO> dtoList = prescriptions.stream()
                            .map(PrescriptionMapper::toDto)
                            .collect(Collectors.toList());

                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
                    MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
                    TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
                    LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);

                    return DiagnosticReportMapper.toDto(diagnosticReport, labTechDetailsDTO, responseDTO);
                })
                .collect(Collectors.toList());

        String ipAddress = "192.168.1.100";
        activityLogService.logAllDiagnosticReportsAccess(user, diagnosticReports.size(), ipAddress);

        return reportResponseDTOS;
    }

    public DiagnosticReportResponseDTO getDiagnosticReportByPatientId(int patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + patientId + " not found."));
        DiagnosticReport diagnosticReport = diagnosticReportRepository.findByTestRequest_Patient_PatientId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));
        TestRequest testRequest = testRequestRepository.findById(diagnosticReport.getTestRequest().getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + diagnosticReport.getTestRequest().getRequestId() + " does not exist."));
        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(testRequest.getMedicalRecordEntry().getRecordEntryId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + testRequest.getMedicalRecordEntry().getRecordEntryId() + " not found."));
        Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        User doctorUser = userRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        User patientUser = userRepository.findById(recordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
        List<Prescription> prescriptions = prescriptionRepository.findByMedicalRecordEntry(recordEntry);
        User labTechUser = userRepository.findById(diagnosticReport.getLabTechnician().getLabTechId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab Tech with ID: " + diagnosticReport.getLabTechnician().getLabTechId() + " not found."));

        List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }

        String ipAddress = "192.168.1.100";

        activityLogService.logPrescriptionAccess(patientUser, patientId, ipAddress);


        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
        LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
        return DiagnosticReportMapper.toDto(diagnosticReport, labTechDetailsDTO, responseDTO);
    }

    public DiagnosticReportResponseDTO getDiagnosticReportById(int reportId) {
        DiagnosticReport diagnosticReport = diagnosticReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));
        TestRequest testRequest = testRequestRepository.findById(diagnosticReport.getTestRequest().getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + diagnosticReport.getTestRequest().getRequestId() + " does not exist."));
        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(testRequest.getMedicalRecordEntry().getRecordEntryId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + testRequest.getMedicalRecordEntry().getRecordEntryId() + " not found."));
        Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
        User doctorUser = userRepository.findById(recordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
        User patientUser = userRepository.findById(recordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
        List<Prescription> prescriptions = prescriptionRepository.findByMedicalRecordEntry(recordEntry);
        User labTechUser = userRepository.findById(diagnosticReport.getLabTechnician().getLabTechId())
                .orElseThrow(() -> new ResourceNotFoundException("Lab Tech with ID: " + diagnosticReport.getLabTechnician().getLabTechId() + " not found."));

        List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logPrescriptionAccess(admin, reportId, ipAddress);


        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
        LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
        return DiagnosticReportMapper.toDto(diagnosticReport, labTechDetailsDTO, responseDTO);
    }

    public void deleteDiagnosticReport(int reportId) {
        DiagnosticReport diagnosticReport = diagnosticReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found with ID: " + reportId));

        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logPrescriptionDeletion(admin, diagnosticReport.getReportId(), ipAddress);

        diagnosticReportRepository.delete(diagnosticReport);


    }
}
