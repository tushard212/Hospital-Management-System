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
        List<PrescriptionResponseDTO> dtoList=new ArrayList<>();
        for(Prescription prescription:prescriptions){
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }
        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);

        //activityLogService.logPrescriptionCreation(admin, savedPrescription.getPrescriptionId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);

        return TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
    }

    public TestRequestResponseDTO updateTestRequest(int id, TestRequestDTO dto) {
        TestRequest testRequest = testRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + id + " does not exist."));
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

        List<PrescriptionResponseDTO> dtoList=new ArrayList<>();
        for(Prescription prescription:prescriptions){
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

        return TestRequestMapper.toDto(updatedTestRequest, medicalRecordResponseDTO, dtoList);
    }

    public UserResponseDTO assignLabTech(int id) {
        TestRequest testRequest=testRequestRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Test Request with ID: "+id+" not found."));
        if(testRequest.getStatus().equalsIgnoreCase("assigned") || testRequest.getStatus().equalsIgnoreCase("completed")){
            throw new AccessDeniedException("Lab Technician is already assigned or test request is completed.");
        }
        List<LabTechnician> labTechnicians=labTechnicianRepository.findAllByApprovalStatusIgnoreCase("approved");
        List<Integer> list=new ArrayList<>();
        for(LabTechnician labTechnician:labTechnicians){
            list.add(labTechnician.getLabTechId());
        }

        Random random = new Random();
        int randomLabTechId = list.get(random.nextInt(list.size()));
        LabTechnician labTechnician=labTechnicianRepository.findById(randomLabTechId)
                .orElseThrow(()->new ResourceNotFoundException("Lab Tech not found."));
        User user=userRepository.findById(randomLabTechId)
                .orElseThrow(()->new ResourceNotFoundException("Lab Tech not found"));

        testRequest.setStatus("Assigned");
        testRequestRepository.save(testRequest);
        return UserMapper.toDto(user,null,null,labTechnician,null);
    }

    public List<TestRequestResponseDTO> getAllTestRequests() {
        return testRequestRepository.findAll().stream()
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

                    List<PrescriptionResponseDTO> dtoList=new ArrayList<>();
                    for(Prescription prescription:prescriptions){
                        PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
                        dtoList.add(prescriptionResponseDTO);
                    }
                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
                    MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
                    return TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);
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

    public TestRequestResponseDTO getTestRequestById(int id) {
        TestRequest testRequest = testRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test Request with ID: " + id + " not found."));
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

        List<PrescriptionResponseDTO> dtoList=new ArrayList<>();
        for(Prescription prescription:prescriptions){
            PrescriptionResponseDTO prescriptionResponseDTO = PrescriptionMapper.toDto(prescription);
            dtoList.add(prescriptionResponseDTO);
        }
        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        MedicalRecordResponseDTO medicalRecordResponseDTO = MedicalRecordMapper.toDto(recordEntry, doctorDetailsDTO, patientDetailsDTO);
        return TestRequestMapper.toDto(testRequest, medicalRecordResponseDTO, dtoList);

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

    public void deleteTestRequest(int id) {
        TestRequest testRequest = testRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prescription not found with ID: " + id));

        testRequestRepository.delete(testRequest);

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
