package uz.jdbc.cpostbot.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import uz.jdbc.cpostbot.dto.BotPartyDto;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class BotPartyService {
    private final RestTemplate restTemplate;

    public BotPartyService(@Qualifier("common") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<BotPartyDto> getAllParties() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.set("X-Bot", "X-916774162");

        HttpEntity<String> entity = new HttpEntity<String>(headers);

        ResponseEntity<BotPartyDto[]> responseEntity =
                restTemplate.exchange("http://10.10.0.3:9093/api/v1/parties/bot", HttpMethod.GET, entity, BotPartyDto[].class);
        if (responseEntity.getStatusCode().is2xxSuccessful()) {
            BotPartyDto[] body = responseEntity.getBody();
            if (body != null) {
                return Arrays.stream(body).toList();
            } else {
                return List.of();
            }
        } else {
            return List.of();
        }
    }
}
