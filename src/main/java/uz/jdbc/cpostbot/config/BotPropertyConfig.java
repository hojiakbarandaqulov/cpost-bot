package uz.jdbc.cpostbot.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class BotPropertyConfig {
    @Value("${bot.token}")
    private String token;

    //    ADMIN PART
    @Value("${bot.admin.config.main}")
    private String adminMainText;

    @Value("${bot.admin.config.currency}")
    private String adminCurrencyText;

    @Value("${bot.admin.config.price}")
    private String adminPriceText;
//    ADMIN PART

    @Value("${bot.config.chooseLang}")
    private String chooseLang;

    @Value("${bot.images.passport_series_file_id}")
    private String passportSeriesFileId;

    @Value("${bot.images.pinfl_file_id}")
    private String pinflFileId;

    @Value("${bot.images.passport_front_file_id}")
    private String passportFrontFileId;

    @Value("${bot.images.passport_back_file_id}")
    private String passportBackFileId;

    @Value("${bot.images.instruction_file_id}")
    private String instructionFileId;

    @Value("${bot.uz.init}")
    private String uzInit;

    @Value("${bot.ru.init}")
    private String ruInit;

    @Value("${bot.en.init}")
    private String enInit;

    @Value("${bot.uz.welcome}")
    private String uzWelcome;

    @Value("${bot.ru.welcome}")
    private String ruWelcome;

    @Value("${bot.en.welcome}")
    private String enWelcome;

    @Value("${bot.uz.joinError}")
    private String uzJoinError;

    @Value("${bot.ru.joinError}")
    private String ruJoinError;

    @Value("${bot.en.joinError}")
    private String enJoinError;

    @Value("${bot.uz.chooseLang}")
    private String uzChooseLang;

    @Value("${bot.ru.chooseLang}")
    private String ruChooseLang;

    @Value("${bot.en.chooseLang}")
    private String enChooseLang;

    @Value("${bot.uz.chooseMenu}")
    private String uzChooseMenu;

    @Value("${bot.uz.calculator.text}")
    private String uzCalculatorText;

    @Value("${bot.ru.calculator.text}")
    private String ruCalculatorText;

    @Value("${bot.en.calculator.text}")
    private String enCalculatorText;

    @Value("${bot.uz.calculator.text2}")
    private String uzCalculatorText2;

    @Value("${bot.ru.calculator.text2}")
    private String ruCalculatorText2;

    @Value("${bot.en.calculator.text2}")
    private String enCalculatorText2;

    @Value("${bot.uz.calculator.resultText}")
    private String uzCalculatorResultText;

    @Value("${bot.ru.calculator.resultText}")
    private String ruCalculatorResultText;

    @Value("${bot.en.calculator.resultText}")
    private String enCalculatorResultText;

    @Value("${bot.uz.calculator.errorText}")
    private String uzCalculatorErrorText;

    @Value("${bot.ru.calculator.errorText}")
    private String ruCalculatorErrorText;

    @Value("${bot.en.calculator.errorText}")
    private String enCalculatorErrorText;

    @Value("${bot.uz.about.contact.file_id}")
    private String uzAboutContactFileId;

    @Value("${bot.ru.about.contact.file_id}")
    private String ruAboutContactFileId;

    @Value("${bot.en.about.contact.file_id}")
    private String enAboutContactFileId;

    @Value("${bot.uz.about.contact.caption}")
    private String uzAboutContactCaption;

    @Value("${bot.ru.about.contact.caption}")
    private String ruAboutContactCaption;

    @Value("${bot.en.about.contact.caption}")
    private String enAboutContactCaption;

    @Value("${bot.uz.about.contact.location.long}")
    private String uzAboutContactLocationLongitude;

    @Value("${bot.uz.about.contact.location.lat}")
    private String uzAboutContactLocationLatitude;

    @Value("${bot.ru.about.contact.location.long}")
    private String ruAboutContactLocationLongitude;

    @Value("${bot.ru.about.contact.location.lat}")
    private String ruAboutContactLocationLatitude;

    @Value("${bot.en.about.contact.location.long}")
    private String enAboutContactLocationLongitude;

    @Value("${bot.en.about.contact.location.lat}")
    private String enAboutContactLocationLatitude;

    @Value("${bot.uz.about.videos.use.file_id}")
    private String uzAboutVideosUseFileId;

    @Value("${bot.ru.about.videos.use.file_id}")
    private String ruAboutVideosUseFileId;

    @Value("${bot.en.about.videos.use.file_id}")
    private String enAboutVideosUseFileId;

    @Value("${bot.uz.about.videos.check.file_id}")
    private String uzAboutVideosCheckFileId;

    @Value("${bot.ru.about.videos.check.file_id}")
    private String ruAboutVideosCheckFileId;

    @Value("${bot.en.about.videos.check.file_id}")
    private String enAboutVideosCheckFileId;

    @Value("${bot.uz.about.videos.china_prog.file_id}")
    private String uzAboutVideosChinaProgFileId;

    @Value("${bot.ru.about.videos.china_prog.file_id}")
    private String ruAboutVideosChinaProgFileId;

    @Value("${bot.en.about.videos.china_prog.file_id}")
    private String enAboutVideosChinaProgFileId;

    @Value("${bot.uz.about.about.file_id}")
    private String uzAboutAboutFileId;

    @Value("${bot.ru.about.about.file_id}")
    private String ruAboutAboutFileId;

    @Value("${bot.en.about.about.file_id}")
    private String enAboutAboutFileId;

    @Value("${bot.uz.about.about.caption}")
    private String uzAboutAboutCaption;

    @Value("${bot.ru.about.about.caption}")
    private String ruAboutAboutCaption;

    @Value("${bot.en.about.about.caption}")
    private String enAboutAboutCaption;

    @Value("${bot.uz.about.services.avia.file_id}")
    private String uzAboutServicesAviaFileId;

    @Value("${bot.ru.about.services.avia.file_id}")
    private String ruAboutServicesAviaFileId;

    @Value("${bot.en.about.services.avia.file_id}")
    private String enAboutServicesAviaFileId;

    @Value("${bot.uz.about.services.avia.caption}")
    private String uzAboutServicesAviaCaption;

    @Value("${bot.ru.about.services.avia.caption}")
    private String ruAboutServicesAviaCaption;

    @Value("${bot.en.about.services.avia.caption}")
    private String enAboutServicesAviaCaption;

    @Value("${bot.uz.about.services.auto.file_id}")
    private String uzAboutServicesAutoFileId;

    @Value("${bot.ru.about.services.auto.file_id}")
    private String ruAboutServicesAutoFileId;

    @Value("${bot.en.about.services.auto.file_id}")
    private String enAboutServicesAutoFileId;

    @Value("${bot.uz.about.services.auto.caption}")
    private String uzAboutServicesAutoCaption;

    @Value("${bot.ru.about.services.auto.caption}")
    private String ruAboutServicesAutoCaption;

    @Value("${bot.en.about.services.auto.caption}")
    private String enAboutServicesAutoCaption;


    @Value("${bot.ru.chooseMenu}")
    private String ruChooseMenu;

    @Value("${bot.en.chooseMenu}")
    private String enChooseMenu;

    @Value("${bot.uz.search.cargo}")
    private String uzSearchCargo;

    @Value("${bot.ru.search.cargo}")
    private String ruSearchCargo;

    @Value("${bot.en.search.cargo}")
    private String enSearchCargo;

    @Value("${bot.uz.search.trek}")
    private String uzSearchTrek;

    @Value("${bot.ru.search.trek}")
    private String ruSearchTrek;

    @Value("${bot.en.search.trek}")
    private String enSearchTrek;

    @Value("${bot.uz.search.notFound}")
    private String uzSearchNotFound;

    @Value("${bot.ru.search.notFound}")
    private String ruSearchNotFound;

    @Value("${bot.en.search.notFound}")
    private String enSearchNotFound;

    @Value("${bot.uz.registration.name}")
    private String uzRegistrationName;

    @Value("${bot.ru.registration.name}")
    private String ruRegistrationName;

    @Value("${bot.en.registration.name}")
    private String enRegistrationName;

    @Value("${bot.uz.registration.phone}")
    private String uzRegistrationPhone;

    @Value("${bot.ru.registration.phone}")
    private String ruRegistrationPhone;

    @Value("${bot.en.registration.phone}")
    private String enRegistrationPhone;

    @Value("${bot.uz.registration.passportSeries}")
    private String uzRegistrationPassportSeries;

    @Value("${bot.ru.registration.passportSeries}")
    private String ruRegistrationPassportSeries;

    @Value("${bot.en.registration.passportSeries}")
    private String enRegistrationPassportSeries;

    @Value("${bot.uz.registration.pinfl}")
    private String uzRegistrationPinfl;

    @Value("${bot.ru.registration.pinfl}")
    private String ruRegistrationPinfl;

    @Value("${bot.en.registration.pinfl}")
    private String enRegistrationPinfl;

    @Value("${bot.uz.registration.dateOfBirth}")
    private String uzRegistrationDateOfBirth;

    @Value("${bot.ru.registration.dateOfBirth}")
    private String ruRegistrationDateOfBirth;

    @Value("${bot.en.registration.dateOfBirth}")
    private String enRegistrationDateOfBirth;

    @Value("${bot.uz.registration.address}")
    private String uzRegistrationAddress;

    @Value("${bot.ru.registration.address}")
    private String ruRegistrationAddress;

    @Value("${bot.en.registration.address}")
    private String enRegistrationAddress;

    @Value("${bot.uz.registration.branch}")
    private String uzRegistrationBranch;

    @Value("${bot.ru.registration.branch}")
    private String ruRegistrationBranch;

    @Value("${bot.en.registration.branch}")
    private String enRegistrationBranch;

    @Value("${bot.uz.registration.passport}")
    private String uzRegistrationPassport;

    @Value("${bot.ru.registration.passport}")
    private String ruRegistrationPassport;

    @Value("${bot.en.registration.passport}")
    private String enRegistrationPassport;

    @Value("${bot.uz.registration.passportBack}")
    private String uzRegistrationPassportBack;

    @Value("${bot.ru.registration.passportBack}")
    private String ruRegistrationPassportBack;

    @Value("${bot.en.registration.passportBack}")
    private String enRegistrationPassportBack;

    @Value("${bot.uz.registration.confirm}")
    private String uzRegistrationConfirm;

    @Value("${bot.ru.registration.confirm}")
    private String ruRegistrationConfirm;

    @Value("${bot.en.registration.confirm}")
    private String enRegistrationConfirm;

    @Value("${bot.uz.registration.confirmCaption}")
    private String uzRegistrationConfirmCaption;

    @Value("${bot.ru.registration.confirmCaption}")
    private String ruRegistrationConfirmCaption;

    @Value("${bot.en.registration.confirmCaption}")
    private String enRegistrationConfirmCaption;

    @Value("${bot.uz.registration.message}")
    private String uzRegistrationMessage;

    @Value("${bot.ru.registration.message}")
    private String ruRegistrationMessage;

    @Value("${bot.en.registration.message}")
    private String enRegistrationMessage;

    @Value("${bot.uz.registration.warehouse}")
    private String uzRegistrationWarehouse;

    @Value("${bot.ru.registration.warehouse}")
    private String ruRegistrationWarehouse;

    @Value("${bot.en.registration.warehouse}")
    private String enRegistrationWarehouse;

    @Value("${bot.uz.registration.info}")
    private String uzRegistrationWarehouseInfo;

    @Value("${bot.ru.registration.info}")
    private String ruRegistrationWarehouseInfo;

    @Value("${bot.en.registration.info}")
    private String enRegistrationWarehouseInfo;

    @Value("${bot.uz.registration.instruction_text}")
    private String uzInstructionText;

    @Value("${bot.ru.registration.instruction_text}")
    private String ruInstructionText;

    @Value("${bot.en.registration.instruction_text}")
    private String enInstructionText;

    @Value("${bot.uz.registration.instruction_text_last}")
    private String uzInstructionTextLast;

    @Value("${bot.ru.registration.instruction_text_last}")
    private String ruInstructionTextLast;

    @Value("${bot.en.registration.instruction_text_last}")
    private String enInstructionTextLast;
}
