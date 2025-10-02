package uz.jdbc.cpostbot.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.jdbc.cpostbot.enums.Direction;
import uz.jdbc.cpostbot.enums.Where;

import java.math.BigDecimal;
import java.util.StringJoiner;

@Entity(name = "prices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Price {
    @Id
    @SequenceGenerator(name = "price_id_gen", sequenceName = "price_id_seq", allocationSize = 1)
    @GeneratedValue(generator = "price_id_gen", strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private long id;

    @Column(name = "direction", length = 20)
    @Enumerated(EnumType.STRING)
    private Direction direction;

    @Column(name = "from_weight", precision = 22, scale = 3, nullable = false)
    private BigDecimal from;

    @Column(name = "to_weight", precision = 22, scale = 3, nullable = false)
    private BigDecimal to;

    @Column(name = "where_to", nullable = false)
    @Enumerated(EnumType.STRING)
    private Where where;

    @Column(name = "price", precision = 22, scale = 3)
    private BigDecimal price;

    @Column(name = "extra_payment_uzs", precision = 22, scale = 3)
    private BigDecimal extraPaymentUZS;

    @Override
    public String toString() {
        return new StringJoiner(", ", Price.class.getSimpleName() + "[", "]")
                .add("id=" + id)
                .add("direction=" + direction)
                .add("from=" + from)
                .add("to=" + to)
                .add("where=" + where)
                .add("price=" + price)
                .add("extraPaymentUZS=" + extraPaymentUZS)
                .toString();
    }
}
