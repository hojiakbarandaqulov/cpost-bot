package uz.jdbc.cpostbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationRequestDto {
    private String chatId;
    private String fullName;
    private String phone;
    private String passportSeries;
    private String pinfl;
    private String dateOfBirth;
    private String address;
    private String region;
    private String autoCargoId;
    private String aviaCargoId;
}
