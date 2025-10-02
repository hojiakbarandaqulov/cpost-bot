package uz.jdbc.cpostbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrekItemDto {
    private String partyName;

    private String cargoId;

    private String trekId;

    private String name;

    private BigDecimal amount;

    private BigDecimal weight;
    private String photoUrl;

    private List<ItemStatusDto> dates;
}
