package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.TestTypeRequestDTO;
import system.hospital.dto.TestTypeResponseDTO;
import system.hospital.entities.TestType;
import system.hospital.entities.User;
import system.hospital.mappers.TestTypeMapper;
import system.hospital.repositories.TestTypeRepository;

import java.util.List;
import java.util.stream.Collectors;



@Service
public class TestTypeService {


    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private TestTypeRepository testTypeRepository;

    public TestTypeResponseDTO createTestType(TestTypeRequestDTO dto) {
        TestType testType = TestTypeMapper.toEntity(dto);
        TestType saved = testTypeRepository.save(testType);
        // Assume admin and IP for logging
        User admin = new User();
        admin.setUserId(3); // example ID
        admin.setUsername("admin"); // example username
        admin.setUserType("ADMIN"); // optional, if needed

        String ipAddress = "192.168.1.100";

        activityLogService.logTestTypeCreation(admin, dto.getTestName(), ipAddress);

        return TestTypeMapper.toDto(saved);
    }

    public TestTypeResponseDTO getTestTypeById(int id) {
        TestType testType = testTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test type not found with ID: " + id));

        User admin = new User();
        admin.setUserId(3); // example ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logTestTypeAccess(admin, id, ipAddress);

        return TestTypeMapper.toDto(testType);
    }

    public List<TestTypeResponseDTO> getAllTestTypes() {

        List<TestTypeResponseDTO> result = testTypeRepository.findAll().stream()
                .map(TestTypeMapper::toDto)
                .collect(Collectors.toList());

        // Assume admin and IP for logging
        User admin = new User();
        admin.setUserId(3); // example ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logAllTestTypesAccess(admin, result.size(), ipAddress);

        return result;

    }

    public TestTypeResponseDTO updateTestType(int id, TestTypeRequestDTO dto) {
        TestType existing = testTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test type not found with ID: " + id));

        existing.setTestName(dto.getTestName());
        existing.setDescription(dto.getDescription());
        existing.setCost(dto.getCost());

        TestType updated = testTypeRepository.save(existing);

        User admin = new User();
        admin.setUserId(3); // example ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logTestTypeUpdate(admin, id, ipAddress);


        return TestTypeMapper.toDto(updated);
    }

    public void deleteTestType(int id) {
        TestType testType = testTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test type not found with ID: " + id));
        User admin = new User();
        admin.setUserId(3); // example ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logTestTypeDeletion(admin, testType.getTestName(), id, ipAddress);

        testTypeRepository.delete(testType);
    }
}