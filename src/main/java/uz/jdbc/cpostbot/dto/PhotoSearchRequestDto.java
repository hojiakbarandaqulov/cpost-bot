package uz.jdbc.cpostbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoSearchRequestDto {
    private Long requestId;
    private Long chatId;
    private String partyName;
    private String cargoId;
}
