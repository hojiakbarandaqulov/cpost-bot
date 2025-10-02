package uz.jdbc.cpostbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageEditDto {
    private Integer messageId;
    private Long requestId;
    private String buttonText;
}
