package system.hospital.mappers;

import system.hospital.dto.*;
import system.hospital.entities.*;

import java.time.LocalDateTime;
import java.util.List;

public class TestRequestMapper {
    public static TestRequest toEntity(TestRequestDTO dto,TestType testType,MedicalRecordEntry recordEntry) {
        TestRequest testRequest= new TestRequest();
        testRequest.setDoctor(recordEntry.getDoctor());
        testRequest.setPatient(recordEntry.getPatient());
        testRequest.setRequestDate(LocalDateTime.now());
        testRequest.setClinicalNotes(dto.getClinicalNotes());
        testRequest.setMedicalRecordEntry(recordEntry);
        testRequest.setTestType(testType);
        return testRequest;
    }

    public static TestRequestResponseDTO toDto(TestRequest testRequest, MedicalRecordResponseDTO responseDTO, List<PrescriptionResponseDTO> prescriptionResponseDTO) {
        TestRequestResponseDTO dto = new TestRequestResponseDTO();
        dto.setClinicalNotes(testRequest.getClinicalNotes());
        dto.setMedicalRecordResponseDTO(responseDTO);
        dto.setPrescriptionResponseDTO(prescriptionResponseDTO);
        TestTypeResponseDTO testTypeResponseDTO=TestTypeMapper.toDto(testRequest.getTestType());
        dto.setTestTypeResponseDTO(testTypeResponseDTO);
        return dto;
    }
}
