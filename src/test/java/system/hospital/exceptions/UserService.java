package system.hospital.exceptions;

// A simple service class with the method to test
public class UserService {
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;

    public UserService(UserRepository userRepository, DoctorRepository doctorRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    public UserResponseDTO registerUser(UserRegistrationDTO dto) {
        if (userRepository.existsByUsername(dto.username)) {
            throw new ResourceAlreadyExistsException("User with username: " + dto.username + " already exists.");
        }
        if (userRepository.existsByEmail(dto.email)) {
            throw new ResourceAlreadyExistsException("User with email: " + dto.email + " already exists.");
        }
        if ("doctor".equalsIgnoreCase(dto.userType) && doctorRepository.existsByLicenseNumber(dto.licenseNumber)) {
            throw new ResourceAlreadyExistsException("User with License Number: " + dto.licenseNumber + " already exists.");
        }

        User user = new User(1); // Mock user creation
        User savedUser = userRepository.save(user);

        if ("doctor".equalsIgnoreCase(dto.userType)) {
            // Mock doctor creation and save
            doctorRepository.save(new Doctor());
        }

        UserResponseDTO response = new UserResponseDTO();
        response.status = "SUCCESS";
        response.message = "User registered successfully";
        response.data = savedUser;
        return response;
    }
}
