package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.TestTypeRequestDTO;
import system.hospital.dto.TestTypeResponseDTO;
import system.hospital.entities.TestType;
import system.hospital.mappers.TestTypeMapper;
import system.hospital.repositories.TestTypeRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TestTypeService {

    @Autowired
    private TestTypeRepository testTypeRepository;

    public TestTypeResponseDTO createTestType(TestTypeRequestDTO dto) {
        TestType testType = TestTypeMapper.toEntity(dto);
        TestType saved = testTypeRepository.save(testType);
        return TestTypeMapper.toDto(saved);
    }

    public TestTypeResponseDTO getTestTypeById(int id) {
        TestType testType = testTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test type not found with ID: " + id));
        return TestTypeMapper.toDto(testType);
    }

    public List<TestTypeResponseDTO> getAllTestTypes() {
        return testTypeRepository.findAll().stream()
                .map(TestTypeMapper::toDto)
                .collect(Collectors.toList());
    }

    public TestTypeResponseDTO updateTestType(int id, TestTypeRequestDTO dto) {
        TestType existing = testTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test type not found with ID: " + id));

        existing.setTestName(dto.getTestName());
        existing.setDescription(dto.getDescription());
        existing.setCost(dto.getCost());

        TestType updated = testTypeRepository.save(existing);
        return TestTypeMapper.toDto(updated);
    }

    public void deleteTestType(int id) {
        TestType testType = testTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test type not found with ID: " + id));
        testTypeRepository.delete(testType);
    }
}