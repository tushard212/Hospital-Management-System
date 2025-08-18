package system.hospital.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.TestTypeRequestDTO;
import system.hospital.dto.TestTypeResponseDTO;
import system.hospital.services.TestTypeService;

import java.util.List;

@RestController
@RequestMapping("/api/test-types")
public class TestTypeController {

    @Autowired
    private TestTypeService testTypeService;

    @PostMapping
    public ResponseEntity<TestTypeResponseDTO> createTestType(@RequestBody TestTypeRequestDTO dto) {
        return ResponseEntity.ok(testTypeService.createTestType(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestTypeResponseDTO> getTestTypeById(@PathVariable int id) {
        return ResponseEntity.ok(testTypeService.getTestTypeById(id));
    }

    @GetMapping
    public ResponseEntity<List<TestTypeResponseDTO>> getAllTestTypes() {
        return ResponseEntity.ok(testTypeService.getAllTestTypes());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TestTypeResponseDTO> updateTestType(@PathVariable int id, @RequestBody TestTypeRequestDTO dto) {
        return ResponseEntity.ok(testTypeService.updateTestType(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestType(@PathVariable int id) {
        testTypeService.deleteTestType(id);
        return ResponseEntity.noContent().build();
    }
}