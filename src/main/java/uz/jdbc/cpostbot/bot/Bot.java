package uz.jdbc.cpostbot.bot;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.bots.TelegramWebhookBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatMember;
import org.telegram.telegrambots.meta.api.methods.send.SendLocation;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendVideo;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageMedia;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import uz.jdbc.cpostbot.config.BotPropertyConfig;
import uz.jdbc.cpostbot.dto.*;
import uz.jdbc.cpostbot.entity.Currency;
import uz.jdbc.cpostbot.entity.Price;
import uz.jdbc.cpostbot.entity.RegistrationRequest;
import uz.jdbc.cpostbot.entity.User;
import uz.jdbc.cpostbot.enums.*;
import uz.jdbc.cpostbot.repo.RegistrationRequestRepo;
import uz.jdbc.cpostbot.service.*;
import uz.jdbc.cpostbot.util.Pair;
import uz.jdbc.cpostbot.util.Util;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class Bot extends TelegramLongPollingBot {
    public static final Logger logger = LogManager.getLogger(Bot.class);
    //    ADMIN PART
    public static final String SET_CURRENCY = "Valyuta kursini belgilash";
    public static final String SET_PRICE = "Tarifni belgilash";
    public static final String SET_PRICE_AVIA = "Avia uchun narx belgilash";
    public static final String SET_PRICE_AUTO = "Avto uchun narx belgilash";
    public static final String MAIN_MENU = "Asosiy menyu";
    //    ADMIN PART
//    UZB_WORKER PART
    public static final String UPLOAD_PHOTO_REPORT = "Foto otchot yuklash";
    //    UZB_WORKER PART
    public static final Long MAIN_CHANNEL_ID = -1001374393342L;
    public static final String MAIN_CHANNEL_URL = "https://t.me/cpostuz";
    public static final long REGISTER_CHANNEL_ID = -1001574691644L;
    public static final String UZ = "\uD83C\uDDFA\uD83C\uDDFF O'zbek tili";
    public static final String UZ_BACK = "◀️ Ortga qaytish";
    public static final String UZ_CHECK_SUBSCRIPTION = "✔\uFE0F A'zolikni tekshirish";
    public static final String UZ_ABOUT = "Biz haqimizda";
    public static final String UZ_ABOUT_INFO = "Biz haqimizda ma'lumot";
    public static final String UZ_ABOUT_SERVICES = "Xizmatlar";
    public static final String UZ_ABOUT_SERVICES_AVIA = "Avia";
    public static final String UZ_ABOUT_SERVICES_AUTO = "Avto";
    public static final String UZ_ABOUT_VIDEOS = "Video qo’llanmalar";
    public static final String UZ_ABOUT_VIDEOS_USE = "Botdan foydalanish";
    public static final String UZ_ABOUT_VIDEOS_CHECK = "Jo’natmalarni tekshirish";
    public static final String UZ_ABOUT_VIDEOS_CHINA_PROG = "Xitoy programmalari bo’yicha";
    public static final String UZ_ABOUT_CONTACT = "\uD83D\uDCDE Aloqa / Manzil";
    public static final String UZ_CALCULATOR = "Kalkulyator";
    public static final String UZ_CALCULATOR_AUTO = "Avto";
    public static final String UZ_CALCULATOR_AVIA = "Avia";
    public static final String UZ_CHECK = "\uD83D\uDCE6 Jo'natmalarni tekshirish";
    public static final String UZ_CHECK_PHOTO = "\uD83D\uDCE6 Foto otchot bo'yicha qidirish";
    public static final String UZ_SEARCH_CARGO = "\uD83D\uDD0D CargoID bo'yicha qidirish";
    public static final String UZ_SEARCH_TREK = "\uD83D\uDD0D TrekID bo'yicha qidirish";
    public static final String UZ_REGISTRATION = "\uD83E\uDEAA ID / Registratsiya";
    public static final String UZ_SETTINGS = "⚙️ Sozlamalar";
    public static final String UZ_CONFIRM = "\uD83D\uDC4D Tasdiqlayman";
    public static final String TO_TASHKENT_OFFICE = "Toshkent ofisigacha";
    public static final String TO_REGION_CENTER = "Viloyat markazigacha";
    //    _________________________________________________________________________
    public static final String RU = "\uD83C\uDDF7\uD83C\uDDFA Русский язык";
    public static final String RU_BACK = "◀️ Назад";
    public static final String RU_SEARCH_CARGO = "\uD83D\uDD0D Поиск по CargoID";
    public static final String RU_SEARCH_TREK = "\uD83D\uDD0D Поиск по TrekID";
    public static final String RU_CHECK_SUBSCRIPTION = "✔\uFE0F Проверить";
    public static final String RU_ABOUT = "О нас";
    public static final String RU_ABOUT_INFO = "Информация о нас";
    public static final String RU_ABOUT_SERVICES = "Услуги";
    public static final String RU_ABOUT_SERVICES_AVIA = "Авиа";
    public static final String RU_ABOUT_SERVICES_AUTO = "Авто";
    public static final String RU_ABOUT_VIDEOS = "Видео гиды";
    public static final String RU_ABOUT_VIDEOS_USE = "Использование бота";
    public static final String RU_ABOUT_VIDEOS_CHECK = "Проверить поставки";
    public static final String RU_ABOUT_VIDEOS_CHINA_PROG = "О китайских программах";
    public static final String RU_ABOUT_CONTACT = "\uD83D\uDCDE Контакт / Адрес";
    public static final String RU_CALCULATOR = "Калькулятор";
    public static final String RU_CALCULATOR_AUTO = "Авто";
    public static final String RU_CALCULATOR_AVIA = "Авиа";
    public static final String RU_CHECK = "\uD83D\uDCE6 Проверить поставки";
    public static final String RU_REGISTRATION = "\uD83E\uDEAA ID / Регистрация";
    public static final String RU_SETTINGS = "⚙️ Настройки";
    public static final String RU_CONFIRM = "\uD83D\uDC4D Подтвердить";
    //    _________________________________________________________________________
    public static final String EN = "\uD83C\uDDEC\uD83C\uDDE7 English language";
    public static final String EN_BACK = "◀️ Back";
    public static final String EN_SEARCH_CARGO = "\uD83D\uDD0D Search by CargoID";
    public static final String EN_SEARCH_TREK = "\uD83D\uDD0D Search by TrekID";
    public static final String EN_CHECK_SUBSCRIPTION = "✔\uFE0F Check membership";
    public static final String EN_ABOUT = "About us";
    public static final String EN_ABOUT_INFO = "Information about us";
    public static final String EN_ABOUT_SERVICES = "Services";
    public static final String EN_ABOUT_SERVICES_AVIA = "Avia";
    public static final String EN_ABOUT_SERVICES_AUTO = "Auto";
    public static final String EN_ABOUT_VIDEOS = "Video guides";
    public static final String EN_ABOUT_VIDEOS_USE = "Using a bot";
    public static final String EN_ABOUT_VIDEOS_CHECK = "Check supplies";
    public static final String EN_ABOUT_VIDEOS_CHINA_PROG = "About Chinese programs";
    public static final String EN_ABOUT_CONTACT = "\uD83D\uDCDE Contact / Address";
    public static final String EN_CALCULATOR = "Calculator";
    public static final String EN_CALCULATOR_AUTO = "Auto";
    public static final String EN_CALCULATOR_AVIA = "Avia";
    public static final String EN_CHECK = "\uD83D\uDCE6 Check shipments";
    public static final String EN_REGISTRATION = "\uD83E\uDEAA ID / Registration";
    public static final String EN_SETTINGS = "⚙️ Settings";
    public static final String EN_CONFIRM = "\uD83D\uDC4D Confirm";
    //    _________________________________________________________________________
    private final UserService userService;
    private final BotPropertyConfig propertyConfig;
    private final RedisService redisService;
    private final RegistrationRequestRepo registrationRequestRepo;
    private final CargoIdSequenceService cargoIdSequenceService;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper;
    private final FileSaverService fileSaverService;
    private final CurrencyService currencyService;
    private final PriceService priceService;
    private final BotPartyService botPartyService;
    private final PhotoSearchRequestService photoSearchRequestService;

    public Bot(UserService userService, BotPropertyConfig propertyConfig, RedisService redisService, RegistrationRequestRepo registrationRequestRepo, CargoIdSequenceService cargoIdSequenceService, RabbitTemplate rabbitTemplate, ObjectMapper mapper, FileSaverService fileSaverService, CurrencyService currencyService, PriceService priceService, BotPartyService botPartyService, PhotoSearchRequestService photoSearchRequestService) {
        super(propertyConfig.getToken());
        this.userService = userService;
        this.propertyConfig = propertyConfig;
        this.redisService = redisService;
        this.registrationRequestRepo = registrationRequestRepo;
        this.cargoIdSequenceService = cargoIdSequenceService;
        this.rabbitTemplate = rabbitTemplate;
        this.mapper = mapper;
        this.fileSaverService = fileSaverService;
        this.currencyService = currencyService;
        this.priceService = priceService;
        this.botPartyService = botPartyService;
        this.photoSearchRequestService = photoSearchRequestService;
    }

    @Override
    public String getBotUsername() {
//        return "cpost_express_bot";
        return "cpcargo_bot";
    }

  /*  @Override
    public String getBotPath() {
        return "webhook";
    }*/

    @Override
    public void onUpdateReceived(Update update){
        if (update.hasMessage()) {
            Message message = update.getMessage();
            long chatId = message.getChat().getId();
            User currentUser = userService.saveAndReturn(chatId);
            switch (currentUser.getRole()) {
                case ADMIN -> {
                    switch (currentUser.getStatus()) {
                        case MAIN -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        sendKeyboardMessage(chatId, propertyConfig.getAdminMainText(), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                                    }
                                    case SET_CURRENCY -> {
                                        exe.execute(() -> userService.update(currentUser, Status.CURRENCY, Lang.UZ));
                                        sendCurrencyRate(chatId);
                                    }
                                    case SET_PRICE -> {
                                        exe.execute(() -> userService.update(currentUser, Status.PRICE, Lang.UZ));
                                        sendKeyboardMessage(chatId, "Kerakli bo'limni tanlang!", List.of(List.of(SET_PRICE_AVIA),
//                                                        List.of(SET_PRICE_AUTO),
                                                List.of(MAIN_MENU)));
                                    }
                                    default -> {

                                    }
                                }
                            }
                        }
                        case CURRENCY -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        sendCurrencyRate(chatId);
                                    }
                                    case MAIN_MENU -> {
                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                        sendKeyboardMessage(chatId, propertyConfig.getAdminMainText(), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                                    }
                                    default -> {
                                        try {
                                            double rate = Double.parseDouble(text);
                                            Currency currency = currencyService.setCurrency(rate);
                                            sendSimpleText(chatId, String.format("Kurs o'zgardi.\n\nYangi dollar kursi 1$ ===> %s so'm", currency.getValue().doubleValue()));
                                        } catch (NumberFormatException e) {
                                            sendSimpleText(chatId, String.format("Kurs xato kiritildi: %s", text));
                                        }

                                    }
                                }
                            }
                        }
                        case PRICE -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        sendKeyboardMessage(chatId, "Kerakli bo'limni tanlang!", List.of(List.of(SET_PRICE_AVIA),
//                                                        List.of(SET_PRICE_AUTO),
                                                List.of(MAIN_MENU)));
                                    }
                                    case MAIN_MENU -> {
                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                        sendKeyboardMessage(chatId, propertyConfig.getAdminMainText(), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                                    }
                                    case SET_PRICE_AVIA -> {
                                        exe.execute(() -> userService.update(currentUser, Status.PRICE_AVIA, Lang.UZ));
                                        sendKeyboardMessage(chatId, "Kerakli bo'limni tanlang!", List.of(List.of(TO_TASHKENT_OFFICE), List.of(TO_REGION_CENTER), List.of(MAIN_MENU)));

//                                        List<Price> priceList = priceService.getPrice(Direction.AVIA);
//                                        StringBuilder sb = sendPrice(priceList, Direction.AVIA);
//                                        sendKeyboardMessage(chatId,
//                                                sb.toString(),
//                                                List.of(List.of(MAIN_MENU)));
                                    }
//                                    case SET_PRICE_AUTO -> {
//                                        exe.execute(() -> userService.update(currentUser, Status.PRICE_AUTO, Lang.UZ));
//                                        List<Price> priceList = priceService.getPrice(Direction.AUTO);
//                                        StringBuilder sb = sendPrice(priceList, Direction.AUTO);
//                                        sendKeyboardMessage(chatId,
//                                                sb.toString(),
//                                                List.of(List.of(MAIN_MENU)));
//
                                    default -> {

                                    }
                                }
                            }
                        }
                        case PRICE_AVIA -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
//                                        List<Price> priceList = priceService.getPrice(Direction.AVIA);
//                                        StringBuilder sb = sendPrice(priceList, Direction.AVIA);
//                                        sendKeyboardMessage(chatId,
//                                                sb.toString(),
//                                                List.of(List.of(MAIN_MENU)));
                                        sendKeyboardMessage(chatId, "Kerakli bo'limni tanlang!", List.of(List.of(TO_TASHKENT_OFFICE), List.of(TO_REGION_CENTER), List.of(MAIN_MENU)));
                                    }
                                    case MAIN_MENU -> {
                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                        sendKeyboardMessage(chatId, propertyConfig.getAdminMainText(), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                                    }
                                    case TO_TASHKENT_OFFICE -> {
                                        redisService.saveHash(chatId, "admin_set_direction", "T_O");
                                        exe.execute(() -> userService.update(currentUser, Status.PRICE_AVIA_WEIGHT, Lang.UZ));
                                        List<Price> prices = priceService.getAllPriceByDirectionAndWhere(Direction.AVIA, Where.TASHKENT_OFFICE);
                                        StringBuilder sb = sendPrice(prices, Direction.AVIA, Where.TASHKENT_OFFICE);
                                        sendKeyboardMessage(chatId, sb.toString(), List.of(List.of(MAIN_MENU)));

                                    }
                                    case TO_REGION_CENTER -> {
                                        redisService.saveHash(chatId, "admin_set_direction", "R_C");
                                        exe.execute(() -> userService.update(currentUser, Status.PRICE_AVIA_WEIGHT, Lang.UZ));
                                        List<Price> prices = priceService.getAllPriceByDirectionAndWhere(Direction.AVIA, Where.REGION_CENTER);
                                        StringBuilder sb = sendPrice(prices, Direction.AVIA, Where.REGION_CENTER);
                                        sendKeyboardMessage(chatId, sb.toString(), List.of(List.of(MAIN_MENU)));
                                    }
                                    default -> {
//                                        String[] weightParts = text.split("-");
//                                        if (weightParts.length == 2) {
//                                            try {
//                                                double fromWeight = Double.parseDouble(weightParts[0]);
//                                                double toWeight = Double.parseDouble(weightParts[1]);
//                                                redisService.saveHash(chatId, "admin_set_weight_dto",
//                                                        mapper.writeValueAsString(new WeightDto(fromWeight, toWeight)));
//                                                exe.execute(() -> userService.update(currentUser, Status.PRICE_AVIA_PRICE, Lang.UZ));
//                                                sendKeyboardMessage(chatId,
//                                                        "Endi narx oralig'ini kiriting!\nMasalan (7-7.5) qavslarsiz albatta\nBirinch narxi Toshkent ofisigacha, ikkinchisi Viloyat markazigacha hisoblanadi!",
//                                                        List.of(List.of(MAIN_MENU)));
//                                            } catch (NumberFormatException e) {
//                                                sendSimpleText(chatId, String.format("AVIA uchun og'irlik oralig'i xato kiritildi: %s", text));
//                                            } catch (JsonProcessingException e) {
//                                                logger.info(String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
//                                                sendSimpleText(chatId, String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
//                                            }
//
//                                        } else {
//                                            sendSimpleText(chatId, String.format("AVIA uchun og'irlik oralig'i xato kiritildi: %s", text));
//                                        }
                                    }
                                }
                            }
                        }
                        case PRICE_AVIA_WEIGHT -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        String adminSetDirection = redisService.getHashValue(chatId, "admin_set_direction");
                                        Where where = adminSetDirection.equals("T_O") ? Where.TASHKENT_OFFICE : Where.REGION_CENTER;
                                        List<Price> prices = priceService.getAllPriceByDirectionAndWhere(Direction.AVIA, Where.REGION_CENTER);
                                        StringBuilder sb = sendPrice(prices, Direction.AVIA, where);
                                        sendKeyboardMessage(chatId, sb.toString(), List.of(List.of(MAIN_MENU)));
                                    }
                                    case MAIN_MENU -> {
                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                        sendKeyboardMessage(chatId, propertyConfig.getAdminMainText(), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                                    }
                                    default -> {
                                        String[] weightParts = text.split("-");
                                        if (weightParts.length == 2) {
                                            try {
                                                double fromWeight = Double.parseDouble(weightParts[0]);
                                                double toWeight = Double.parseDouble(weightParts[1]);
                                                redisService.saveHash(chatId, "admin_set_weight_dto", mapper.writeValueAsString(new WeightDto(fromWeight, toWeight)));
                                                exe.execute(() -> userService.update(currentUser, Status.PRICE_AVIA_PRICE, Lang.UZ));
                                                sendKeyboardMessage(chatId, "Endi narxni kiriting! (faqat dollarda)", List.of(List.of(MAIN_MENU)));
                                            } catch (NumberFormatException e) {
                                                sendSimpleText(chatId, String.format("AVIA uchun og'irlik oralig'i xato kiritildi: %s", text));
                                            } catch (JsonProcessingException e) {
                                                logger.info(String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
                                                sendSimpleText(chatId, String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
                                            }

                                        } else {
                                            sendSimpleText(chatId, String.format("AVIA uchun og'irlik oralig'i xato kiritildi: %s", text));
                                        }
                                    }
                                }
                            }
                        }
//                        case PRICE_AUTO -> {
//                            if (message.hasText()) {
//                                String text = message.getText();
//                                switch (text) {
//                                    case "/start" -> {
//                                        List<Price> priceList = priceService.getPrice(Direction.AUTO);
//                                        StringBuilder sb = sendPrice(priceList, Direction.AUTO);
//                                        sendKeyboardMessage(chatId,
//                                                sb.toString(),
//                                                List.of(List.of(MAIN_MENU)));
//                                    }
//                                    case MAIN_MENU -> {
//                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
//                                        sendKeyboardMessage(chatId,
//                                                propertyConfig.getAdminMainText(),
//                                                List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
//                                    }
//                                    default -> {
//                                        String[] weightParts = text.split("-");
//                                        if (weightParts.length == 2) {
//                                            try {
//                                                double fromWeight = Double.parseDouble(weightParts[0]);
//                                                double toWeight = Double.parseDouble(weightParts[1]);
//                                                redisService.saveHash(chatId, "admin_set_weight_dto",
//                                                        mapper.writeValueAsString(new WeightDto(fromWeight, toWeight)));
//                                                exe.execute(() -> userService.update(currentUser, Status.PRICE_AUTO_PRICE, Lang.UZ));
//                                                sendKeyboardMessage(chatId,
//                                                        "Endi narx oralig'ini kiriting!\nMasalan (7-7.5) qavslarsiz albatta\nBirinch narxi Toshkent ofisigacha, ikkinchisi Viloyat markazigacha hisoblanadi!",
//                                                        List.of(List.of(MAIN_MENU)));
//                                            } catch (NumberFormatException e) {
//                                                sendSimpleText(chatId, String.format("AVTO uchun og'irlik oralig'i xato kiritildi: %s", text));
//                                            } catch (JsonProcessingException e) {
//                                                logger.info(String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
//                                                sendSimpleText(chatId, String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
//                                            }
//
//                                        } else {
//                                            sendSimpleText(chatId, String.format("AVTO uchun og'irlik oralig'i xato kiritildi: %s", text));
//                                        }
//                                    }
//                                }
//                            }
//                        }
                        case PRICE_AVIA_PRICE -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        sendKeyboardMessage(chatId, "Endi narxni kiriting! (faqat dollarda)", List.of(List.of(MAIN_MENU)));
                                    }
                                    case MAIN_MENU -> {
                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                        sendKeyboardMessage(chatId, propertyConfig.getAdminMainText(), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                                    }
                                    default -> {
                                        try {
                                            double price = Double.parseDouble(text);
                                            WeightDto weightDto = mapper.readValue(redisService.getHashValue(chatId, "admin_set_weight_dto"), WeightDto.class);
                                            Where where = redisService.getHashValue(chatId, "admin_set_direction").equals("T_O") ? Where.TASHKENT_OFFICE : Where.REGION_CENTER;
                                            Optional<Price> optionalPrice = priceService.setPrice(Direction.AVIA, where, weightDto, price);
                                            if (optionalPrice.isPresent()) {
                                                exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                                Price savedPrice = optionalPrice.get();
                                                sendKeyboardMessage(chatId, String.format("""
                                                        AVIA yo'nalishiga yangi tarif qo'shildi!
                                                        %s gacha %s kgdan %s kggacha %s $ + %s so'm(dostavka uchun)
                                                        """, savedPrice.getWhere().equals(Where.TASHKENT_OFFICE) ? "Toshkent ofisgacha" : "Viloyat markazigacha", savedPrice.getFrom(), savedPrice.getTo(), savedPrice.getPrice(), savedPrice.getExtraPaymentUZS()), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                                            } else {
                                                sendSimpleText(chatId, String.format("AVIA uchun narx oralig'i xato kiritildi: %s", text));
                                            }
                                        } catch (NumberFormatException e) {
                                            sendSimpleText(chatId, String.format("AVIA uchun narx oralig'i xato kiritildi: %s", text));
                                        } catch (JsonProcessingException e) {
                                            logger.info(String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
                                            sendSimpleText(chatId, String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
                                        }
                                    }
                                }
                            }
                        }
//                        case PRICE_AUTO_PRICE -> {
//                            if (message.hasText()) {
//                                String text = message.getText();
//                                switch (text) {
//                                    case "/start" -> {
//                                        sendKeyboardMessage(chatId,
//                                                "Endi narx oralig'ini kiriting!\nMasalan (7-7.5) qavslarsiz albatta\nBirinch narxi Toshkent ofisigacha, ikkinchisi Viloyat markazigacha hisoblanadi!",
//                                                List.of(List.of(MAIN_MENU)));
//                                    }
//                                    case MAIN_MENU -> {
//                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
//                                        sendKeyboardMessage(chatId,
//                                                propertyConfig.getAdminMainText(),
//                                                List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
//                                    }
//                                    default -> {
//                                        String[] priceParts = text.split("-");
//                                        if (priceParts.length == 2) {
//                                            try {
//                                                double toTashkent = Double.parseDouble(priceParts[0]);
//                                                double toRegion = Double.parseDouble(priceParts[1]);
//                                                PriceDto priceDto = new PriceDto(toTashkent, toRegion);
//                                                WeightDto weightDto = mapper.readValue(redisService.getHashValue(chatId, "admin_set_weight_dto"), WeightDto.class);
//                                                Optional<Price> optionalPrice = priceService.setPrice(Direction.AVIA, weightDto, priceDto);
//                                                if (optionalPrice.isPresent()) {
//                                                    exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
//                                                    Price price = optionalPrice.get();
//                                                    sendKeyboardMessage(chatId,
//                                                            String.format("AVTO yo'nalishiga yangi tarif qo'shildi!\n\n%s kgdan %s kggacha Toshkent ofisigacha %s $, viloyat markazigacha %s $\n",
//                                                                    price.getFrom(), price.getTo(), price.getToTashkentOffice(), price.getToRegionCenter()),
//                                                            List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
//                                                } else {
//                                                    sendSimpleText(chatId, String.format("AVTO uchun narx oralig'i xato kiritildi: %s", text));
//                                                }
//                                            } catch (NumberFormatException e) {
//                                                sendSimpleText(chatId, String.format("AVTO uchun narx oralig'i xato kiritildi: %s", text));
//                                            } catch (JsonProcessingException e) {
//                                                logger.info(String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
//                                                sendSimpleText(chatId, String.format("Unknown error occured while saving to redis: %s", e.getMessage()));
//                                            }
//                                        } else {
//                                            sendSimpleText(chatId, String.format("AVTO uchun narx oralig'i xato kiritildi: %s", text));
//                                        }
//                                    }
//                                }
//                            }
//                        }
                        default -> {
                            exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                            sendKeyboardMessage(chatId, propertyConfig.getAdminMainText(), List.of(List.of(SET_CURRENCY), List.of(SET_PRICE)));
                        }
                    }
                }
                case CLIENT -> {
                    switch (currentUser.getLang()) {
                        case NONE -> {
                            if (Objects.requireNonNull(currentUser.getStatus()) == Status.LANG) {
                                if (message.hasText()) {
                                    String text = message.getText();
                                    switch (text) {
                                        case "/start":
                                            sendKeyboardMessage(chatId, propertyConfig.getChooseLang(), List.of(List.of(UZ), List.of(RU), List.of(EN)));

                                            break;
                                        case UZ:
                                            boolean checkSubscriptionUz = checkSubscription(chatId);
                                            if (checkSubscriptionUz) {
                                                backToMainUz(currentUser);
                                            } else {
                                                exe.execute(() -> userService.update(currentUser, Status.JOIN_CHANNEL, Lang.UZ));
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getUzInit(), MAIN_CHANNEL_URL), List.of(List.of(UZ_CHECK_SUBSCRIPTION)));
                                            }
                                            break;
                                        case RU:
                                            boolean checkSubscriptionRu = checkSubscription(chatId);
                                            if (checkSubscriptionRu) {
                                                backToMainRu(currentUser);
                                            } else {
                                                exe.execute(() -> userService.update(currentUser, Status.JOIN_CHANNEL, Lang.RU));
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getRuInit(), MAIN_CHANNEL_URL), List.of(List.of(RU_CHECK_SUBSCRIPTION)));
                                            }

                                            break;
                                        case EN:
                                            boolean checkSubscriptionEn = checkSubscription(chatId);
                                            if (checkSubscriptionEn) {
                                                backToMainEn(currentUser);
                                            } else {
                                                exe.execute(() -> userService.update(currentUser, Status.JOIN_CHANNEL, Lang.EN));
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getEnInit(), MAIN_CHANNEL_URL), List.of(List.of(EN_CHECK_SUBSCRIPTION)));
                                            }
                                            break;
                                        default:
                                            break;
                                    }
                                }
                            }
                        }
                        case UZ -> {
                            switch (currentUser.getStatus()) {
                                case JOIN_CHANNEL -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            boolean checkSubscription = checkSubscription(chatId);
                                            if (checkSubscription) {
                                                backToMainUz(currentUser);
                                            } else {
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getUzInit(), MAIN_CHANNEL_URL), List.of(List.of(UZ_CHECK_SUBSCRIPTION)));
                                            }
                                        } else if (text.equals(UZ_CHECK_SUBSCRIPTION)) {
                                            boolean checkSubscription = checkSubscription(chatId);
                                            if (checkSubscription) {
                                                backToMainUz(currentUser);
                                            } else {
                                                sendSimpleText(chatId, propertyConfig.getUzJoinError());
                                            }
                                        } else {
                                            logger.info("Join channel: {}", text);
                                        }
                                    }
                                }
                                case MAIN -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> sendMainMenuUz(chatId);
                                            case UZ_ABOUT -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_ABOUT_INFO), List.of(UZ_ABOUT_SERVICES), List.of(UZ_ABOUT_VIDEOS), List.of(UZ_ABOUT_CONTACT), List.of(UZ_BACK)));
                                            }
                                            case UZ_CALCULATOR -> {
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzCalculatorText(), List.of(List.of(UZ_CALCULATOR_AUTO, UZ_CALCULATOR_AVIA), List.of(UZ_BACK)));
                                            }
                                            case UZ_CHECK -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_SEARCH_CARGO), List.of(UZ_SEARCH_TREK), List.of(UZ_BACK)));
                                            }
                                            case UZ_CHECK_PHOTO -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH_PHOTO, Lang.UZ));
                                                sendBotPartyDtoS(chatId, currentUser.getLang());
                                            }
                                            case UZ_REGISTRATION -> {
                                                if (currentUser.isRegistered()) {
                                                    sendSimpleTextWithHtml(chatId, String.format(currentUser.getLang().equals(Lang.UZ) ? propertyConfig.getUzRegistrationWarehouseInfo() : (currentUser.getLang().equals(Lang.RU) ? propertyConfig.getRuRegistrationWarehouseInfo() : propertyConfig.getEnRegistrationWarehouseInfo()), currentUser.getAviaCargoId(), currentUser.getAviaCargoId(), currentUser.getAviaCargoId(), currentUser.getAutoCargoId(), currentUser.getAutoCargoId(), currentUser.getAutoCargoId()));
                                                } else {
                                                    exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_NAME, Lang.UZ));
                                                    sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationName(), List.of(List.of(UZ_BACK)));
                                                }
                                            }
                                            case UZ_SETTINGS -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SETTINGS, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzChooseLang(), List.of(List.of(UZ), List.of(RU), List.of(EN)));
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case ABOUT -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_ABOUT_INFO), List.of(UZ_ABOUT_SERVICES), List.of(UZ_ABOUT_VIDEOS), List.of(UZ_BACK)));
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            case UZ_ABOUT_INFO ->
                                                    sendPhotoWithCaption(chatId, propertyConfig.getUzAboutAboutFileId(), propertyConfig.getUzAboutAboutCaption());
                                            case UZ_ABOUT_SERVICES -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT_SERVICE, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_ABOUT_SERVICES_AVIA), List.of(UZ_ABOUT_SERVICES_AUTO), List.of(UZ_BACK)));
                                            }
                                            case UZ_ABOUT_VIDEOS -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT_VIDEO, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_ABOUT_VIDEOS_USE), List.of(UZ_ABOUT_VIDEOS_CHECK), List.of(UZ_ABOUT_VIDEOS_CHINA_PROG), List.of(UZ_BACK)));
                                            }
                                            case UZ_ABOUT_CONTACT -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getUzAboutContactFileId(), propertyConfig.getUzAboutContactCaption());
                                                SendLocation sendLocation = new SendLocation();
                                                sendLocation.setChatId(chatId);
                                                sendLocation.setLongitude(Double.valueOf(propertyConfig.getUzAboutContactLocationLongitude()));
                                                sendLocation.setLatitude(Double.valueOf(propertyConfig.getUzAboutContactLocationLatitude()));
                                                try {
                                                    execute(sendLocation);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                        }
                                    }
                                }
                                case ABOUT_SERVICE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_ABOUT_SERVICES_AVIA), List.of(UZ_ABOUT_SERVICES_AUTO), List.of(UZ_BACK)));
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            case UZ_ABOUT_SERVICES_AVIA -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getUzAboutServicesAviaFileId(), propertyConfig.getUzAboutServicesAviaCaption());
                                            }
                                            case UZ_ABOUT_SERVICES_AUTO -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getUzAboutServicesAutoFileId(), propertyConfig.getUzAboutServicesAutoCaption());
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case ABOUT_VIDEO -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_ABOUT_VIDEOS_USE), List.of(UZ_ABOUT_VIDEOS_CHECK), List.of(UZ_ABOUT_VIDEOS_CHINA_PROG), List.of(UZ_BACK)));
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            case UZ_ABOUT_VIDEOS_USE -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getUzAboutVideosUseFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            case UZ_ABOUT_VIDEOS_CHECK -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getUzAboutVideosCheckFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            case UZ_ABOUT_VIDEOS_CHINA_PROG -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getUzAboutVideosChinaProgFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case CALCULATOR -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getUzCalculatorText(), List.of(List.of(UZ_CALCULATOR_AUTO, UZ_CALCULATOR_AVIA), List.of(UZ_BACK)));
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            case UZ_CALCULATOR_AUTO -> {
                                                redisService.saveHash(chatId, "calculator_type", "auto");
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR_PRICE, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzCalculatorText2(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_CALCULATOR_AVIA -> {
                                                redisService.saveHash(chatId, "calculator_type", "avia");
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR_PRICE, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzCalculatorText2(), List.of(List.of(UZ_BACK)));
                                            }
                                        }
                                    }
                                }
                                case CALCULATOR_PRICE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start", UZ_BACK -> {
                                                backToMainUz(currentUser);
                                            }
                                            default -> {
                                                try {
                                                    BigDecimal kg = BigDecimal.valueOf(Double.parseDouble(text));
                                                    String calculatorType = redisService.getHashValue(chatId, "calculator_type");
                                                    BigDecimal totalToTashkent = BigDecimal.ZERO;
                                                    BigDecimal totalToRegionCenter = BigDecimal.ZERO;
                                                    Optional<Currency> optionalCurrency = currencyService.getCurrency();
                                                    BigDecimal c = BigDecimal.ZERO;
                                                    if (optionalCurrency.isPresent()) {
                                                        c = optionalCurrency.get().getValue();
                                                    }

                                                    if (calculatorType.equals("avia")) {
                                                        Optional<Price> optionalPriceOffice = priceService.getPrice(Direction.AVIA, Where.TASHKENT_OFFICE, kg);
                                                        if (optionalPriceOffice.isPresent()) {
                                                            Price price = optionalPriceOffice.get();
                                                            totalToTashkent = kg.multiply(price.getPrice()).multiply(c).add(price.getExtraPaymentUZS());
                                                        }

                                                        Optional<Price> optionalPriceRegion = priceService.getPrice(Direction.AVIA, Where.REGION_CENTER, kg);
                                                        if (optionalPriceRegion.isPresent()) {
                                                            Price price = optionalPriceRegion.get();
                                                            totalToRegionCenter = kg.multiply(price.getPrice()).multiply(c).add(price.getExtraPaymentUZS());
                                                        }

                                                    } else if (calculatorType.equals("auto")) {
                                                        Optional<Price> optionalPriceOffice = priceService.getPrice(Direction.AUTO, Where.TASHKENT_OFFICE, kg);
                                                        if (optionalPriceOffice.isPresent()) {
                                                            Price price = optionalPriceOffice.get();
                                                            totalToTashkent = kg.multiply(price.getPrice()).add(price.getExtraPaymentUZS());
                                                        }

                                                        Optional<Price> optionalPriceRegion = priceService.getPrice(Direction.AUTO, Where.REGION_CENTER, kg);
                                                        if (optionalPriceRegion.isPresent()) {
                                                            Price price = optionalPriceRegion.get();
                                                            totalToRegionCenter = kg.multiply(price.getPrice()).add(price.getExtraPaymentUZS());
                                                        }
                                                    }
                                                    sendSimpleText(chatId, String.format(propertyConfig.getUzCalculatorResultText(), kg, calculatorType, totalToTashkent.doubleValue(), totalToRegionCenter.doubleValue()));
                                                } catch (NumberFormatException e) {
                                                    sendSimpleText(chatId, propertyConfig.getUzCalculatorErrorText());
                                                }
                                            }
                                        }
                                    }
                                }
                                case SEARCH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getUzChooseMenu(), List.of(List.of(UZ_SEARCH_CARGO), List.of(UZ_SEARCH_TREK), List.of(UZ_BACK)));
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            case UZ_SEARCH_CARGO -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH_CARGO, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzSearchCargo(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_SEARCH_TREK -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH_TREK, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzSearchTrek(), List.of(List.of(UZ_BACK)));
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case SEARCH_CARGO -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getUzSearchCargo(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> sendCargoRequestToBackend(chatId, text);
                                        }
                                    }
                                }
                                case SEARCH_TREK -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getUzSearchTrek(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> sendTrekRequestToBackend(chatId, text);
                                        }
                                    }
                                }
                                case SEARCH_PHOTO -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendBotPartyDtoS(chatId, currentUser.getLang());
                                            }
                                            case UZ_BACK -> {
                                                backToMainUz(currentUser);
                                            }
                                            default -> {
                                                boolean match = botPartyService.getAllParties().stream().anyMatch(botPartyDto -> botPartyDto.getName().equals(text));
                                                if (match) {
                                                    redisService.saveHash(chatId, "search_photo_party_name", text);
                                                    exe.execute(() -> userService.update(currentUser, Status.SEARCH_PHOTO_CARGO_ID, Lang.UZ));
                                                    if (currentUser.isRegistered()) {
//                                                        send request
                                                        photoSearchRequestService.send(currentUser, redisService.getHashValue(chatId, "search_photo_party_name"), currentUser.getAviaCargoId());
//                                                        need to add avto cargo id

                                                    } else {
                                                        sendKeyboardMessage(chatId, "Cargo ID ni kiriting!", List.of(List.of(UZ_BACK)));
                                                    }
                                                } else {
                                                    sendSimpleText(chatId, "Partiya topilmadi!");
                                                }
                                            }
                                        }
                                    }
                                }
                                case SEARCH_PHOTO_CARGO_ID -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, "Cargo ID ni kiriting!", List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_BACK -> {
                                                backToMainUz(currentUser);
                                            }
                                            default -> {
//                                                send request
                                                photoSearchRequestService.send(currentUser, redisService.getHashValue(chatId, "search_photo_party_name"), text);
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_NAME -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationName(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_name", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PHONE, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationPhone(), List.of(List.of(UZ_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PHONE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationPhone(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_phone", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_SERIES, Lang.UZ));
                                                sendPhotoWithCaption(chatId, propertyConfig.getPassportSeriesFileId(), propertyConfig.getUzRegistrationPassportSeries());
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_SERIES -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getPassportSeriesFileId(), propertyConfig.getUzRegistrationPassportSeries());
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_passport_series", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PINFL, Lang.UZ));
                                                sendPhotoWithCaption(chatId, propertyConfig.getPinflFileId(), propertyConfig.getUzRegistrationPinfl());
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PINFL -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getPinflFileId(), propertyConfig.getUzRegistrationPinfl());
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_pinfl", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_DATE_OF_BIRTH, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationDateOfBirth(), List.of(List.of(UZ_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_DATE_OF_BIRTH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationDateOfBirth(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_date_of_birth", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_ADDRESS, Lang.UZ));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationAddress(), List.of(List.of(UZ_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_ADDRESS -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationAddress(), List.of(List.of(UZ_BACK)));
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_address", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_BRANCH, Lang.UZ));
                                                List<List<String>> regionNames = getRegionNames(Lang.UZ);
                                                regionNames.add(List.of(UZ_BACK));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationBranch(), regionNames);
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_BRANCH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                List<List<String>> regionNames = getRegionNames(Lang.UZ);
                                                regionNames.add(List.of(UZ_BACK));
                                                sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationBranch(), regionNames);
                                            }
                                            case UZ_BACK -> backToMainUz(currentUser);
                                            default -> {
                                                Optional<Region> optionalRegion = parseRegion(text, Lang.UZ);
                                                if (optionalRegion.isPresent()) {
                                                    Region region = optionalRegion.get();
                                                    redisService.saveHash(chatId, "registration_branch", region.name());
                                                    exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_FRONT, Lang.UZ));
                                                    sendPhoto(chatId, propertyConfig.getPassportFrontFileId());
                                                    sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationPassport(), List.of(List.of(UZ_BACK)));
                                                }
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_FRONT -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            sendPhoto(chatId, propertyConfig.getPassportFrontFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationPassport(), List.of(List.of(UZ_BACK)));
                                        } else if (text.equals(UZ_BACK)) {
                                            backToMainUz(currentUser);
                                        } else {
//                                    code here
                                        }
                                    } else if (message.hasPhoto()) {
                                        List<PhotoSize> photo = message.getPhoto();
                                        if (!photo.isEmpty()) {
                                            String fileId = photo.getFirst().getFileId();
                                            redisService.saveHash(chatId, "registration_passport_front_file_id", fileId);
                                            exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_BACK, Lang.UZ));
                                            sendPhoto(chatId, propertyConfig.getPassportBackFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationPassportBack(), List.of(List.of(UZ_BACK)));
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_BACK -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            sendPhoto(chatId, propertyConfig.getPassportBackFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationPassportBack(), List.of(List.of(UZ_BACK)));
                                        } else if (text.equals(UZ_BACK)) {
                                            backToMainUz(currentUser);
                                        } else {
//                                    code here
                                        }
                                    } else if (message.hasPhoto()) {
                                        List<PhotoSize> photo = message.getPhoto();
                                        if (!photo.isEmpty()) {
                                            String fileId = photo.getFirst().getFileId();
                                            redisService.saveHash(chatId, "registration_passport_back_file_id", fileId);
                                            exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_CONFIRM, Lang.UZ));
                                            sendPhoto(chatId, redisService.getHashValue(chatId, "registration_passport_front_file_id"));
                                            sendRegistrationConfirmationWithPhotoBack(chatId, Lang.UZ);
                                            sendKeyboardMessage(chatId, propertyConfig.getUzRegistrationConfirm(), List.of(List.of(UZ_CONFIRM), List.of(UZ_BACK)));
                                        }
                                    }
                                }
                                case REGISTRATION_CONFIRM -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start", UZ_BACK -> {
                                                backToMainUz(currentUser);
                                            }
                                            case UZ_CONFIRM -> {
                                                long savedRequestId = sendRegistrationDetailsToChannel(currentUser, REGISTER_CHANNEL_ID);
                                                exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getUzRegistrationMessage(), savedRequestId), List.of(List.of(UZ_CHECK), List.of(UZ_REGISTRATION), List.of(UZ_SETTINGS)));
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case SETTINGS -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getUzChooseLang(), List.of(List.of(UZ), List.of(RU), List.of(EN)));
                                            }
                                            case UZ -> backToMainUz(currentUser);
                                            case RU -> backToMainRu(currentUser);
                                            case EN -> backToMainEn(currentUser);
                                            default -> {

                                            }
                                        }
                                    }
                                }
                            }
                        }
                        case RU -> {
                            switch (currentUser.getStatus()) {
                                case JOIN_CHANNEL -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            boolean checkSubscription = checkSubscription(chatId);
                                            if (checkSubscription) {
                                                backToMainRu(currentUser);
                                            } else {
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getRuInit(), MAIN_CHANNEL_URL), List.of(List.of(RU_CHECK_SUBSCRIPTION)));
                                            }
                                        } else if (text.equals(RU_CHECK_SUBSCRIPTION)) {
                                            boolean checkSubscription = checkSubscription(chatId);
                                            if (checkSubscription) {
                                                backToMainRu(currentUser);
                                            } else {
                                                sendSimpleText(chatId, propertyConfig.getRuJoinError());
                                            }
                                        } else {
                                            logger.info("Join channel: {}", text);
                                        }
                                    }
                                }
                                case MAIN -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> sendMainMenuRu(chatId);
                                            case RU_ABOUT -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_ABOUT_INFO), List.of(RU_ABOUT_SERVICES), List.of(RU_ABOUT_VIDEOS), List.of(RU_ABOUT_CONTACT), List.of(RU_BACK)));
                                            }
                                            case RU_CALCULATOR -> {
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuCalculatorText(), List.of(List.of(RU_CALCULATOR_AUTO, RU_CALCULATOR_AVIA), List.of(RU_BACK)));
                                            }
                                            case RU_CHECK -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_SEARCH_CARGO), List.of(RU_SEARCH_TREK), List.of(RU_BACK)));
                                            }
                                            case RU_REGISTRATION -> {
                                                if (currentUser.isRegistered()) {
                                                    sendSimpleTextWithHtml(chatId, String.format(currentUser.getLang().equals(Lang.UZ) ? propertyConfig.getUzRegistrationWarehouseInfo() : (currentUser.getLang().equals(Lang.RU) ? propertyConfig.getRuRegistrationWarehouseInfo() : propertyConfig.getEnRegistrationWarehouseInfo()), currentUser.getAviaCargoId(), currentUser.getAviaCargoId(), currentUser.getAviaCargoId(), currentUser.getAutoCargoId(), currentUser.getAutoCargoId(), currentUser.getAutoCargoId()));
                                                } else {
                                                    exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_NAME, Lang.RU));
                                                    sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationName(), List.of(List.of(RU_BACK)));
                                                }
                                            }
                                            case RU_SETTINGS -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SETTINGS, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuChooseLang(), List.of(List.of(UZ), List.of(RU), List.of(EN)));
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case ABOUT -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_ABOUT_INFO), List.of(RU_ABOUT_SERVICES), List.of(RU_ABOUT_VIDEOS), List.of(RU_BACK)));
                                            case RU_BACK -> backToMainRu(currentUser);
                                            case RU_ABOUT_INFO ->
                                                    sendPhotoWithCaption(chatId, propertyConfig.getRuAboutAboutFileId(), propertyConfig.getRuAboutAboutCaption());
                                            case RU_ABOUT_SERVICES -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT_SERVICE, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_ABOUT_SERVICES_AVIA), List.of(RU_ABOUT_SERVICES_AUTO), List.of(RU_BACK)));
                                            }
                                            case RU_ABOUT_VIDEOS -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT_VIDEO, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_ABOUT_VIDEOS_USE), List.of(RU_ABOUT_VIDEOS_CHECK), List.of(RU_ABOUT_VIDEOS_CHINA_PROG), List.of(RU_BACK)));
                                            }
                                            case RU_ABOUT_CONTACT -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getRuAboutContactFileId(), propertyConfig.getRuAboutContactCaption());
                                                SendLocation sendLocation = new SendLocation();
                                                sendLocation.setChatId(chatId);
                                                sendLocation.setLongitude(Double.valueOf(propertyConfig.getRuAboutContactLocationLongitude()));
                                                sendLocation.setLatitude(Double.valueOf(propertyConfig.getRuAboutContactLocationLatitude()));
                                                try {
                                                    execute(sendLocation);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                        }
                                    }
                                }
                                case ABOUT_SERVICE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_ABOUT_SERVICES_AVIA), List.of(RU_ABOUT_SERVICES_AUTO), List.of(RU_BACK)));
                                            case RU_BACK -> backToMainRu(currentUser);
                                            case RU_ABOUT_SERVICES_AVIA -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getRuAboutServicesAviaFileId(), propertyConfig.getRuAboutServicesAviaCaption());
                                            }
                                            case RU_ABOUT_SERVICES_AUTO -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getRuAboutServicesAutoFileId(), propertyConfig.getRuAboutServicesAutoCaption());
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case ABOUT_VIDEO -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_ABOUT_VIDEOS_USE), List.of(RU_ABOUT_VIDEOS_CHECK), List.of(RU_ABOUT_VIDEOS_CHINA_PROG), List.of(RU_BACK)));
                                            case RU_BACK -> backToMainRu(currentUser);
                                            case RU_ABOUT_VIDEOS_USE -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getRuAboutVideosUseFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            case RU_ABOUT_VIDEOS_CHECK -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getRuAboutVideosCheckFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            case RU_ABOUT_VIDEOS_CHINA_PROG -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getRuAboutVideosChinaProgFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case CALCULATOR -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getRuCalculatorText(), List.of(List.of(RU_CALCULATOR_AUTO, RU_CALCULATOR_AVIA), List.of(RU_BACK)));
                                            case RU_BACK -> backToMainRu(currentUser);
                                            case RU_CALCULATOR_AUTO -> {
                                                redisService.saveHash(chatId, "calculator_type", "auto");
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR_PRICE, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuCalculatorText2(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_CALCULATOR_AVIA -> {
                                                redisService.saveHash(chatId, "calculator_type", "avia");
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR_PRICE, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuCalculatorText2(), List.of(List.of(RU_BACK)));
                                            }
                                        }
                                    }
                                }
                                case CALCULATOR_PRICE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start", RU_BACK -> {
                                                backToMainRu(currentUser);
                                            }
                                            default -> {
                                                try {
                                                    BigDecimal kg = BigDecimal.valueOf(Double.parseDouble(text));
                                                    String calculatorType = redisService.getHashValue(chatId, "calculator_type");
                                                    BigDecimal totalToTashkent = BigDecimal.ZERO;
                                                    BigDecimal totalToRegionCenter = BigDecimal.ZERO;
//                                                    Optional<User> optionalUser = userService.findByChatId(chatId);
                                                    Optional<Currency> optionalCurrency = currencyService.getCurrency();
                                                    BigDecimal c = BigDecimal.ZERO;
                                                    if (optionalCurrency.isPresent()) {
                                                        c = optionalCurrency.get().getValue();
                                                    }

                                                    if (calculatorType.equals("avia")) {
                                                        Optional<Price> optionalPriceOffice = priceService.getPrice(Direction.AVIA, Where.TASHKENT_OFFICE, kg);
                                                        if (optionalPriceOffice.isPresent()) {
                                                            logger.info("Optional office price exist");
                                                            Price price = optionalPriceOffice.get();
                                                            totalToTashkent = kg.multiply(price.getPrice()).multiply(c).add(price.getExtraPaymentUZS());
                                                        }

                                                        Optional<Price> optionalPriceRegion = priceService.getPrice(Direction.AVIA, Where.REGION_CENTER, kg);
                                                        if (optionalPriceRegion.isPresent()) {
                                                            logger.info("Optional region center exist");
                                                            Price price = optionalPriceRegion.get();
                                                            totalToRegionCenter = kg.multiply(price.getPrice()).multiply(c).add(price.getExtraPaymentUZS());
                                                        }

                                                    } else if (calculatorType.equals("auto")) {
                                                        Optional<Price> optionalPriceOffice = priceService.getPrice(Direction.AUTO, Where.TASHKENT_OFFICE, kg);
                                                        if (optionalPriceOffice.isPresent()) {
                                                            Price price = optionalPriceOffice.get();
                                                            totalToTashkent = kg.multiply(price.getPrice()).add(price.getExtraPaymentUZS());
                                                        }

                                                        Optional<Price> optionalPriceRegion = priceService.getPrice(Direction.AUTO, Where.REGION_CENTER, kg);
                                                        if (optionalPriceRegion.isPresent()) {
                                                            Price price = optionalPriceRegion.get();
                                                            totalToRegionCenter = kg.multiply(price.getPrice()).add(price.getExtraPaymentUZS());
                                                        }
                                                    }
                                                    sendSimpleText(chatId, String.format(propertyConfig.getRuCalculatorResultText(), kg, calculatorType, totalToTashkent.doubleValue(), totalToRegionCenter.doubleValue()));
                                                } catch (NumberFormatException e) {
//                                                    code here
                                                    sendSimpleText(chatId, propertyConfig.getRuCalculatorErrorText());
                                                }
                                            }
                                        }
                                    }
                                }
                                case SEARCH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getRuChooseMenu(), List.of(List.of(RU_SEARCH_CARGO), List.of(RU_SEARCH_TREK), List.of(RU_BACK)));
                                            case RU_BACK -> backToMainRu(currentUser);
                                            case RU_SEARCH_CARGO -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH_CARGO, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuSearchCargo(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_SEARCH_TREK -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH_TREK, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuSearchTrek(), List.of(List.of(RU_BACK)));
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case SEARCH_CARGO -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getRuSearchCargo(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> sendCargoRequestToBackend(chatId, text);
                                        }
                                    }
                                }
                                case SEARCH_TREK -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getRuSearchTrek(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> sendTrekRequestToBackend(chatId, text);
                                        }
                                    }
                                }
                                case REGISTRATION_NAME -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationName(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_name", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PHONE, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationPhone(), List.of(List.of(RU_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PHONE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationPhone(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_phone", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_SERIES, Lang.RU));
                                                sendPhotoWithCaption(chatId, propertyConfig.getPassportSeriesFileId(), propertyConfig.getRuRegistrationPassportSeries());
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_SERIES -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getPassportSeriesFileId(), propertyConfig.getRuRegistrationPassportSeries());
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_passport_series", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PINFL, Lang.RU));
                                                sendPhotoWithCaption(chatId, propertyConfig.getPinflFileId(), propertyConfig.getRuRegistrationPinfl());
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PINFL -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getPinflFileId(), propertyConfig.getRuRegistrationPinfl());
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_pinfl", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_DATE_OF_BIRTH, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationDateOfBirth(), List.of(List.of(RU_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_DATE_OF_BIRTH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationDateOfBirth(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_date_of_birth", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_ADDRESS, Lang.RU));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationAddress(), List.of(List.of(RU_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_ADDRESS -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationAddress(), List.of(List.of(RU_BACK)));
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_address", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_BRANCH, Lang.RU));
                                                List<List<String>> regionNames = getRegionNames(Lang.RU);
                                                regionNames.add(List.of(RU_BACK));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationBranch(), regionNames);
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_BRANCH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                List<List<String>> regionNames = getRegionNames(Lang.RU);
                                                regionNames.add(List.of(RU_BACK));
                                                sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationBranch(), regionNames);
                                            }
                                            case RU_BACK -> backToMainRu(currentUser);
                                            default -> {
                                                Optional<Region> optionalRegion = parseRegion(text, Lang.RU);
                                                if (optionalRegion.isPresent()) {
                                                    Region region = optionalRegion.get();
                                                    redisService.saveHash(chatId, "registration_branch", region.name());
                                                    exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_FRONT, Lang.RU));
                                                    sendPhoto(chatId, propertyConfig.getPassportFrontFileId());
                                                    sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationPassport(), List.of(List.of(RU_BACK)));
                                                }
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_FRONT -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            sendPhoto(chatId, propertyConfig.getPassportFrontFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationPassport(), List.of(List.of(RU_BACK)));
                                        } else if (text.equals(RU_BACK)) {
                                            backToMainRu(currentUser);
                                        } else {
//                                    code here
                                        }
                                    } else if (message.hasPhoto()) {
                                        List<PhotoSize> photo = message.getPhoto();
                                        if (!photo.isEmpty()) {
                                            String fileId = photo.getFirst().getFileId();
                                            redisService.saveHash(chatId, "registration_passport_front_file_id", fileId);
                                            exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_BACK, Lang.RU));
                                            sendPhoto(chatId, propertyConfig.getPassportBackFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationPassportBack(), List.of(List.of(RU_BACK)));
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_BACK -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            sendPhoto(chatId, propertyConfig.getPassportBackFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationPassportBack(), List.of(List.of(RU_BACK)));
                                        } else if (text.equals(RU_BACK)) {
                                            backToMainRu(currentUser);
                                        } else {
//                                    code here
                                        }
                                    } else if (message.hasPhoto()) {
                                        List<PhotoSize> photo = message.getPhoto();
                                        if (!photo.isEmpty()) {
                                            String fileId = photo.getFirst().getFileId();
                                            redisService.saveHash(chatId, "registration_passport_back_file_id", fileId);
                                            exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_CONFIRM, Lang.RU));
                                            sendPhoto(chatId, redisService.getHashValue(chatId, "registration_passport_front_file_id"));
                                            sendRegistrationConfirmationWithPhotoBack(chatId, Lang.RU);
                                            sendKeyboardMessage(chatId, propertyConfig.getRuRegistrationConfirm(), List.of(List.of(RU_CONFIRM), List.of(RU_BACK)));
                                        }
                                    }
                                }
                                case REGISTRATION_CONFIRM -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start", RU_BACK -> backToMainRu(currentUser);
                                            case RU_CONFIRM -> {
                                                long savedRequestId = sendRegistrationDetailsToChannel(currentUser, REGISTER_CHANNEL_ID);
                                                exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.RU));
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getRuRegistrationMessage(), savedRequestId), List.of(List.of(RU_CHECK), List.of(RU_REGISTRATION), List.of(RU_SETTINGS)));

                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case SETTINGS -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getRuChooseLang(), List.of(List.of(UZ), List.of(RU), List.of(EN)));
                                            }
                                            case UZ -> backToMainUz(currentUser);
                                            case RU -> backToMainRu(currentUser);
                                            case EN -> backToMainEn(currentUser);
                                            default -> {

                                            }
                                        }
                                    }
                                }
                            }
                        }
                        case EN -> {
                            switch (currentUser.getStatus()) {
                                case JOIN_CHANNEL -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            boolean checkSubscription = checkSubscription(chatId);
                                            if (checkSubscription) {
                                                backToMainEn(currentUser);
                                            } else {
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getEnInit(), MAIN_CHANNEL_URL), List.of(List.of(EN_CHECK_SUBSCRIPTION)));
                                            }
                                        } else if (text.equals(EN_CHECK_SUBSCRIPTION)) {
                                            boolean checkSubscription = checkSubscription(chatId);
                                            if (checkSubscription) {
                                                backToMainEn(currentUser);
                                            } else {
                                                sendSimpleText(chatId, propertyConfig.getEnJoinError());
                                            }
                                        } else {
                                            logger.info("Join channel: {}", text);
                                        }
                                    }
                                }
                                case MAIN -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> sendMainMenuEn(chatId);
                                            case EN_ABOUT -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_ABOUT_INFO), List.of(EN_ABOUT_SERVICES), List.of(EN_ABOUT_VIDEOS), List.of(EN_ABOUT_CONTACT), List.of(EN_BACK)));
                                            }
                                            case EN_CALCULATOR -> {
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnCalculatorText(), List.of(List.of(EN_CALCULATOR_AUTO, EN_CALCULATOR_AVIA), List.of(EN_BACK)));
                                            }
                                            case EN_CHECK -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_SEARCH_CARGO), List.of(EN_SEARCH_TREK), List.of(EN_BACK)));
                                            }
                                            case EN_REGISTRATION -> {
                                                if (currentUser.isRegistered()) {
                                                    sendSimpleTextWithHtml(chatId, String.format(currentUser.getLang().equals(Lang.UZ) ? propertyConfig.getUzRegistrationWarehouseInfo() : (currentUser.getLang().equals(Lang.RU) ? propertyConfig.getRuRegistrationWarehouseInfo() : propertyConfig.getEnRegistrationWarehouseInfo()), currentUser.getAviaCargoId(), currentUser.getAviaCargoId(), currentUser.getAviaCargoId(), currentUser.getAutoCargoId(), currentUser.getAutoCargoId(), currentUser.getAutoCargoId()));
                                                } else {
                                                    exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_NAME, Lang.EN));
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationName(), List.of(List.of(EN_BACK)));
                                                }

                                            }
                                            case EN_SETTINGS -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SETTINGS, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnChooseLang(), List.of(List.of(UZ), List.of(RU), List.of(EN)));
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case ABOUT -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_ABOUT_INFO), List.of(EN_ABOUT_SERVICES), List.of(EN_ABOUT_VIDEOS), List.of(EN_BACK)));
                                            case EN_BACK -> backToMainEn(currentUser);
                                            case EN_ABOUT_INFO ->
                                                    sendPhotoWithCaption(chatId, propertyConfig.getEnAboutAboutFileId(), propertyConfig.getEnAboutAboutCaption());
                                            case EN_ABOUT_SERVICES -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT_SERVICE, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_ABOUT_SERVICES_AVIA), List.of(EN_ABOUT_SERVICES_AUTO), List.of(EN_BACK)));
                                            }
                                            case EN_ABOUT_VIDEOS -> {
                                                exe.execute(() -> userService.update(currentUser, Status.ABOUT_VIDEO, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_ABOUT_VIDEOS_USE), List.of(EN_ABOUT_VIDEOS_CHECK), List.of(EN_ABOUT_VIDEOS_CHINA_PROG), List.of(EN_BACK)));
                                            }
                                            case EN_ABOUT_CONTACT -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getEnAboutContactFileId(), propertyConfig.getEnAboutContactCaption());
                                                SendLocation sendLocation = new SendLocation();
                                                sendLocation.setChatId(chatId);
                                                sendLocation.setLongitude(Double.valueOf(propertyConfig.getEnAboutContactLocationLongitude()));
                                                sendLocation.setLatitude(Double.valueOf(propertyConfig.getEnAboutContactLocationLatitude()));
                                                try {
                                                    execute(sendLocation);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                        }
                                    }
                                }
                                case ABOUT_SERVICE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_ABOUT_SERVICES_AVIA), List.of(EN_ABOUT_SERVICES_AUTO), List.of(EN_BACK)));
                                            case EN_BACK -> backToMainEn(currentUser);
                                            case EN_ABOUT_SERVICES_AVIA -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getEnAboutServicesAviaFileId(), propertyConfig.getEnAboutServicesAviaCaption());
                                            }
                                            case EN_ABOUT_SERVICES_AUTO -> {
                                                sendPhotoWithCaption(chatId, propertyConfig.getEnAboutServicesAutoFileId(), propertyConfig.getEnAboutServicesAutoCaption());
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case ABOUT_VIDEO -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_ABOUT_VIDEOS_USE), List.of(EN_ABOUT_VIDEOS_CHECK), List.of(EN_ABOUT_VIDEOS_CHINA_PROG), List.of(EN_BACK)));
                                            case EN_BACK -> backToMainEn(currentUser);
                                            case EN_ABOUT_VIDEOS_USE -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getEnAboutVideosUseFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            case EN_ABOUT_VIDEOS_CHECK -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getEnAboutVideosCheckFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            case EN_ABOUT_VIDEOS_CHINA_PROG -> {
                                                SendVideo sendVideo = new SendVideo();
                                                sendVideo.setChatId(chatId);
                                                sendVideo.setVideo(new InputFile(propertyConfig.getEnAboutVideosChinaProgFileId()));
                                                try {
                                                    execute(sendVideo);
                                                } catch (TelegramApiException e) {
                                                    logger.info(e.getMessage());
                                                }
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case CALCULATOR -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnCalculatorText(), List.of(List.of(EN_CALCULATOR_AUTO, EN_CALCULATOR_AVIA), List.of(EN_BACK)));
                                            case EN_BACK -> backToMainEn(currentUser);
                                            case EN_CALCULATOR_AUTO -> {
                                                redisService.saveHash(chatId, "calculator_type", "auto");
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR_PRICE, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnCalculatorText2(), List.of(List.of(EN_BACK)));
                                            }
                                            case EN_CALCULATOR_AVIA -> {
                                                redisService.saveHash(chatId, "calculator_type", "avia");
                                                exe.execute(() -> userService.update(currentUser, Status.CALCULATOR_PRICE, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnCalculatorText2(), List.of(List.of(EN_BACK)));
                                            }
                                        }
                                    }
                                }
                                case CALCULATOR_PRICE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start", EN_BACK -> {
                                                backToMainEn(currentUser);
                                            }
                                            default -> {
                                                try {
                                                    BigDecimal kg = BigDecimal.valueOf(Double.parseDouble(text));
                                                    String calculatorType = redisService.getHashValue(chatId, "calculator_type");
                                                    BigDecimal totalToTashkent = BigDecimal.ZERO;
                                                    BigDecimal totalToRegionCenter = BigDecimal.ZERO;
                                                    Optional<Currency> optionalCurrency = currencyService.getCurrency();
                                                    BigDecimal c = BigDecimal.ZERO;
                                                    if (optionalCurrency.isPresent()) {
                                                        c = optionalCurrency.get().getValue();
                                                    }

                                                    if (calculatorType.equals("avia")) {
                                                        Optional<Price> optionalPriceOffice = priceService.getPrice(Direction.AVIA, Where.TASHKENT_OFFICE, kg);
                                                        if (optionalPriceOffice.isPresent()) {
                                                            Price price = optionalPriceOffice.get();
                                                            totalToTashkent = kg.multiply(price.getPrice()).multiply(c).add(price.getExtraPaymentUZS());
                                                        }

                                                        Optional<Price> optionalPriceRegion = priceService.getPrice(Direction.AVIA, Where.REGION_CENTER, kg);
                                                        if (optionalPriceRegion.isPresent()) {
                                                            Price price = optionalPriceRegion.get();
                                                            totalToRegionCenter = kg.multiply(price.getPrice()).multiply(c).add(price.getExtraPaymentUZS());
                                                        }

                                                    } else if (calculatorType.equals("auto")) {
                                                        Optional<Price> optionalPriceOffice = priceService.getPrice(Direction.AUTO, Where.TASHKENT_OFFICE, kg);
                                                        if (optionalPriceOffice.isPresent()) {
                                                            Price price = optionalPriceOffice.get();
                                                            totalToTashkent = kg.multiply(price.getPrice()).add(price.getExtraPaymentUZS());
                                                        }

                                                        Optional<Price> optionalPriceRegion = priceService.getPrice(Direction.AUTO, Where.REGION_CENTER, kg);
                                                        if (optionalPriceRegion.isPresent()) {
                                                            Price price = optionalPriceRegion.get();
                                                            totalToRegionCenter = kg.multiply(price.getPrice()).add(price.getExtraPaymentUZS());
                                                        }
                                                    }
                                                    sendSimpleText(chatId, String.format(propertyConfig.getEnCalculatorResultText(), kg, calculatorType, totalToTashkent.doubleValue(), totalToRegionCenter.doubleValue()));
                                                } catch (NumberFormatException e) {
//                                                    code here
                                                    sendSimpleText(chatId, propertyConfig.getEnCalculatorErrorText());
                                                }
                                            }
                                        }
                                    }
                                }
                                case SEARCH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnChooseMenu(), List.of(List.of(EN_SEARCH_CARGO), List.of(EN_SEARCH_TREK), List.of(EN_BACK)));
                                            case EN_BACK -> backToMainEn(currentUser);
                                            case EN_SEARCH_CARGO -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH_CARGO, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnSearchCargo(), List.of(List.of(EN_BACK)));
                                            }
                                            case EN_SEARCH_TREK -> {
                                                exe.execute(() -> userService.update(currentUser, Status.SEARCH_TREK, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnSearchTrek(), List.of(List.of(EN_BACK)));
                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case SEARCH_CARGO -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getEnSearchCargo(), List.of(List.of(EN_BACK)));
                                            }
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> sendCargoRequestToBackend(chatId, text);
                                        }
                                    }
                                }
                                case SEARCH_TREK -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getEnSearchTrek(), List.of(List.of(EN_BACK)));
                                            }
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> sendTrekRequestToBackend(chatId, text);
                                        }
                                    }
                                }
                                case REGISTRATION_NAME -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationName(), List.of(List.of(EN_BACK)));
                                            }
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_name", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PHONE, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationPhone(), List.of(List.of(EN_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PHONE -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationPhone(), List.of(List.of(EN_BACK)));
                                            }
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_phone", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_SERIES, Lang.EN));
                                                sendPhotoWithCaption(chatId, propertyConfig.getPassportSeriesFileId(), propertyConfig.getEnRegistrationPassportSeries());
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_SERIES -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendPhotoWithCaption(chatId, propertyConfig.getPassportSeriesFileId(), propertyConfig.getEnRegistrationPassportSeries());
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_passport_series", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PINFL, Lang.EN));
                                                sendPhotoWithCaption(chatId, propertyConfig.getPinflFileId(), propertyConfig.getEnRegistrationPinfl());
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PINFL -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendPhotoWithCaption(chatId, propertyConfig.getPinflFileId(), propertyConfig.getEnRegistrationPinfl());
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_pinfl", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_DATE_OF_BIRTH, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationDateOfBirth(), List.of(List.of(EN_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_DATE_OF_BIRTH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationDateOfBirth(), List.of(List.of(EN_BACK)));
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_date_of_birth", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_ADDRESS, Lang.EN));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationAddress(), List.of(List.of(EN_BACK)));
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_ADDRESS -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" ->
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationAddress(), List.of(List.of(EN_BACK)));
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> {
                                                redisService.saveHash(chatId, "registration_address", text);
                                                exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_BRANCH, Lang.EN));
                                                List<List<String>> regionNames = getRegionNames(Lang.EN);
                                                regionNames.add(List.of(EN_BACK));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationBranch(), regionNames);
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_BRANCH -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                List<List<String>> regionNames = getRegionNames(Lang.EN);
                                                regionNames.add(List.of(EN_BACK));
                                                sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationBranch(), regionNames);
                                            }
                                            case EN_BACK -> backToMainEn(currentUser);
                                            default -> {
                                                Optional<Region> optionalRegion = parseRegion(text, Lang.EN);
                                                if (optionalRegion.isPresent()) {
                                                    Region region = optionalRegion.get();
                                                    redisService.saveHash(chatId, "registration_branch", region.name());
                                                    exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_FRONT, Lang.EN));
                                                    sendPhoto(chatId, propertyConfig.getPassportFrontFileId());
                                                    sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationPassport(), List.of(List.of(EN_BACK)));
                                                }
                                            }
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_FRONT -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            sendPhoto(chatId, propertyConfig.getPassportFrontFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationPassport(), List.of(List.of(EN_BACK)));
                                        } else if (text.equals(EN_BACK)) {
                                            backToMainEn(currentUser);
                                        } else {
//                                    code here
                                        }
                                    } else if (message.hasPhoto()) {
                                        List<PhotoSize> photo = message.getPhoto();
                                        if (!photo.isEmpty()) {
                                            String fileId = photo.getFirst().getFileId();
                                            redisService.saveHash(chatId, "registration_passport_front_file_id", fileId);
                                            exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_PASSPORT_BACK, Lang.EN));
                                            sendPhoto(chatId, propertyConfig.getPassportBackFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationPassportBack(), List.of(List.of(EN_BACK)));
                                        }
                                    }
                                }
                                case REGISTRATION_PASSPORT_BACK -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        if (text.equals("/start")) {
                                            sendPhoto(chatId, propertyConfig.getPassportBackFileId());
                                            sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationPassportBack(), List.of(List.of(EN_BACK)));
                                        } else if (text.equals(EN_BACK)) {
                                            backToMainEn(currentUser);
                                        } else {
//                                    code here
                                        }
                                    } else if (message.hasPhoto()) {
                                        List<PhotoSize> photo = message.getPhoto();
                                        if (!photo.isEmpty()) {
                                            String fileId = photo.getFirst().getFileId();
                                            redisService.saveHash(chatId, "registration_passport_back_file_id", fileId);
                                            exe.execute(() -> userService.update(currentUser, Status.REGISTRATION_CONFIRM, Lang.EN));
                                            sendPhoto(chatId, redisService.getHashValue(chatId, "registration_passport_front_file_id"));
                                            sendRegistrationConfirmationWithPhotoBack(chatId, Lang.EN);
                                            sendKeyboardMessage(chatId, propertyConfig.getEnRegistrationConfirm(), List.of(List.of(EN_CONFIRM), List.of(EN_BACK)));
                                        }
                                    }
                                }
                                case REGISTRATION_CONFIRM -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start", EN_BACK -> backToMainEn(currentUser);
                                            case EN_CONFIRM -> {
                                                long savedRequestId = sendRegistrationDetailsToChannel(currentUser, REGISTER_CHANNEL_ID);
                                                exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.EN));
                                                sendKeyboardMessage(chatId, String.format(propertyConfig.getEnRegistrationMessage(), savedRequestId), List.of(List.of(EN_CHECK), List.of(EN_REGISTRATION), List.of(EN_SETTINGS)));

                                            }
                                            default -> {

                                            }
                                        }
                                    }
                                }
                                case SETTINGS -> {
                                    if (message.hasText()) {
                                        String text = message.getText();
                                        switch (text) {
                                            case "/start" -> {
                                                sendKeyboardMessage(chatId, propertyConfig.getEnChooseLang(), List.of(List.of(UZ), List.of(RU), List.of(EN)));
                                            }
                                            case UZ -> backToMainUz(currentUser);
                                            case RU -> backToMainRu(currentUser);
                                            case EN -> backToMainEn(currentUser);
                                            default -> {

                                            }
                                        }
                                    }
                                }
                            }
                        }
                        default -> {

                        }
                    }
                }
                case UZB_WORKER -> {
                    switch (currentUser.getStatus()) {
                        case MAIN -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        sendKeyboardMessage(chatId, "Assalomu alaykum tizimga xush kelibsiz," + " siz ushbu profil orqali O’zbekistonga yetib kelgan mahsulotlarga  foto atchot biriktirishingiz mumkin", List.of(List.of(UPLOAD_PHOTO_REPORT)));
                                    }
                                    case UPLOAD_PHOTO_REPORT -> {
                                        exe.execute(() -> userService.update(currentUser, Status.UPLOAD_PHOTO_REPORT, Lang.UZ));
                                        List<List<String>> lists = botPartyService.getAllParties().stream().map(botPartyDto -> List.of(botPartyDto.getName())).collect(Collectors.toList());
                                        lists.add(List.of(MAIN_MENU));
                                        sendKeyboardMessage(chatId, "Partiyani tanlang!", lists);
                                    }
                                    default -> {

                                    }
                                }
                            }
                        }
                        case UPLOAD_PHOTO_REPORT -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        List<List<String>> lists = botPartyService.getAllParties().stream().map(botPartyDto -> List.of(botPartyDto.getName())).collect(Collectors.toList());
                                        lists.add(List.of(MAIN_MENU));
                                        sendKeyboardMessage(chatId, "Partiyani tanlang!", lists);
                                    }
                                    case MAIN_MENU -> {
                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                        sendKeyboardMessage(chatId, "Bosh sahifa", List.of(List.of(UPLOAD_PHOTO_REPORT)));
                                    }
                                    default -> {
                                        boolean match = botPartyService.getAllParties().stream().anyMatch(botPartyDto -> botPartyDto.getName().equals(text));
                                        if (match) {
                                            redisService.saveHash(chatId, "photo_report_party_name", text);
                                            exe.execute(() -> userService.update(currentUser, Status.UPLOAD_PHOTO_REPORT_PHOTO, Lang.UZ));
                                            sendKeyboardMessage(chatId, "Foto otchotni yuklang!", List.of(List.of(MAIN_MENU)));
                                        } else {
                                            sendSimpleText(chatId, "Partiya topilmadi!");
                                        }
                                    }
                                }
                            }
                        }
                        case UPLOAD_PHOTO_REPORT_PHOTO -> {
                            if (message.hasText()) {
                                String text = message.getText();
                                switch (text) {
                                    case "/start" -> {
                                        sendKeyboardMessage(chatId, "Foto otchotni yuklang!", List.of(List.of(MAIN_MENU)));
                                    }
                                    case MAIN_MENU -> {
                                        exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                                        sendKeyboardMessage(chatId, "Bosh sahifa", List.of(List.of(UPLOAD_PHOTO_REPORT)));
                                    }
                                    default -> {

                                    }
                                }
                            } else if (message.hasPhoto()) {
                                List<PhotoSize> photoSizes = message.getPhoto();
                                PhotoSize photoSize = photoSizes.getLast();
                                String caption = message.getCaption();
                                modifyAndSend(chatId, photoSize.getFileId(), caption);
                            }
                        }
                        default -> {
                            exe.execute(() -> userService.update(currentUser, Status.MAIN, Lang.UZ));
                            sendKeyboardMessage(chatId, "Bosh sahifa", List.of(List.of(UPLOAD_PHOTO_REPORT)));
                        }
                    }
                }
                case TEST -> {
                    if (message.hasText()) {
                        String text = message.getText();
                        if (text.startsWith("id")) {
                            String[] split = text.split(":");
                            if (split.length == 2) {
                                try {
                                    long id = Long.parseLong(split[1]);
                                    Optional<User> optionalUser = userService.findById(id);
                                    if (optionalUser.isPresent()) {
                                        User user = optionalUser.get();
                                        if (user.isRegistered()) {
                                            String passportFileIdFront = user.getPassportFileIdFront();
                                            SendPhoto sendPhoto = new SendPhoto();
                                            sendPhoto.setChatId(message.getChatId());
                                            sendPhoto.setPhoto(new InputFile(passportFileIdFront));
                                            try {
                                                Message executed = execute(sendPhoto);
                                                if (executed.hasPhoto()) {
                                                    List<PhotoSize> photoSizes = executed.getPhoto();
                                                    PhotoSize photoSize = photoSizes.get(photoSizes.size() - 1);
                                                    String fileId = photoSize.getFileId();
                                                    File frontFile = downloadFileByFileId(fileId, "pf");
                                                    if (frontFile != null) {
                                                        String fileName = fileSaverService.saveFile(frontFile);
                                                        if (!fileName.equals("$")) {
                                                            sendSimpleText(message.getChatId(), String.format("https://cdn.cpost-express.uz/static/%s", fileName));
                                                        } else {
                                                            sendSimpleText(message.getChatId(), "Error occured while saving file to cdn!");
                                                        }
                                                    } else {
                                                        sendSimpleText(message.getChatId(), "File is null");
                                                    }
                                                }
                                            } catch (TelegramApiException e) {
                                                sendSimpleText(message.getChatId(), "Error while sending photo!");
                                            }

                                        } else {
                                            sendSimpleText(message.getChatId(), "User is not registered!");
                                        }
                                    } else {
                                        sendSimpleText(message.getChatId(), "User not found!");
                                    }
                                } catch (NumberFormatException ignored) {
                                    sendSimpleText(message.getChatId(), "Id parse error");
                                }

                            } else {
                                sendSimpleText(message.getChatId(), "Unknown parameters");
                            }
                        } else {
                            sendSimpleText(message.getChatId(), "Unknown command");
                        }
                    }
                }
                default -> {
                }
            }
        } else if (update.hasCallbackQuery()) {
            CallbackQuery callbackQuery = update.getCallbackQuery();
            long userId = callbackQuery.getFrom().getId();
            User user = userService.saveAndReturn(userId);
            switch (user.getRole()) {
                case ADMIN:
                    String data = callbackQuery.getData();
                    if (data.contains("$$$")) {
                        String[] idAndCode = data.split("\\$\\$\\$");
                        String requestId = idAndCode[0];
                        String code = idAndCode[1];
                        Optional<RegistrationRequest> optionalRegistrationRequest = registrationRequestRepo.findById(Long.valueOf(requestId));
                        if (code.equals("OK")) {
                            if (optionalRegistrationRequest.isPresent()) {
                                RegistrationRequest registrationRequest = optionalRegistrationRequest.get();
                                switch (registrationRequest.getStatus()) {
                                    case ACCEPTED:
                                        User updatedUser = giveCargoIdToUser(registrationRequest);
                                        String autoCargoId = updatedUser.getAutoCargoId();
                                        String aviaCargoId = updatedUser.getAviaCargoId();
                                        registrationRequest.setAviaCargoId(aviaCargoId);
                                        registrationRequest.setAutoCargoId(autoCargoId);
                                        registrationRequest.setStatus(RegistrationStatus.CONFIRMED);
                                        RegistrationRequest savedRequest = registrationRequestRepo.save(registrationRequest);

//                                        exe.execute(() -> sendToBackend(savedRequest));
                                        sendRegistrationRequestToBackend(savedRequest);

                                        Lang lang = updatedUser.getLang();

                                        sendSimpleTextWithHtml(registrationRequest.getUser().getChatId(), String.format(lang.equals(Lang.UZ) ? propertyConfig.getUzRegistrationWarehouse() : (lang.equals(Lang.RU) ? propertyConfig.getRuRegistrationWarehouse() : propertyConfig.getEnRegistrationWarehouse()), requestId, aviaCargoId, aviaCargoId, aviaCargoId, autoCargoId, autoCargoId, autoCargoId));

                                        sendPhotoWithCaption(registrationRequest.getUser().getChatId(), propertyConfig.getInstructionFileId(), lang.equals(Lang.UZ) ? propertyConfig.getUzInstructionText() : (lang.equals(Lang.RU) ? propertyConfig.getRuInstructionText() : propertyConfig.getEnInstructionText()));

                                        sendSimpleTextWithHtml(registrationRequest.getUser().getChatId(), lang.equals(Lang.UZ) ? propertyConfig.getUzInstructionTextLast() : (lang.equals(Lang.RU) ? propertyConfig.getRuInstructionTextLast() : propertyConfig.getEnInstructionTextLast()));

                                        answerToQuery(callbackQuery.getId(), String.format("Bu klientga %s cargo Id berildi!", aviaCargoId.concat(" va ").concat(autoCargoId)));

//                                        send to rabbitmq
                                        sendMessageEditRequest(MessageEditDto.builder().requestId(savedRequest.getId()).messageId(callbackQuery.getMessage().getMessageId()).buttonText("✅ Cargo ID berilgan").build());
                                        break;
                                    case CONFIRMED:
                                        answerToQuery(callbackQuery.getId(), String.format("Bu klientga allaqachon %s cargo ID berilgan!", registrationRequest.getUser().getAutoCargoId().concat(" va ").concat(registrationRequest.getUser().getAviaCargoId())));
                                        break;
                                    case REJECTED:
                                        answerToQuery(callbackQuery.getId(), "Bu so'rov rad etilgan!");
                                        break;
                                    default:
                                        break;
                                }

                            } else {
                                logger.info("Request id not found!");
                            }
                        } else {
                            if (optionalRegistrationRequest.isPresent()) {
                                RegistrationRequest registrationRequest = optionalRegistrationRequest.get();
                                switch (registrationRequest.getStatus()) {
                                    case ACCEPTED:
                                        registrationRequest.setStatus(RegistrationStatus.REJECTED);
                                        RegistrationRequest savedRequest = registrationRequestRepo.save(registrationRequest);

                                        sendSimpleText(registrationRequest.getUser().getChatId(), String.format("Hurmatli mijoz sizning #%s so'rovingiz rad etildi! \n\n \uD83D\uDCDD Sabab: Passport ma'lumotlari siz yozgan ma'lumotlarga to'g'ri kelmaganligi uchun bo'lishi mumkin! \n Iltimos passport ma'lumotlaringiz bo'yicha ro'yxatdan o'ting.", registrationRequest.getId()));
                                        answerToQuery(callbackQuery.getId(), String.format("#%s raqamli so'rov rad etildi!", registrationRequest.getId()));

                                        sendMessageEditRequest(MessageEditDto.builder().requestId(savedRequest.getId()).messageId(callbackQuery.getMessage().getMessageId()).buttonText("❌ Rad etilgan").build());
                                        break;
                                    case CONFIRMED:
                                        answerToQuery(callbackQuery.getId(), String.format("Bu klientga allaqachon %s cargo ID berilgan!", registrationRequest.getUser().getAutoCargoId().concat(" va ").concat(registrationRequest.getUser().getAviaCargoId())));
                                        break;
                                    case REJECTED:
                                        answerToQuery(callbackQuery.getId(), "Bu so'rov rad etilgan!");
                                        break;
                                    default:
                                        break;
                                }

                            } else {
                                logger.info("Request id not found!");
                            }
                        }
                    }
                    break;
                case ADMIN_TEST:
                    String data1 = callbackQuery.getData();
                    if (data1.contains("$$$")) {
                        String[] idAndCode = data1.split("\\$\\$\\$");
                        String requestId = idAndCode[0];
                        String code = idAndCode[1];
                        Optional<RegistrationRequest> optionalRegistrationRequest = registrationRequestRepo.findById(Long.valueOf(requestId));
                        if (code.equals("OK")) {
                            if (optionalRegistrationRequest.isPresent()) {
                                RegistrationRequest registrationRequest = optionalRegistrationRequest.get();
                                switch (registrationRequest.getStatus()) {
                                    case ACCEPTED:
                                        answerToQuery(callbackQuery.getId(), "So'rov hali admin nazoratidan o'tmagan!");
                                        break;
                                    case CONFIRMED:
                                        sendMessageEditRequest(MessageEditDto.builder().requestId(registrationRequest.getId()).messageId(callbackQuery.getMessage().getMessageId()).buttonText("✅ Cargo ID berilgan").build());
                                        break;
                                    case REJECTED:
                                        sendMessageEditRequest(MessageEditDto.builder().requestId(registrationRequest.getId()).messageId(callbackQuery.getMessage().getMessageId()).buttonText("❌ Rad etilgan").build());
                                        break;
                                    default:
                                        break;
                                }

                            } else {
                                logger.info("Request id not found!");
                            }
                        } else {
                            if (optionalRegistrationRequest.isPresent()) {
                                RegistrationRequest registrationRequest = optionalRegistrationRequest.get();
                                switch (registrationRequest.getStatus()) {
                                    case ACCEPTED:
                                        answerToQuery(callbackQuery.getId(), "So'rov hali admin nazoratidan o'tmagan!");
                                        break;
                                    case CONFIRMED:
                                        sendMessageEditRequest(MessageEditDto.builder().requestId(registrationRequest.getId()).messageId(callbackQuery.getMessage().getMessageId()).buttonText("✅ Cargo ID berilgan").build());
                                        break;
                                    case REJECTED:
                                        sendMessageEditRequest(MessageEditDto.builder().requestId(registrationRequest.getId()).messageId(callbackQuery.getMessage().getMessageId()).buttonText("❌ Rad etilgan").build());
                                        break;
                                    default:
                                        break;
                                }

                            } else {
                                logger.info("Request id not found!");
                            }
                        }
                    }


                    break;
                case CLIENT:
                    logger.info("Client clicked!");
                    break;
                default:
                    break;
            }
        }
    }

    public void sendBotPartyDtoS(long chatId, Lang lang) {
        List<List<String>> lists = botPartyService.getAllParties().stream().map(botPartyDto -> List.of(botPartyDto.getName())).collect(Collectors.toList());
        lists.add(List.of(lang.equals(Lang.UZ) ? UZ_BACK : (lang.equals(Lang.RU) ? RU_BACK : EN_BACK)));
        sendKeyboardMessage(chatId, lang.equals(Lang.UZ) ? "Partiyani tanlang!" : (lang.equals(Lang.RU) ? "" : ""), lists);
    }

    public StringBuilder sendPrice(List<Price> priceList, Direction direction, Where where) {
        StringBuilder sb = new StringBuilder();
        String direct = direction.equals(Direction.AVIA) ? "AVIA" : "AVTO";
        String wh = where.equals(Where.TASHKENT_OFFICE) ? "Toshkent ofisi" : "Viloyat markazi";
        if (priceList.isEmpty()) {
            sb.append(String.format("Hozirgi vaqtda %s yo'nalishida %sgacha tarif belgilanmagan!", direct, wh));
        } else {
            sb.append(String.format("%s yo'nalishida %sgacha tariflar\n\n", direct, wh));
            for (Price price : priceList) {
                sb.append(String.format("%s kgdan %s kggacha %s $ + %s so'm(dostavka uchun)\n", price.getFrom(), price.getTo(), price.getPrice(), price.getExtraPaymentUZS().toString()));
            }
        }
        sb.append("\nYangi tarif belgilash uchun og'irlik oralig'ini kiriting!\nMasalan (0.1-2) qavslarsiz albatta");
        return sb;
    }

    public void sendCurrencyRate(long chatId) {
        Optional<Currency> optionalCurrency = currencyService.getCurrency();
        StringBuilder sb = new StringBuilder();
        if (optionalCurrency.isPresent()) {
            Currency currency = optionalCurrency.get();
            sb.append(String.format("Hozirgi dollar kurs: 1$ ===> %s so'm", currency.getValue().doubleValue()));
        } else {
            sb.append("Dollar kursi hali o'rnatilmagan!");
        }
        sb.append("\n\n").append("Yangi dollar kursini o'natish uchun son jo'nating va dollar kursi avtomat tarzda o'zgaradi!");
        sendKeyboardMessage(chatId, sb.toString(), List.of(List.of(MAIN_MENU)));
    }

    public void sendMainMenuUz(long chatId) {
        sendKeyboardMessage(chatId, propertyConfig.getUzWelcome(), List.of(List.of(UZ_ABOUT), List.of(UZ_CHECK), List.of(UZ_CHECK_PHOTO), List.of(UZ_REGISTRATION), List.of(UZ_CALCULATOR), List.of(UZ_SETTINGS)));
    }

    public void backToMainUz(User user) {
        exe.execute(() -> userService.update(user, Status.MAIN, Lang.UZ));
        sendMainMenuUz(user.getChatId());
    }

    public void sendMainMenuRu(long chatId) {
        sendKeyboardMessage(chatId, propertyConfig.getRuWelcome(), List.of(List.of(RU_ABOUT), List.of(RU_CHECK), List.of(RU_REGISTRATION), List.of(RU_CALCULATOR), List.of(RU_SETTINGS)));
    }

    public void backToMainRu(User user) {
        exe.execute(() -> userService.update(user, Status.MAIN, Lang.RU));
        sendMainMenuRu(user.getChatId());
    }

    public void sendMainMenuEn(long chatId) {
        sendKeyboardMessage(chatId, propertyConfig.getEnWelcome(), List.of(List.of(EN_ABOUT), List.of(EN_CHECK), List.of(EN_REGISTRATION), List.of(EN_CALCULATOR), List.of(EN_SETTINGS)));
    }

    public void backToMainEn(User user) {
        exe.execute(() -> userService.update(user, Status.MAIN, Lang.EN));
        sendMainMenuEn(user.getChatId());
    }

    public File downloadFileByFileId(String fileId, String filePrefix) {
        GetFile getFile = new GetFile();
        getFile.setFileId(fileId);
        String filePath;
        try {
            filePath = execute(getFile).getFilePath();
            return downloadFile(filePath, new File(String.format("%s-%s.jpg", filePrefix, UUID.randomUUID())));
        } catch (TelegramApiException e) {
            return null;
        }
    }

    public void modifyAndSend(long chatId, String fileId, String caption) {
        if (caption != null) {
            CaptionDto captionDto = parseCaption(caption);
            if (captionDto != null) {
                PhotoDto photoDto = PhotoDto.builder().chatId(chatId).fileId(fileId).partyName(redisService.getHashValue(chatId, "photo_report_party_name")).cargoId(captionDto.getCargoId()).weight(captionDto.getWeight()).build();
                sendAssignPhotoRequest(photoDto);
            } else {
                sendSimpleText(chatId, "Unknown caption format!");
            }
        } else {
            sendSimpleText(chatId, "No caption!");
        }
    }

    public CaptionDto parseCaption(String caption) {
        caption = replaceEnter(replaceWhiteSpace(caption.trim()));
        String[] strings = caption.split("\n");
        trimArray(strings);
        if (strings.length == 2 && isCorrectFormatted(strings)) {
            String cargoId = strings[0].substring(1);
            String weight = strings[1].substring(1);
            return CaptionDto.builder().cargoId(cargoId).weight(weight).build();
        } else {
            return null;
        }
    }

    public boolean isCorrectFormatted(String[] s) {
        boolean b = true;
        for (String string : s) {
            if (!string.startsWith("#")) {
                b = false;
                break;
            }
        }
        return b;
    }

    public void trimArray(String[] array) {
        for (int i = 0; i < array.length; i++) {
            array[i] = array[i].trim();
        }
    }

    public String replaceWhiteSpace(String text) {
        if (text.contains("  ")) {
            text = text.replace("  ", " ");
            return replaceWhiteSpace(text);
        } else {
            return text;
        }
    }

    public String replaceEnter(String text) {
        if (text.contains("\n\n")) {
            text = text.replace("\n\n", "\n");
            return replaceEnter(text);
        } else {
            return text;
        }
    }

    public java.io.File download(String fileId) {
        GetFile getFile = new GetFile();
        getFile.setFileId(fileId);
        String filePath;
        try {
            filePath = execute(getFile).getFilePath();
            return downloadFile(filePath, new File(String.format("%s.jpg", UUID.randomUUID())));
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    //    @RabbitListener(queues = "cpost-photo-search-responses", messageConverter = "")
    public void consumePhotoSearchResponses(@Payload String message) {
        try {
            PhotoSearchResponseDto photoSearchResponseDto = mapper.readValue(message, PhotoSearchResponseDto.class);
            Optional<User> optionalUser = userService.findByChatId(photoSearchResponseDto.getChatId());
            boolean toTashkent = false;
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                if (user.getAviaCargoId().endsWith("CP")) {
                    toTashkent = true;
                }
            }
            Optional<Price> optionalPrice = priceService.getPrice(Direction.AVIA, toTashkent ? Where.TASHKENT_OFFICE : Where.REGION_CENTER, photoSearchResponseDto.getWeight());
            BigDecimal totalTo = BigDecimal.ZERO;
            BigDecimal extraPayment = BigDecimal.ZERO;
            if (optionalPrice.isPresent()) {
                Price price = optionalPrice.get();
                totalTo = photoSearchResponseDto.getWeight().multiply(price.getPrice());
                extraPayment = price.getExtraPaymentUZS();
            }

            Optional<Currency> optionalCurrency = currencyService.getCurrency();
            BigDecimal uzs = BigDecimal.ZERO;
            if (optionalCurrency.isPresent()) {
                Currency currency = optionalCurrency.get();
                uzs = currency.getValue();
            }

            sendSimpleText(photoSearchResponseDto.getChatId(), String.format("""
                     ✈️ REYS: %s

                     \uD83C\uDD94 Kargo ID - %s

                     \uD83D\uDDF3 Og'irligi - %s kg

                     \uD83D\uDCB8 KURS - 1$=%s so'm

                     \uD83D\uDCB0Kargo puli - %s so'm
                                                        \s
                     💳 Pul o'tkazish uchun kartalarimiz:
                     UMIDA ABDULLAEVA
                     9860170103538320
                     8600140443103250
                                                        \s
                     %s
                    \s""", photoSearchResponseDto.getPartyName(), photoSearchResponseDto.getCargoId(), photoSearchResponseDto.getWeight().doubleValue(), uzs.doubleValue(), totalTo.multiply(uzs).add(extraPayment).doubleValue(), photoSearchResponseDto.getUrl()));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }
    }

    //    @RabbitListener(queues = "cpost-notifications", messageConverter = "")
    public void consumeNotification(@Payload String message) {
        try {
            NotificationDto notificationDto = mapper.readValue(message, NotificationDto.class);
            Optional<User> optionalUser = userService.findByCargoId(notificationDto.getCargoId());
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                sendSimpleTextWithHtml(user.getChatId(), convertNotificationDto(notificationDto));
            }
            TimeUnit.SECONDS.sleep(2);
        } catch (JsonProcessingException | InterruptedException e) {
            logger.info(e.getMessage());
        }
    }

    public String convertNotificationDto(NotificationDto notificationDto) {
        int where = notificationDto.getWhere();
        String message = where == 1 ? "\uD83C\uDDE8\uD83C\uDDF3 Xitoy omboriga yetib keldi ✅" : (where == 2 ? "\uD83C\uDDE8\uD83C\uDDF3 Xitoydan \uD83C\uDDFA\uD83C\uDDFF O'zbekistonga yo'lga chiqdi ✅" : "\uD83C\uDDFA\uD83C\uDDFF O'zbekistonga yetib keldi ✅");
        return String.format("Hurmatli mijoz sizning mahsulotingiz bo'yicha yangilik bor \uD83E\uDD73\uD83C\uDF89 \n\n \uD83C\uDD94 <b>TrekID:</b> %s \n \uD83D\uDCCB <b>Nomi:</b> %s \n\n mahsulotingiz %s", notificationDto.getTrekId(), notificationDto.getName(), message);
    }

    //    @RabbitListener(queues = "cpost-assign-photo-responses", messageConverter = "")
    public void consumeAssignPhotoResponse(@Payload String message) {
        try {
            AssignPhotoResponse assignPhotoResponse = mapper.readValue(message, AssignPhotoResponse.class);
            sendSimpleText(assignPhotoResponse.getChatId(), assignPhotoResponse.getMessage());
            TimeUnit.SECONDS.sleep(1);
        } catch (JsonProcessingException | InterruptedException e) {
            logger.info(e.getMessage());
        }
    }

    //    @RabbitListener(queues = "cpost-assign-photo-requests", messageConverter = "")
    public void consumeAssignPhoto(@Payload String message) {
        try {
            PhotoDto photoDto = mapper.readValue(message, PhotoDto.class);
            File file = download(photoDto.getFileId());
            String fileName = fileSaverService.saveFile(file);
            if (!fileName.equals("$")) {
                photoDto.setFileId(fileName);
                logger.info("{}", photoDto);
                sendAssignPhotoRequestToBackend(photoDto);
            }
            TimeUnit.SECONDS.sleep(1);
        } catch (JsonProcessingException | InterruptedException e) {
            logger.info(e.getMessage());
        }
    }

    //        @RabbitListener(queues = "cpost-search-trek-response", messageConverter = "")
    public void consumeTrekResponse(@Payload String message) {
        try {
            TrekResponse trekResponse = mapper.readValue(message, TrekResponse.class);
            long chatId = trekResponse.getChatId();
            List<TrekItemDto> itemDtos = trekResponse.getItemDtos();
            Optional<User> optionalUser = userService.findByChatId(chatId);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                Lang lang = user.getLang();
                if (itemDtos.isEmpty()) {
                    sendSimpleText(chatId, lang.equals(Lang.UZ) ? propertyConfig.getUzSearchNotFound() : (lang.equals(Lang.RU) ? propertyConfig.getRuSearchNotFound() : propertyConfig.getEnSearchNotFound()));
                } else {
                    Util.convert(itemDtos).forEach(s -> sendSimpleText(trekResponse.getChatId(), s));
                }
            }


            TimeUnit.SECONDS.sleep(1);
        } catch (JsonProcessingException | InterruptedException e) {
            logger.info(e.getMessage());
        }
    }

    //    @RabbitListener(queues = "cpost-search-cargo-response", messageConverter = "")
    public void consumeCargoResponse(@Payload String message) {
//        logger.info("Consuming cargo response from backend: {}", message);
        try {
            TrekResponse trekResponse = mapper.readValue(message, TrekResponse.class);
            long chatId = trekResponse.getChatId();
            List<TrekItemDto> itemDtos = trekResponse.getItemDtos();
            Optional<User> optionalUser = userService.findByChatId(chatId);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                Lang lang = user.getLang();
                if (itemDtos.isEmpty()) {
                    sendSimpleText(chatId, lang.equals(Lang.UZ) ? propertyConfig.getUzSearchNotFound() : (lang.equals(Lang.RU) ? propertyConfig.getRuSearchNotFound() : propertyConfig.getEnSearchNotFound()));
                } else {
                    List<String> convert = Util.convert(itemDtos);
//                    logger.info("Converted size: {}", convert.size());
                    convert.forEach(s -> sendSimpleText(trekResponse.getChatId(), s));
                }
            } else {
                logger.info("User not found in consume cargo response");
            }
            TimeUnit.SECONDS.sleep(1);
        } catch (JsonProcessingException | InterruptedException e) {
            logger.info(e.getMessage());
        }
    }

    //    @RabbitListener(queues = "cpost-message-edit-requests", messageConverter = "")
    public void consumeMessageEditRequest(@Payload String message) {
        try {
            MessageEditDto messageEditDto = mapper.readValue(message, MessageEditDto.class);
            Long requestId = messageEditDto.getRequestId();
            Optional<RegistrationRequest> optionalRegistrationRequest = registrationRequestRepo.findById(requestId);
            if (optionalRegistrationRequest.isPresent()) {
                RegistrationRequest registrationRequest = optionalRegistrationRequest.get();
                sendEditMessage(messageEditDto, registrationRequest);
            }

            TimeUnit.SECONDS.sleep(1);
        } catch (JsonProcessingException | InterruptedException e) {
            logger.info(e.getMessage());
        }
    }

    public void sendEditMessage(MessageEditDto messageEditDto, RegistrationRequest registrationRequest) {
        EditMessageMedia editMessageMedia = new EditMessageMedia();
        editMessageMedia.setChatId(REGISTER_CHANNEL_ID);
        editMessageMedia.setMessageId(messageEditDto.getMessageId());
        InputMediaPhoto inputMediaPhoto = new InputMediaPhoto(registrationRequest.getPassportFileIdBack());

        String id = registrationRequest.getStatus().equals(RegistrationStatus.CONFIRMED) ? String.format("\nAvto Cargo ID: %s\nAvia Cargo Id: %s", registrationRequest.getAutoCargoId(), registrationRequest.getAviaCargoId()) : "";
        inputMediaPhoto.setCaption(String.format(propertyConfig.getUzRegistrationConfirmCaption(), registrationRequest.getName(), registrationRequest.getPhone(), registrationRequest.getPassportSeries(), registrationRequest.getPinfl(), registrationRequest.getDateOfBirth(), registrationRequest.getAddress(), registrationRequest.getRegion().getUzRegionName()).concat(id));
        editMessageMedia.setMedia(inputMediaPhoto);

        InlineKeyboardButton inlineKeyboardButton = new InlineKeyboardButton();
        inlineKeyboardButton.setText(messageEditDto.getButtonText());
        inlineKeyboardButton.setCallbackData(messageEditDto.getButtonText());


        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        inlineKeyboardMarkup.setKeyboard(List.of(List.of(inlineKeyboardButton)));
        editMessageMedia.setReplyMarkup(inlineKeyboardMarkup);

        try {
            execute(editMessageMedia);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
    }

    private void sendMessageEditRequest(MessageEditDto messageEditDto) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        try {
            String valueAsString = mapper.writeValueAsString(messageEditDto);
            rabbitTemplate.convertAndSend("cpost-exchange", "cpost-message-edit-key", new org.springframework.amqp.core.Message(valueAsString.getBytes(), properties));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }
    }

    private void sendRegistrationRequestToBackend(RegistrationRequest registrationRequest) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        RegistrationRequestDto dto = RegistrationRequestDto.builder().chatId(String.valueOf(registrationRequest.getUser().getChatId())).fullName(registrationRequest.getName()).phone(registrationRequest.getPhone()).passportSeries(registrationRequest.getPassportSeries()).pinfl(registrationRequest.getPinfl()).dateOfBirth(registrationRequest.getDateOfBirth()).address(registrationRequest.getAddress()).region(registrationRequest.getRegion().name()).autoCargoId(registrationRequest.getAutoCargoId()).aviaCargoId(registrationRequest.getAviaCargoId()).build();
        try {
            String valueAsString = mapper.writeValueAsString(dto);
            rabbitTemplate.convertAndSend("cpost-exchange", "cpost-registration-key", new org.springframework.amqp.core.Message(valueAsString.getBytes(), properties));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }

    }

    private void sendCargoRequestToBackend(long chatId, String cargoId) {
//        logger.info("Sending search cargo request: chatId: {}, cargoId: {}", chatId, cargoId);
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        CargoDto cargoDto = CargoDto.builder().chatId(chatId).cargoId(cargoId.toUpperCase()).build();
        try {
            String valueAsString = mapper.writeValueAsString(cargoDto);
            rabbitTemplate.convertAndSend("cpost-exchange", "cpost-cargo-key", new org.springframework.amqp.core.Message(valueAsString.getBytes(), properties));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }

    }

    private void sendTrekRequestToBackend(long chatId, String trekId) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        TrekDto trekDto = TrekDto.builder().chatId(chatId).trekId(trekId).build();
        try {
            String valueAsString = mapper.writeValueAsString(trekDto);
            rabbitTemplate.convertAndSend("cpost-exchange", "cpost-trek-key", new org.springframework.amqp.core.Message(valueAsString.getBytes(), properties));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }

    }

    private void sendAssignPhotoRequest(PhotoDto photoDto) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        try {
            String valueAsString = mapper.writeValueAsString(photoDto);
            rabbitTemplate.convertAndSend("cpost-exchange", "cpost-assign-photo-key", new org.springframework.amqp.core.Message(valueAsString.getBytes(), properties));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }
    }

    private void sendAssignPhotoRequestToBackend(PhotoDto photoDto) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        try {
            String valueAsString = mapper.writeValueAsString(photoDto);
            rabbitTemplate.convertAndSend("cpost-exchange", "cpost-assign-photo-backend-key", new org.springframework.amqp.core.Message(valueAsString.getBytes(), properties));
        } catch (JsonProcessingException e) {
            logger.info(e.getMessage());
        }
    }

    public Pair<String, String> generateCargoId(Region region) {
        long nextId = cargoIdSequenceService.incrementAndGet(region);
        return Pair.<String, String>builder().auto(String.format("%s%s", region.getAutoCode(), nextId)).avia(String.format("%s%s", region.getAviaCode(), nextId)).build();
    }

    private User giveCargoIdToUser(RegistrationRequest registrationRequest) {
        Pair<String, String> generatedCargoId = generateCargoId(registrationRequest.getRegion());
        User user = registrationRequest.getUser();
        user.setPassportFileIdFront(registrationRequest.getPassportFileIdFront());
        user.setPassportFileIdBack(registrationRequest.getPassportFileIdBack());
        user.setAutoCargoId(generatedCargoId.getAuto());
        user.setAviaCargoId(generatedCargoId.getAvia());
        user.setRegistered(true);
        return userService.update(user);
    }

    private void answerToQuery(String callbackQueryId, String text) {
        AnswerCallbackQuery answerCallbackQuery = new AnswerCallbackQuery();
        answerCallbackQuery.setCallbackQueryId(callbackQueryId);
        answerCallbackQuery.setText(text);
        answerCallbackQuery.setShowAlert(true);
        try {
            execute(answerCallbackQuery);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
    }

    public long sendRegistrationDetailsToChannel(User user, long channelId) {
        long chatId = user.getChatId();
        Region region = Region.valueOf(redisService.getHashValue(chatId, "registration_branch"));
        String registrationName = redisService.getHashValue(chatId, "registration_name");
        RegistrationRequest registrationRequest = RegistrationRequest.builder().user(user).name(registrationName).phone(redisService.getHashValue(chatId, "registration_phone")).passportSeries(redisService.getHashValue(chatId, "registration_passport_series")).pinfl(redisService.getHashValue(chatId, "registration_pinfl")).dateOfBirth(redisService.getHashValue(chatId, "registration_date_of_birth")).address(redisService.getHashValue(chatId, "registration_address")).region(region).passportFileIdFront(redisService.getHashValue(chatId, "registration_passport_front_file_id")).passportFileIdBack(redisService.getHashValue(chatId, "registration_passport_back_file_id")).createdAt(LocalDateTime.now()).status(RegistrationStatus.ACCEPTED).build();
        RegistrationRequest savedRequest = registrationRequestRepo.save(registrationRequest);

        sendPhotoWithCaption(channelId, savedRequest.getPassportFileIdFront(), String.format("So'rov raqami: #%s\n\nF.I.O: %s", savedRequest.getId(), registrationName));

        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(channelId);
        sendPhoto.setPhoto(new InputFile(savedRequest.getPassportFileIdBack()));
        sendPhoto.setCaption(String.format(propertyConfig.getUzRegistrationConfirmCaption(), savedRequest.getName(), savedRequest.getPhone(), savedRequest.getPassportSeries(), savedRequest.getPinfl(), savedRequest.getDateOfBirth(), savedRequest.getAddress(), savedRequest.getRegion().getUzRegionName()));
        InlineKeyboardMarkup inlineKeyboardMarkup = getInlineKeyboardMarkup(savedRequest);

        sendPhoto.setReplyMarkup(inlineKeyboardMarkup);

        try {
            execute(sendPhoto);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
        return savedRequest.getId();
    }

    private InlineKeyboardMarkup getInlineKeyboardMarkup(RegistrationRequest savedRequest) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        InlineKeyboardButton first = new InlineKeyboardButton();
        first.setText("✅ Cargo ID berish");
        first.setCallbackData(String.format("%s$$$OK", savedRequest.getId()));

        InlineKeyboardButton second = new InlineKeyboardButton();
        second.setText("❌ Rad etish");
        second.setCallbackData(String.format("%s$$$NO", savedRequest.getId()));
        inlineKeyboardMarkup.setKeyboard(List.of(List.of(first, second)));
        return inlineKeyboardMarkup;
    }

    public void sendRegistrationConfirmationWithPhotoBack(long chatId, Lang lang) {
        String registrationBranch = redisService.getHashValue(chatId, "registration_branch");
        Region region = Region.valueOf(registrationBranch);
        String confirmCaption = lang.equals(Lang.UZ) ? propertyConfig.getUzRegistrationConfirmCaption() : (lang.equals(Lang.RU) ? propertyConfig.getRuRegistrationConfirmCaption() : propertyConfig.getEnRegistrationConfirmCaption());
        String regionName = lang.equals(Lang.UZ) ? region.getUzRegionName() : (lang.equals(Lang.RU) ? region.getRuRegionName() : region.getEnRegionName());
        sendPhotoWithCaption(chatId, redisService.getHashValue(chatId, "registration_passport_back_file_id"), String.format(confirmCaption, redisService.getHashValue(chatId, "registration_name"), redisService.getHashValue(chatId, "registration_phone"), redisService.getHashValue(chatId, "registration_passport_series"), redisService.getHashValue(chatId, "registration_pinfl"), redisService.getHashValue(chatId, "registration_date_of_birth"), redisService.getHashValue(chatId, "registration_address"), regionName));
    }

    public List<List<String>> getRegionNames(Lang lang) {
        Region[] regions = Region.values();
        return Arrays.stream(regions).map(region -> {
            if (lang.equals(Lang.UZ)) {
                return List.of(region.getUzRegionName());
            } else if (lang.equals(Lang.RU)) {
                return List.of(region.getRuRegionName());
            } else {
                return List.of(region.getEnRegionName());
            }
        }).collect(Collectors.toList());
    }

    public Optional<Region> parseRegion(String regionName, Lang lang) {
        Region[] regions = Region.values();
        if (lang.equals(Lang.UZ)) {
            return Arrays.stream(regions).filter(region -> region.getUzRegionName().equals(regionName)).findFirst();
        } else if (lang.equals(Lang.RU)) {
            return Arrays.stream(regions).filter(region -> region.getRuRegionName().equals(regionName)).findFirst();
        } else {
            return Arrays.stream(regions).filter(region -> region.getEnRegionName().equals(regionName)).findFirst();
        }
    }

    public void sendPhotoWithCaption(long chatId, String fileId, String caption) {
        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(chatId);
        try {
            sendPhoto.setPhoto(new InputFile(fileId));
            sendPhoto.setCaption(caption);
            sendPhoto.setParseMode("html");
            execute(sendPhoto);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
    }

    public void sendPhoto(long chatId, String fileId) {
        SendPhoto sendPhoto = new SendPhoto();
        sendPhoto.setChatId(chatId);
        try {
            sendPhoto.setPhoto(new InputFile(fileId));
            execute(sendPhoto);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
    }

    public synchronized void sendKeyboardMessage(long chatId, String message, List<List<String>> rows) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.enableHtml(true);
        sendMessage.setChatId(chatId);
        sendMessage.setText(message);
        List<KeyboardRow> keyboardRows = rows.stream().map(strings -> {
            KeyboardRow keyboardButtons = new KeyboardRow();
            strings.forEach(keyboardButtons::add);
            return keyboardButtons;
        }).collect(Collectors.toList());
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup();
        replyKeyboardMarkup.setKeyboard(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
//        replyKeyboardMarkup.setOneTimeKeyboard(true);
        sendMessage.setReplyMarkup(replyKeyboardMarkup);
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
    }

    public void sendSimpleText(long chatId, String text) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(text);
        sendMessage.enableMarkdown(true);
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
    }

    public void sendSimpleTextWithHtml(long chatId, String text) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(text);
        sendMessage.setParseMode("html");
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
        }
    }

 /*   private boolean checkSub(long chatId, long channelId) {
        GetChatMember getChatMember = new GetChatMember();
        getChatMember.setUserId(chatId);
        getChatMember.setChatId(channelId);
        try {
            ChatMember chatMember = execute(getChatMember);
            String status = chatMember.getStatus();
            logger.info("Chatid: {},  status: {}", chatId, status);
            return status.equals("administrator") || status.equals("creator") || status.equals("member");
        } catch (TelegramApiException e) {
            logger.info(e.getMessage());
            return false;
        }
    }

    private boolean checkSubscription(long chatId) {
        return checkSub(chatId, MAIN_CHANNEL_ID);
    }*/


    private boolean checkSubscription(long chatId) {
        try {
            GetChatMember getChatMember = new GetChatMember();
            getChatMember.setUserId(chatId);
            getChatMember.setChatId(MAIN_CHANNEL_ID);

            ChatMember chatMember = execute(getChatMember);
            String status = chatMember.getStatus();

            // Barcha mumkin bo'lgan faol statuslarni tekshirish
            return status.equals("administrator") || status.equals("creator") || status.equals("member") || status.equals("restricted"); // cheklangan a'zolar ham a'zo hisoblanadi
        } catch (TelegramApiException e) {
            logger.error("Kanal a'zoligini tekshirishda xatolik: {}", e.getMessage());
            return false;
        }
    }

}
