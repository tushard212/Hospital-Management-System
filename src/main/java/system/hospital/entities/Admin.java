package system.hospital.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//this comment was added
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "admins")
//dfghjgdchsx
public class Admin extends User {
    @Id
    @Column(name = "admin_id")
    private int adminId;
    @MapsId // Maps the primary key of this entity to the primary key of the parent (User)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id") // Explicitly specify the foreign key column
    private User user;
    @Column(name = "profile_details", columnDefinition = "TEXT")
    private String profileDetails;
}
