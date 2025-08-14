package system.hospital.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    @Autowired
    private RoleService roleService;

    @PostMapping
    public ResponseEntity<RoleDTO> createRole(@RequestBody RoleDTO roleDTO){
        return ResponseEntity.ok(roleService.createRole(roleDTO));
    }

    @GetMapping
    public ResponseEntity<List<RoleDTO>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleDTO> getRoleById(@PathVariable int id){
        RoleDTO roleDTO=roleService.getRoleById(id);
        return roleDTO!=null?ResponseEntity.ok(roleDTO):ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleDTO> updateRole(@PathVariable int id,@RequestBody RoleDTO roleDTO){
        RoleDTO updatedRole=roleService.updateRole(id,roleDTO);
        return updatedRole!=null?ResponseEntity.ok(updatedRole):ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable int id){
        return roleService.deleteRole(id)?ResponseEntity.noContent().build():ResponseEntity.notFound().build();
    }
}
