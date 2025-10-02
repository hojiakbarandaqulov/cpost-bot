package uz.jdbc.cpostbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.StringJoiner;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoDto {
    private Long chatId;
    private String fileId;
    private String partyName;
    private String cargoId;
    private String weight;

    @Override
    public String toString() {
        return new StringJoiner(", ", PhotoDto.class.getSimpleName() + "[", "]")
                .add("chatId=" + chatId)
                .add("fileId='" + fileId + "'")
                .add("partyName='" + partyName + "'")
                .add("cargoId='" + cargoId + "'")
                .add("weight='" + weight + "'")
                .toString();
    }
}
