package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.*;
import system.hospital.repositories.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class TestRequestService {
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
    private ActivityLogService activityLogService;

    public TestRequestResponseDTO addTestRequest(TestRequestDTO dto) {
        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(dto.getRecordId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + dto.getRecordId() + " not found."));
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

        TestRequest testRequest = TestRequestMapper.toEntity(dto, testType, recordEntry);

        TestRequest savedTestRequest = testRequestRepository.save(testRequest);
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

//        activityLogService.logPrescriptionCreation(admin,, doctor.getDoctorId(), patient.getPatientId(), ipAddress);
        activityLogService.logTestRequestCreation(admin, savedTestRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);

        return TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
    }

    public TestRequestResponseDTO updateTestRequest(int requestId, TestRequestDTO dto) {
        TestRequest testRequest = testRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + requestId + " does not exist."));
        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(dto.getRecordId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + dto.getRecordId() + " not found."));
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

        List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }

        testRequest.setTestType(testType);
        testRequest.setMedicalRecordEntry(recordEntry);
        testRequest.setClinicalNotes(dto.getClinicalNotes());

        TestRequest updatedTestRequest = testRequestRepository.save(testRequest);
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);

        //activityLogService.logPrescriptionCreation(admin, savedPrescription.getPrescriptionId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);
        activityLogService.logTestRequestUpdate(admin, updatedTestRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);

        return TestRequestMapper.toDto(updatedTestRequest, medicalRecordResponseDTO, dtoList);
    }

    public UserResponseDTO assignLabTech(int requestId) {
        TestRequest testRequest = testRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + requestId + " not found."));
        if (testRequest.getStatus().equalsIgnoreCase("assigned") || testRequest.getStatus().equalsIgnoreCase("completed")) {
            throw new AccessDeniedException("Lab Technician is already assigned or test request is completed.");
        }
        List<LabTechnician> labTechnicians = labTechnicianRepository.findAllByApprovalStatusIgnoreCase("approved");
        List<Integer> list = new ArrayList<>();
        for (LabTechnician labTechnician : labTechnicians) {
            list.add(labTechnician.getLabTechId());
        }

        Random random = new Random();
        int randomLabTechId = list.get(random.nextInt(list.size()));
        LabTechnician labTechnician = labTechnicianRepository.findById(randomLabTechId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab Tech not found."));
        User user = userRepository.findById(randomLabTechId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab Tech not found"));

        testRequest.setStatus("Assigned");
        testRequestRepository.save(testRequest);
        String message = "You have been assigned to Test Request ID: " + testRequest.getRequestId() + ". Please review and proceed.";
        notificationService.createAppointmentUpdateNotification2(user, message);
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logLabTechAssignment(admin, testRequest.getRequestId(), labTechnician.getLabTechId(), ipAddress);
        return UserMapper.toDto(user, null, null, labTechnician, null);
    }

    public List<TestRequestResponseDTO> getAllTestRequests() {
        List<TestRequestResponseDTO> result = testRequestRepository.findAll().stream()
                .map(testRequest -> {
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

                    List<PrescriptionResponseDTO> dtoList = prescriptions.stream()
                            .map(PrescriptionMapper::toDto)
                            .collect(Collectors.toList());

                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
                    MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);

                    return TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
                })
                .collect(Collectors.toList());

        // Log access
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        activityLogService.logAllTestRequestsAccess(admin, result.size(), ipAddress);

        return result;
    }

    public TestRequestResponseDTO getTestRequestById(int requestId) {
        TestRequest testRequest = testRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + requestId + " not found."));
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

        List<PrescriptionResponseDTO> dtoList = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }

        String ipAddress = "192.168.1.100";
        activityLogService.logTestRequestAccess(doctorUser, testRequest.getRequestId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);


        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        return TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
    }

    public List<TestRequestResponseDTO> getAllTestRequestsByDoctorId(int doctorId) {
        List<TestRequest> requestList = testRequestRepository.findAllByDoctor_DoctorId(doctorId);
        if (requestList.isEmpty()) {
            throw new ResourceNotFoundException("No Requests exist for Doctor with ID: " + doctorId);
        }

        List<TestRequestResponseDTO> requestResponseDTOS = requestList.stream()
                .map(testRequest -> {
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

                    List<PrescriptionResponseDTO> dtoList = prescriptions.stream()
                            .map(PrescriptionMapper::toDto)
                            .collect(Collectors.toList());

                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
                    MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);

                    return TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
                })
                .collect(Collectors.toList());

        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        activityLogService.logAllTestRequestsAccess(admin, requestList.size(), ipAddress);

        return requestResponseDTOS;
    }

    public void deleteTestRequest(int requestId) {
        TestRequest testRequest = testRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Test Request not found with ID: " + requestId));

        testRequestRepository.delete(testRequest);

        // Log deletion
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";
        activityLogService.logTestRequestDeletion(admin, requestId, ipAddress);
    }
}
