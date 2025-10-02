package uz.jdbc.cpostbot.enums;

import lombok.Getter;

@Getter
public enum Region {
    TASHKENT_CITY("Toshkent shahri",
            "город Ташкент",
            "Tashkent city",
            "ATCP", "CP"),
    TASHKENT_REGION("Toshkent viloyati",
            "Ташкентская область",
            "Tashkent region",
            "ATT", "T"),
    ANDIJAN("Andijon viloyati",
            "Андижанская область",
            "Andijan region",
            "ATAN", "AN"),
    BUKHARA("Buxoro viloyati",
            "Бухарская область",
            "Bukhara region",
            "ATB", "B"),
    FERGHANA("Farg'ona viloyati",
            "Ферганская область",
            "Fergana region",
            "ATF", "F"),
    JIZZAKH("Jizzax viloyati",
            "Джизакская область",
            "Jizzakh region",
            "ATJ", "J"),
    KARAKALPAKSTAN("Qoraqalpog'iston Respublikasi",
            "Республика Каракалпакстан",
            "Republic of Karakalpakstan",
            "ATR", "R"),
    KOKAND("Qo'qon shahri",
            "город Коканд",
            "Kokand city",
            "ATL", "L"),
    NAMANGAN("Namangan viloyati",
            "Наманганская область",
            "Namangan region",
            "ATNA", "NA"),
    NAVOI("Navoiy viloyati",
            "Навоийская область",
            "Navoi region",
            "ATV", "V"),
    QASHQADARYA("Qashqadaryo viloyati",
            "Кашкадарьинская область",
            "Kashkadarya region",
            "ATZ", "Z"),
    SAMARQAND("Samarqand viloyati",
            "Самаркандская область",
            "Samarkand region",
            "ATSM", "SM"),
    SIRDARYA("Sirdaryo viloyati",
            "Сырдарьинская область",
            "Syrdarya region",
            "ATY", "Y"),
    SURXANDARYA("Surxandaryo viloyati",
            "Сурхандарьинская область",
            "Surkhandarya region",
            "ATW", "W"),
    XORAZM("Xorazm viloyati",
            "Хорезмская область",
            "Khorezm region",
            "ATX", "X");

    private final String uzRegionName;
    private final String ruRegionName;
    private final String enRegionName;
    private final String autoCode;
    private final String aviaCode;

    Region(String uzRegionName, String ruRegionName, String enRegionName, String autoCode, String aviaCode) {
        this.uzRegionName = uzRegionName;
        this.ruRegionName = ruRegionName;
        this.enRegionName = enRegionName;
        this.autoCode = autoCode;
        this.aviaCode = aviaCode;
    }
}
