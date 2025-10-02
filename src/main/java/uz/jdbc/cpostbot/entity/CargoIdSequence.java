package uz.jdbc.cpostbot.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.jdbc.cpostbot.enums.Region;


@Entity(name = "cargo_id_sequences")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CargoIdSequence {
    @Id
    @SequenceGenerator(name = "cargo_id_sequences_id_gen", sequenceName = "cargo_id_sequences_id_seq", allocationSize = 1)
    @GeneratedValue(generator = "cargo_id_sequences_id_gen", strategy = GenerationType.SEQUENCE)
    private long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "region")
    private Region region;

    @Column(name = "next")
    private long next;
}
