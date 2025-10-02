package uz.jdbc.cpostbot.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.jdbc.cpostbot.enums.Lang;
import uz.jdbc.cpostbot.enums.Role;
import uz.jdbc.cpostbot.enums.Status;

//import javax.persistence.*;

@Entity(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @SequenceGenerator(name = "user_id_gen", sequenceName = "user_id_seq", allocationSize = 1)
    @GeneratedValue(generator = "user_id_gen", strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private long id;

    @Column(name = "chat_id")
    private long chatId;

    @Column(name = "auto_cargo_id")
    private String autoCargoId;

    @Column(name = "avia_cargo_id")
    private String aviaCargoId;

    @Column(name = "passport_file_id_front")
    private String passportFileIdFront;

    @Column(name = "passport_file_id_back")
    private String passportFileIdBack;

    @Column(name = "lang")
    @Enumerated(EnumType.STRING)
    private Lang lang;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(name = "registered")
    private boolean registered;
}
