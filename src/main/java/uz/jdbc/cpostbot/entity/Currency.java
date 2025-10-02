package uz.jdbc.cpostbot.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity(name = "currencies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Currency {
    @Id
    @SequenceGenerator(name = "currency_id_gen", sequenceName = "currency_id_seq", allocationSize = 1)
    @GeneratedValue(generator = "currency_id_gen", strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private long id;

    @Column(name = "value", precision = 22, scale = 3)
    private BigDecimal value;
}
