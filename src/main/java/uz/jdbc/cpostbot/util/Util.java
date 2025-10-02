package uz.jdbc.cpostbot.util;

import uz.jdbc.cpostbot.dto.ItemStatusDto;
import uz.jdbc.cpostbot.dto.TrekItemDto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;

public class Util {
    public static List<String> convert(List<TrekItemDto> itemDtos) {
        List<String> messages = new ArrayList<>();
        StringBuilder stringBuilder = new StringBuilder();
        int count = 0;
        for (int i = 0; i < itemDtos.size(); i++) {
            TrekItemDto trekItemDto = itemDtos.get(i);
            List<ItemStatusDto> dates = trekItemDto.getDates();
            String reduced = dates.stream()
                    .sorted(Comparator.comparing(ItemStatusDto::getDate))
                    .map(itemStatusDto -> String.format("%s: %s",
                            itemStatusDto.getStatus().equals("COLLECTING")
                                    ? "Xitoy omborida"
                                    : (itemStatusDto.getStatus().equals("ON_THE_WAY")
                                    ? "Yo'lga chiqqan sana" :
                                    "Toshkentga yetib kelgan sana"),
                            itemStatusDto.getDate().toString()))
                    .reduce("", (s, s2) -> String.format("%s\n%s", s, s2));
            stringBuilder.append(String.format("""
                            \uD83E\uDDFE Mahsulot: %s
                            \uD83C\uDD94 TrekID: %s
                            \uD83C\uDD94 CargoID: %s
                            \uD83D\uDD39 Partiya: %s
                            \uD83D\uDC41\u200D\uD83D\uDDE8 Soni: %s
                            Foto otchot: %s
                            %s
                            """,
                    trekItemDto.getName(),
                    trekItemDto.getTrekId(),
                    trekItemDto.getCargoId(),
                    trekItemDto.getPartyName(),
                    trekItemDto.getAmount().intValue(),
                    trekItemDto.getPhotoUrl() != null ? trekItemDto.getPhotoUrl() : "null",
                    reduced
            )).append("\n");
            ++count;

            if (count == 5) {
                count = 0;
                messages.add(stringBuilder.toString());
                stringBuilder = new StringBuilder();
            }
        }
        messages.add(stringBuilder.toString());
        return messages;
    }
}
