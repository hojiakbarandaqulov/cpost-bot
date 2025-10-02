package uz.jdbc.cpostbot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import uz.jdbc.cpostbot.dto.PhotoSearchRequestDto;
import uz.jdbc.cpostbot.entity.PhotoSearchRequest;
import uz.jdbc.cpostbot.entity.User;
import uz.jdbc.cpostbot.repo.PhotoSearchRequestRepo;

import java.math.BigDecimal;

@Service
public class PhotoSearchRequestService {
    private static final Logger logger = LogManager.getLogger(PhotoSearchRequestService.class);
    private final PhotoSearchRequestRepo photoSearchRequestRepo;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper;

    public PhotoSearchRequestService(PhotoSearchRequestRepo photoSearchRequestRepo, RabbitTemplate rabbitTemplate, ObjectMapper mapper) {
        this.photoSearchRequestRepo = photoSearchRequestRepo;
        this.rabbitTemplate = rabbitTemplate;
        this.mapper = mapper;
    }

    public void update(long requestId, BigDecimal weight, String url) {
//        code here
    }

    public void send(User user, String partyName, String cargoId) {
        PhotoSearchRequest saved = photoSearchRequestRepo.save(
                PhotoSearchRequest.builder()
                        .user(user)
                        .partyName(partyName)
                        .cargoId(cargoId)
                        .build());
//        send to rabbit
        sendPhotoSearchRequest(PhotoSearchRequestDto.builder()
                .requestId(saved.getId())
                .chatId(saved.getUser().getChatId())
                .partyName(saved.getPartyName())
                .cargoId(saved.getCargoId())
                .build());

    }
    private void sendPhotoSearchRequest(PhotoSearchRequestDto photoSearchRequestDto) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        try {
            String valueAsString = mapper.writeValueAsString(photoSearchRequestDto);
            rabbitTemplate.convertAndSend("cpost-exchange",
                    "cpost-photo-search-key",
                    new org.springframework.amqp.core.Message(valueAsString.getBytes(), properties));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }
    }
}
