package system.hospital.mappers;

import system.hospital.dto.TestTypeRequestDTO;
import system.hospital.dto.TestTypeResponseDTO;
import system.hospital.entities.TestType;

public class TestTypeMapper {

    public static TestType toEntity(TestTypeRequestDTO dto) {
        TestType testType = new TestType();
        testType.setTestName(dto.getTestName());
        testType.setDescription(dto.getDescription());
        testType.setCost(dto.getCost());
        return testType;
    }

    public static TestTypeResponseDTO toDto(TestType testType) {
        TestTypeResponseDTO dto = new TestTypeResponseDTO();
        dto.setTestTypeId(testType.getTestTypeId());
        dto.setTestName(testType.getTestName());
        dto.setDescription(testType.getDescription());
        dto.setCost(testType.getCost());
        return dto;
    }
}