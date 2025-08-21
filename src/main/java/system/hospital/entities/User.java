package system.hospital.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor


// 1. User Entity (Supertype)
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED) // Using JOINED strategy for supertype/subtype
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int userId;
    @Column(name = "username", unique = true, nullable = false, length
            = 50)
    private String username;
    @Column(name = "password_salt", nullable = false, length = 10)
    private String passwordSalt;
    @Column(name = "password_hash", nullable = false, length = 64)
    private String passwordHash;
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;
    @Column(name = "email", unique = true, length = 100)
    private String email;
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    @Column(name = "creation_date", nullable = false)
    private LocalDateTime creationDate = LocalDateTime.now();
    @Column(name = "last_login_date")
    private LocalDateTime lastLoginDate;
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    @Column(name = "user_type", nullable = false, length = 20)
    private String userType; // 'Admin', 'Doctor', 'LabTech','Patient'


}

