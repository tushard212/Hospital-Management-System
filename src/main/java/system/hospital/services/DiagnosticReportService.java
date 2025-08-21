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
        if(diagnosticReportRepository.existsByTestRequest_RequestId(dto.getRequestId())){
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

        if(!labTechnician.getApprovalStatus().equalsIgnoreCase("approved")){
            throw new AccessDeniedException("Lab Technician with ID: "+labTechnician.getLabTechId()+" and Username: "+labTechUser.getUsername()+" is not approved yet.");
        }
        DiagnosticReport diagnosticReport = DiagnosticReportMapper.toEntity(dto, labTechnician, testRequest);

        DiagnosticReport savedReport = diagnosticReportRepository.save(diagnosticReport);
        testRequest.setStatus("Completed");
        testRequestRepository.save(testRequest);

        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }
        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
        LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
        return DiagnosticReportMapper.toDto(savedReport, labTechDetailsDTO, responseDTO);
    }

    public DiagnosticReportResponseDTO updateDiagnosticReport(int id, DiagnosticReportDTO dto) {
        DiagnosticReport diagnosticReport = diagnosticReportRepository.findById(id)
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

        if(!labTechnician.getApprovalStatus().equalsIgnoreCase("approved")){
            throw new AccessDeniedException("Lab Technician with ID: "+labTechnician.getLabTechId()+" and Username: "+labTechUser.getUsername()+" is not approved yet.");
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

        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
        LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
        return DiagnosticReportMapper.toDto(updatedReport, labTechDetailsDTO, responseDTO);
    }

    public List<DiagnosticReportResponseDTO> getAllDiagnosticReports() {
        return diagnosticReportRepository.findAll().stream()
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

                    List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
                    for (Prescription prescription : prescriptions) {
                        PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
                        dtoList.add(prescriptionResponseDTO);
                    }

                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
                    MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
                    TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
                    LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
                    return DiagnosticReportMapper.toDto(diagnosticReport, labTechDetailsDTO, responseDTO);
                })
                .collect(Collectors.toList());

        // Assume admin and IP
//        User admin = new User();
//        admin.setUserId(3);
//        admin.setUsername("admin");
//        admin.setUserType("ADMIN");
//
//        String ipAddress = "192.168.1.100";
//
//        activityLogService.logAllPrescriptionsAccess(admin, result.size(), ipAddress);
    }

    public DiagnosticReportResponseDTO getDiagnosticReportById(int id) {
        DiagnosticReport diagnosticReport = diagnosticReportRepository.findById(id)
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

        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        TestRequestResponseDTO responseDTO = TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
        LabTechDetailsDTO labTechDetailsDTO = LabTechMapper.toLabTechDetailsDTO(labTechUser);
        return DiagnosticReportMapper.toDto(diagnosticReport, labTechDetailsDTO, responseDTO);

        // Assume admin and IP
//        User admin = new User();
//        admin.setUserId(3);
//        admin.setUsername("admin");
//        admin.setUserType("ADMIN");
//
//        String ipAddress = "192.168.1.100";
//
//        activityLogService.logPrescriptionAccess(admin, id, ipAddress);

//        return PrescriptionMapper.toDto(prescription);
    }

    public void deleteDiagnosticReport(int id) {
        DiagnosticReport diagnosticReport = diagnosticReportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found with ID: " + id));

        diagnosticReportRepository.delete(diagnosticReport);

        // Assume admin and IP
//        User admin = new User();
//        admin.setUserId(3);
//        admin.setUsername("admin");
//        admin.setUserType("ADMIN");
//
//        String ipAddress = "192.168.1.100";
//
//        activityLogService.logPrescriptionDeletion(admin, prescription.getPrescriptionId(), ipAddress);
    }
}
