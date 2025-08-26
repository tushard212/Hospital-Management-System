package system.hospital.services;
//pending
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.ResourceAlreadyExistsException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.UserMapper;
import system.hospital.repositories.*;
import system.hospital.utility.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;



@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private LabTechnicianRepository labTechRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private HospitalDepartmentRepository hospitalDepartmentRepository;


    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired NotificationService notificationService;


    @Autowired
    private HttpServletRequest request;


    // Register a new user
    public UserResponseDTO registerUser(UserRegistrationDTO dto)
            throws IllegalArgumentException {
        NotificationDTO notificationDTO=null;
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ResourceAlreadyExistsException("User with username: "
                    + dto.getUsername() + " already exists.");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException("User with email: "
                    + dto.getEmail() + " already exists.");
        }

        if ("doctor".equalsIgnoreCase(dto.getUserType()) &&
                doctorRepository.existsByLicenseNumber(dto.getLicenseNumber())) {
            throw new ResourceAlreadyExistsException("User with License Number: "
                    + dto.getLicenseNumber() + " already exists.");
        }

        String password = dto.getPassword();
//        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        String passwordPattern =
                "^(?=\\S{8,16}$)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*$";

        if (!password.matches(passwordPattern)) {
            throw new IllegalArgumentException("Password must contain at least one uppercase letter, one lowercase letter, one digit and one special character");
        }

        String phoneNumber = dto.getPhoneNumber();
        if (phoneNumber == null || !phoneNumber.matches("\\d{10,12}")) {
            throw new IllegalArgumentException("Phone number must be between 10 and 12 digits.");
        }

        List<HospitalDepartment> departments = hospitalDepartmentRepository.findAll();
        if (departments.isEmpty()) {
            throw new ResourceNotFoundException("No Departments present in table");
        }

        HospitalDepartment matchedDepartment = null;
        String normalizedType = dto.getUserType().toLowerCase().replaceAll("\\s+", "");
        if ("doctor".equalsIgnoreCase(dto.getUserType()) || normalizedType.contains("labtech") || normalizedType.contains("labtechnician")) {
            matchedDepartment = departments.stream()
                    .filter(d -> d.getDepartmentName().equalsIgnoreCase(dto.getDepartmentName()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department '" + dto.getDepartmentName() + "' not found in the system."
                    ));
        }

        // Generate password salt and hash
        String salt = Utils.generateSalt();
        String newPassword = salt + dto.getPassword();
        String hashedPassword = Utils.generateHash(newPassword);

        // Map DTO to User entity
        User userToSave = UserMapper.toEntity(dto, salt, hashedPassword);

        User savedUser = userRepository.save(userToSave);

        Admin savedAdmin = null;
        Patient savedPatient = null;
        Doctor savedDoctor = null;
        LabTechnician savedLabTech = null;

        if ("admin".equalsIgnoreCase(dto.getUserType())) {
            Admin admin = new Admin();
            admin.setUser(savedUser);
            admin.setProfileDetails("Default admin profile");
            savedAdmin = adminRepository.save(admin);

            activityLogService.logUserCreation(savedUser, request.getRemoteAddr());
            notificationDTO= notificationService.createRegistrationNotification(savedUser);


        } else if ("patient".equalsIgnoreCase(dto.getUserType())) {
            Patient patient = new Patient();
            patient.setUser(savedUser);
            patient.setAddress(dto.getAddress());
            patient.setGender(dto.getGender());
            patient.setDateOfBirth(dto.getDateOfBirth());
            patient.setFeedback("None");
            patient.setMedicalHistorySummary("None");
            savedPatient = patientRepository.save(patient);

            activityLogService.logUserCreation(savedUser, request.getRemoteAddr());
            notificationDTO=notificationService.createRegistrationNotification(savedUser);
        } else if ("doctor".equalsIgnoreCase(dto.getUserType())) {
            Doctor doctor = new Doctor();
            doctor.setUser(savedUser);
            doctor.setSpecialization(dto.getSpecialization());
            doctor.setLicenseNumber(dto.getLicenseNumber());
            doctor.setDepartment(matchedDepartment);
            savedDoctor = doctorRepository.save(doctor);

            activityLogService.logUserCreation(savedUser, request.getRemoteAddr());
            notificationDTO=notificationService.createRegistrationNotification(savedUser);

        } else if (normalizedType.contains("labtech") || normalizedType.contains("labtechnician")) {
            LabTechnician labTech = new LabTechnician();
            labTech.setUser(savedUser);
            labTech.setProfileDetails("Default labTech profile");
            labTech.setDepartment(matchedDepartment);
            savedLabTech = labTechRepository.save(labTech);

            activityLogService.logUserCreation(savedUser, request.getRemoteAddr());
            notificationDTO= notificationService.createRegistrationNotification(savedUser);
        }

        return UserMapper.toDto(savedUser, savedDoctor, savedAdmin, savedLabTech, savedPatient,notificationDTO);
    }

    public UserResponseDTO updateUser(int id, UserUpdateDTO dto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        NotificationDTO notificationDTO=null;

        // Check for unique username and email (excluding current user)
        if (!existingUser.getUsername().equals(dto.getUsername()) &&
                userRepository.existsByUsername(dto.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already taken: " + dto.getUsername());
        }

        if (!existingUser.getEmail().equals(dto.getEmail()) &&
                userRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already taken: " + dto.getEmail());
        }

        String phoneNumber = dto.getPhoneNumber();
        if (phoneNumber == null || !phoneNumber.matches("\\d{10,12}")) {
            throw new IllegalArgumentException("Phone number must be between 10 and 12 digits.");
        }

        String normalizedType = dto.getUserType().toLowerCase().replaceAll("\\s+", "");

        HospitalDepartment matchedDepartment = null;
        if ("doctor".equalsIgnoreCase(dto.getUserType()) || normalizedType.contains("labtech")) {
            matchedDepartment = hospitalDepartmentRepository.findAll().stream()
                    .filter(d -> d.getDepartmentName().equalsIgnoreCase(dto.getDepartmentName()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + dto.getDepartmentName()));
        }

        // Update user fields
        existingUser.setFirstName(dto.getFirstName());
        existingUser.setLastName(dto.getLastName());
        existingUser.setUsername(dto.getUsername());
        existingUser.setEmail(dto.getEmail());
        existingUser.setPhoneNumber(dto.getPhoneNumber());
        existingUser.setUserType(dto.getUserType());

        // Update password if provided
//        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
//            String salt = Utils.generateSalt();
//            String hashedPassword = Utils.generateHash(salt + dto.getPassword());
//            existingUser.setPasswordSalt(salt);
//            existingUser.setPasswordHash(hashedPassword);
//        }

        User savedUser = userRepository.save(existingUser);
        notificationService.createUpdateNotification(savedUser);

        // Update role-specific entity
        Doctor doctor = null;
        Admin admin = null;
        LabTechnician labTech = null;
        Patient patient = null;

        switch (normalizedType) {
            case "doctor":
                doctor = doctorRepository.findById(savedUser.getUserId()).orElse(new Doctor());
                doctor.setUser(savedUser);
                doctor.setSpecialization(dto.getSpecialization());
                doctor.setLicenseNumber(dto.getLicenseNumber());
                doctor.setDepartment(matchedDepartment);
                doctor = doctorRepository.save(doctor);
                notificationDTO= notificationService.createUpdateNotification(savedUser);

                break;

            case "admin":
                admin = adminRepository.findById(savedUser.getUserId()).orElse(new Admin());
                admin.setUser(savedUser);
                admin.setProfileDetails(dto.getProfileDetails() != null ? dto.getProfileDetails() : "Default admin profile");
                admin = adminRepository.save(admin);
                notificationDTO= notificationService.createUpdateNotification(savedUser);
                break;

            case "labtechnician":
            case "labtech":
                labTech = labTechRepository.findById(savedUser.getUserId()).orElse(new LabTechnician());
                labTech.setUser(savedUser);
                labTech.setDepartment(matchedDepartment);
                labTech.setProfileDetails(dto.getProfileDetails() != null ? dto.getProfileDetails() : "Default labTech profile");
                labTech = labTechRepository.save(labTech);
                notificationDTO= notificationService.createUpdateNotification(savedUser);
                break;

            case "patient":
                patient = patientRepository.findById(savedUser.getUserId()).orElse(new Patient());
                patient.setUser(savedUser);
                patient.setAddress(dto.getAddress());
                patient.setGender(dto.getGender());
                patient.setDateOfBirth(dto.getDateOfBirth());
                patient.setFeedback("None");
                patient.setMedicalHistorySummary("None");
                patient = patientRepository.save(patient);
                notificationDTO= notificationService.createUpdateNotification(savedUser);
                break;

            default:
                throw new IllegalArgumentException("Unknown user type: " + dto.getUserType());
        }
        activityLogService.logUserUpdate(savedUser, request.getRemoteAddr());

        return UserMapper.toDto(savedUser, doctor, admin, labTech, patient,notificationDTO);
    }

    public UserResponseDTO getUserById(int userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        String userType = user.getUserType().toLowerCase().replaceAll("\\s+", "");

        Doctor doctor = null;
        Admin admin = null;
        LabTechnician labTech = null;
        Patient patient = null;

        switch (userType) {
            case "doctor":
                doctor = doctorRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Doctor details not found for user ID: " + userId));
                break;
            case "admin":
                admin = adminRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Admin details not found for user ID: " + userId));
                break;
            case "labtechnician":
            case "labtech":
                labTech = labTechRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Lab Technician details not found for user ID: " + userId));
                break;
            case "patient":
                patient = patientRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Patient details not found for user ID: " + userId));
                break;
            default:
                throw new IllegalArgumentException("Unknown user type: " + userType);
        }
        activityLogService.logUserAccessById(user, request.getRemoteAddr());
        return UserMapper.toDto(user, doctor, admin, labTech, patient);
    }

    public UserResponseDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found with Username: " + username));

        String userType = user.getUserType().toLowerCase().replaceAll("\\s+", "");

        Doctor doctor = null;
        Admin admin = null;
        LabTechnician labTech = null;
        Patient patient = null;

        switch (userType) {
            case "doctor":
                doctor = doctorRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Doctor details not found for user ID: " + user.getUserId()));
                break;
            case "admin":
                admin = adminRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Admin details not found for user ID: " + user.getUserId()));
                break;
            case "labtechnician":
            case "labtech":
                labTech = labTechRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Lab Technician details not found for user ID: " + user.getUserId()));
                break;
            case "patient":
                patient = patientRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Patient details not found for user ID: " + user.getUserId()));
                break;
            default:
                throw new IllegalArgumentException("Unknown user type: " + userType);
        }
        activityLogService.logUserAccess(user, request.getRemoteAddr());

        return UserMapper.toDto(user, doctor, admin, labTech, patient);
    }

    public UserResponseDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found with Email ID: " + email));

        String userType = user.getUserType().toLowerCase().replaceAll("\\s+", "");

        Doctor doctor = null;
        Admin admin = null;
        LabTechnician labTech = null;
        Patient patient = null;

        switch (userType) {
            case "doctor":
                doctor = doctorRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Doctor details not found for user ID: " + user.getUserId()));
                break;
            case "admin":
                admin = adminRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Admin details not found for user ID: " + user.getUserId()));
                break;
            case "labtechnician":
            case "labtech":
                labTech = labTechRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Lab Technician details not found for user ID: " + user.getUserId()));
                break;
            case "patient":
                patient = patientRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Patient details not found for user ID: " + user.getUserId()));
                break;
            default:
                throw new IllegalArgumentException("Unknown user type: " + userType);
        }
        activityLogService.logUserAccess(user, request.getRemoteAddr());

        return UserMapper.toDto(user, doctor, admin, labTech, patient);
    }


    // ✅ Get all users
    public List<UserResponseDTO> getAllUsers() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            throw new ResourceNotFoundException("No Users found in Table.");
        }
        List<UserResponseDTO> responseList = new ArrayList<>();

        for (User user : users) {
            String userType = user.getUserType().toLowerCase().replaceAll("\\s+", "");

            Doctor doctor = null;
            Admin admin = null;
            LabTechnician labTech = null;
            Patient patient = null;

            switch (userType) {
                case "doctor":
                    doctor = doctorRepository.findById(user.getUserId()).orElse(null);
                    break;
                case "admin":
                    admin = adminRepository.findById(user.getUserId()).orElse(null);
                    break;
                case "labtechnician":
                case "labtech":
                    labTech = labTechRepository.findById(user.getUserId()).orElse(null);
                    break;
                case "patient":
                    patient = patientRepository.findById(user.getUserId()).orElse(null);
                    break;
            }

            UserResponseDTO dto = UserMapper.toDto(user, doctor, admin, labTech, patient);
            responseList.add(dto);
        }
        activityLogService.logBulkUserAccess(users.size(),"users", request.getRemoteAddr());

        return responseList;
    }

    public UserResponseDTO approveRequest(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        String userType = user.getUserType().toLowerCase().replaceAll("\\s+", "");

        if(userType.equalsIgnoreCase("patient") || userType.equalsIgnoreCase("admin")){
            throw new AccessDeniedException("Patients and Admins are already Approved.");
        }

        Doctor doctor = null;
        Doctor savedDoctor=null;
        LabTechnician savedLabTech=null;
        LabTechnician labTech = null;

        switch (userType) {
            case "doctor":
                doctor = doctorRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Doctor details not found for user ID: " + user.getUserId()));
                if(doctor.getApprovalStatus().equalsIgnoreCase("approved")){
                    throw new ResourceAlreadyExistsException("Doctor with username: "+ user.getUsername()+" is already approved.");
                }
                doctor.setApprovalStatus("Approved");
                savedDoctor=doctorRepository.save(doctor);
                break;
            case "labtechnician":
            case "labtech":
                labTech = labTechRepository.findById(user.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Lab Technician details not found for user ID: " + user.getUserId()));
                if(labTech.getApprovalStatus().equalsIgnoreCase("approved")){
                    throw new ResourceAlreadyExistsException("Lab Technician with username: "+ user.getUsername()+" is already approved.");
                }
                labTech.setApprovalStatus("Approved");
                savedLabTech=labTechRepository.save(labTech);
                break;
            default:
                throw new IllegalArgumentException("Unknown user type: " + userType);
        }
        activityLogService.logApproveRequest(user, request.getRemoteAddr());

        return UserMapper.toDto(user, savedDoctor, null, savedLabTech, null);
    }

    public List<UserResponseDTO> getAllDoctors() {
        String userType="doctor";
        List<User> users = userRepository.findAllByUserTypeIgnoreCase(userType);
        if (users.isEmpty()) {
            throw new ResourceNotFoundException("No doctors found in Table.");
        }
        List<UserResponseDTO> responseList = new ArrayList<>();

        for (User user : users) {
            Admin admin = null;
            LabTechnician labTech = null;
            Patient patient = null;

            Doctor doctor = doctorRepository.findById(user.getUserId()).orElse(null);


            UserResponseDTO dto = UserMapper.toDto(user, doctor, admin, labTech, patient);
            responseList.add(dto);
        }

        activityLogService.logBulkUserAccess(users.size(),userType, request.getRemoteAddr());

        return responseList;
    }

    public List<UserResponseDTO> getAllAdmins() {
        String userType="admin";
        List<User> users = userRepository.findAllByUserTypeIgnoreCase(userType);
        if (users.isEmpty()) {
            throw new ResourceNotFoundException("No admins found in Table.");
        }
        List<UserResponseDTO> responseList = new ArrayList<>();

        for (User user : users) {
            Doctor doctor=null;
            LabTechnician labTech = null;
            Patient patient = null;

            Admin admin = adminRepository.findById(user.getUserId()).orElse(null);


            UserResponseDTO dto = UserMapper.toDto(user, doctor, admin, labTech, patient);
            responseList.add(dto);
        }
        activityLogService.logBulkUserAccess(users.size(),userType, request.getRemoteAddr());

        return responseList;
    }

    public List<UserResponseDTO> getAllPatients() {
        String userType="patient";
        List<User> users = userRepository.findAllByUserTypeIgnoreCase(userType);
        if (users.isEmpty()) {
            throw new ResourceNotFoundException("No Patients found in Table.");
        }
        List<UserResponseDTO> responseList = new ArrayList<>();

        for (User user : users) {
            Admin admin = null;
            LabTechnician labTech = null;
            Doctor doctor=null;

            Patient patient= patientRepository.findById(user.getUserId()).orElse(null);


            UserResponseDTO dto = UserMapper.toDto(user, doctor, admin, labTech, patient);
            responseList.add(dto);
        }
        activityLogService.logBulkUserAccess(users.size(),userType, request.getRemoteAddr());

        return responseList;
    }

    public List<UserResponseDTO> getAllLabTech() {
        String userType="labtech";
        List<User> users = userRepository.findAllByUserTypeIgnoreCase(userType);
        if (users.isEmpty()) {
            throw new ResourceNotFoundException("No Lab Technicians found in Table.");
        }
        List<UserResponseDTO> responseList = new ArrayList<>();

        for (User user : users) {
            Admin admin = null;
            Doctor doctor=null;

            LabTechnician labTech= labTechRepository.findById(user.getUserId()).orElse(null);


            UserResponseDTO dto = UserMapper.toDto(user, doctor, admin, labTech, null);
            responseList.add(dto);
        }
        activityLogService.logBulkUserAccess(users.size(),userType, request.getRemoteAddr());

        return responseList;
    }


    // ✅ Delete a user by ID
    public void deleteUserById(int userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("Cannot delete. User not found with ID: " + userId));

        String userType = user.getUserType().toLowerCase().replaceAll("\\s+", "");

        switch (userType) {
            case "doctor":
                doctorRepository.findById(userId)
                        .ifPresent(doctorRepository::delete);
                break;
            case "admin":
                adminRepository.findById(userId)
                        .ifPresent(adminRepository::delete);
                break;
            case "labtechnician":
            case "labtech":
                labTechRepository.findById(userId)
                        .ifPresent(labTechRepository::delete);
                break;
            case "patient":
                patientRepository.findById(userId)
                        .ifPresent(patientRepository::delete);
                break;
            default:
                throw new IllegalArgumentException("Unknown user type: " + userType);
        }
        activityLogService.logUserDeletion(user, request.getRemoteAddr());


        userRepository.delete(user);
    }

    public boolean validateUserCredentials(String username, String rawPassword) {
        Optional<User> optionalUser = userRepository.findByUsername(username);

        if (!optionalUser.isPresent()) {
            return false;
        }

        User user = optionalUser.get();
        if(user.getUserType().equalsIgnoreCase("doctor")){
            Doctor doctor=doctorRepository.findById(user.getUserId())
                    .orElseThrow(()->new ResourceNotFoundException("User not found."));
            if(!doctor.getApprovalStatus().equalsIgnoreCase("approved")){
                throw new AccessDeniedException("Cannot login, your profile is not approved yet.");
            }
        }else if(user.getUserType().equalsIgnoreCase("labtech")){
            LabTechnician labTechnician=labTechRepository.findById(user.getUserId())
                    .orElseThrow(()->new ResourceNotFoundException("User not found."));
            if(!labTechnician.getApprovalStatus().equalsIgnoreCase("approved")){
                throw new AccessDeniedException("Cannot login, your profile is not approved yet.");
            }
        }

        if (!user.getIsActive()) {
            return false;
        }

        String storedSalt = user.getPasswordSalt(); // Use the stored salt
        String storedHash = user.getPasswordHash();
        String newPassword= storedSalt+rawPassword ;
        String inputHash = Utils.generateHash(newPassword);

        boolean isValid=storedHash.equals(inputHash);
        activityLogService.logLoginAttempt(user,username, isValid, request.getRemoteAddr(), isValid ? "Login successful" : "Invalid password");

        return isValid;
    }

    public UserResponseDTO changePassword(ChangePasswordDTO dto) {
        User user=userRepository.findByEmail(dto.getEmail())
                .orElseThrow(()->new ResourceNotFoundException("User with email: "+dto.getEmail()+" not found."));

        String password = dto.getNewPassword();
        String passwordPattern =
                "^(?=\\S{8,16}$)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*$";
//        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        if (!password.matches(passwordPattern)) {
            throw new IllegalArgumentException("Password must contain at least one uppercase letter, one lowercase letter, one digit and one special character");
        }

        String userType = user.getUserType().toLowerCase().replaceAll("\\s+", "");

        Doctor doctor=null;
        Patient patient=null;
        Admin admin=null;
        LabTechnician labTechnician=null;

        switch (userType) {
            case "doctor":
                doctor=doctorRepository.findById(user.getUserId())
                        .orElseThrow(()->new ResourceNotFoundException("Doctor not found."));
                break;
            case "admin":
                admin=adminRepository.findById(user.getUserId())
                        .orElseThrow(()->new ResourceNotFoundException("Admin not found."));
                break;
            case "labtechnician":
            case "labtech":
                labTechnician=labTechRepository.findById(user.getUserId())
                        .orElseThrow(()->new ResourceNotFoundException("Lab Tech not found."));
                break;
            case "patient":
                patient=patientRepository.findById(user.getUserId())
                        .orElseThrow(()->new ResourceNotFoundException("Patient not found."));
                break;
            default:
                throw new IllegalArgumentException("Unknown user type: " + userType);
        }

        String salt =Utils.generateSalt();
        String newPassword= salt+dto.getNewPassword();
        String hash = Utils.generateHash(newPassword);

        user.setPasswordSalt(salt);
        user.setPasswordHash(hash);
        User savedUser=userRepository.save(user);
        return UserMapper.toDto(savedUser,doctor,admin,labTechnician,patient);
    }

}
