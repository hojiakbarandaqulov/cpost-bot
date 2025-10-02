package uz.jdbc.cpostbot.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.jdbc.cpostbot.enums.Region;
import uz.jdbc.cpostbot.enums.RegistrationStatus;

import java.time.LocalDateTime;

@Entity(name = "registration_requests")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RegistrationRequest {
    @Id
    @SequenceGenerator(name = "registration_requests_id_gen", sequenceName = "registration_requests_id_seq", allocationSize = 1)
    @GeneratedValue(generator = "registration_requests_id_gen", strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "name")
    private String name;

    @Column(name = "phone")
    private String phone;

    @Column(name = "passport_series")
    private String passportSeries;

    @Column(name = "pinfl")
    private String pinfl;

    @Column(name = "date_of_birth")
    private String dateOfBirth;

    @Column(name = "address")
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "region")
    private Region region;

    @Column(name = "passport_file_id_front")
    private String passportFileIdFront;

    @Column(name = "passport_file_id_back")
    private String passportFileIdBack;

    @Column(name = "auto_cargo_id")
    private String autoCargoId;

    @Column(name = "avia_cargo_id")
    private String aviaCargoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RegistrationStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
