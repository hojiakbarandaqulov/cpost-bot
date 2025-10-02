package uz.jdbc.cpostbot.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity(name = "photo_search_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoSearchRequest {
    @Id
    @SequenceGenerator(name = "photo_search_request_id_gen", sequenceName = "photo_search_request_id_seq", allocationSize = 1)
    @GeneratedValue(generator = "photo_search_request_id_gen", strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "party_name")
    private String partyName;

    @Column(name = "cargo_id")
    private String cargoId;

    @Column(name = "url")
    private String url;

    @Column(name = "weight")
    private BigDecimal weight;
}
