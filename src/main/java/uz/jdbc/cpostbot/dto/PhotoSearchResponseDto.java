package uz.jdbc.cpostbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoSearchResponseDto {
    private long requestId;
    private long chatId;
    private String partyName;
    private String cargoId;
    private String url;
    private BigDecimal weight;
}