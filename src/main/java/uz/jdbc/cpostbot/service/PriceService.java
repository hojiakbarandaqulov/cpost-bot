package uz.jdbc.cpostbot.service;

import org.springframework.stereotype.Service;
import uz.jdbc.cpostbot.dto.PriceDto;
import uz.jdbc.cpostbot.dto.WeightDto;
import uz.jdbc.cpostbot.entity.Price;
import uz.jdbc.cpostbot.enums.Direction;
import uz.jdbc.cpostbot.enums.Where;
import uz.jdbc.cpostbot.repo.PriceRepo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PriceService {
    private final PriceRepo priceRepo;

    public PriceService(PriceRepo priceRepo) {
        this.priceRepo = priceRepo;
    }

    public List<Price> getAllPriceByDirectionAndWhere(Direction direction, Where where) {
        return priceRepo.findByDirectionAndWhere(direction, where);
    }

    public Optional<Price> setPrice(Direction direction, Where where, WeightDto weightDto, double price) {
        List<Price> prices = getAllPriceByDirectionAndWhere(direction, where);
        if (prices.isEmpty()) {
            return Optional.of(priceRepo.save(Price.builder()
                    .direction(direction)
                    .where(where)
                    .from(BigDecimal.valueOf(weightDto.getFromWeight()))
                    .to(BigDecimal.valueOf(weightDto.getToWeight()))
                    .price(BigDecimal.valueOf(price))
                    .extraPaymentUZS(BigDecimal.ZERO)
                    .build()));
        } else {
            double fromWeight = weightDto.getFromWeight();
            double toWeight = weightDto.getToWeight();

            List<Price> list = prices.stream()
                    .filter(p -> p.getFrom().doubleValue() == fromWeight && p.getTo().doubleValue() == toWeight)
                    .toList();
            if (list.isEmpty()) {
                List<Price> filteredPrices = prices.stream()
                        .filter(p -> fromWeight == p.getTo().doubleValue()).toList();
                if (filteredPrices.size() == 1) {
                    return Optional.of(priceRepo.save(
                            Price.builder()
                                    .direction(direction)
                                    .where(where)
                                    .from(BigDecimal.valueOf(weightDto.getFromWeight()))
                                    .to(BigDecimal.valueOf(weightDto.getToWeight()))
                                    .price(BigDecimal.valueOf(price))
                                    .extraPaymentUZS(BigDecimal.ZERO)
                                    .build()
                    ));
                } else {
                    return Optional.empty();
                }
            } else if (list.size() == 1) {
                Price defaultPrice = list.get(0);
                defaultPrice.setPrice(BigDecimal.valueOf(price));
                return Optional.of(priceRepo.save(defaultPrice));
            } else {
                return Optional.empty();
            }
        }
    }

    public Optional<Price> getPrice(Direction direction, Where where, BigDecimal weight) {
        List<Price> priceList = getAllPriceByDirectionAndWhere(direction, where);
        System.out.println("PriceList: " + priceList);
        List<Price> prices = priceList.stream()
                .filter(price -> weight.doubleValue() >= price.getFrom().doubleValue()
                        && weight.doubleValue() < price.getTo().doubleValue())
                .toList();
        System.out.println("Prices: " + prices);
        if (prices.size() == 1) {
            return Optional.of(prices.get(0));
        } else {
            return Optional.empty();
        }
    }
//
//    public List<Price> getPrice(Direction direction) {
//        return priceRepo.findByDirection(direction);
//    }
//
//    public Optional<Price> setPrice(Direction direction, WeightDto weightDto, PriceDto priceDto) {
//        List<Price> priceList = getPrice(direction);
//        if (priceList.isEmpty()) {
//            return Optional.of(priceRepo.save(buildPrice(direction, weightDto, priceDto)));
//        } else {
//            double fromWeight = weightDto.getFromWeight();
//            double toWeight = weightDto.getToWeight();
//
//            List<Price> list = priceList.stream()
//                    .filter(price -> price.getFrom().doubleValue() == fromWeight && price.getTo().doubleValue() == toWeight).toList();
//            if (list.isEmpty()) {
//                List<Price> prices = priceList.stream()
//                        .filter(price -> fromWeight == price.getTo().doubleValue()).toList();
//                if (prices.size() == 1) {
//                    return Optional.of(priceRepo.save(buildPrice(direction, weightDto, priceDto)));
//                } else {
//                    return Optional.empty();
//                }
//            } else if (list.size() == 1) {
//                Price price = list.get(0);
//                price.setToTashkentOffice(BigDecimal.valueOf(priceDto.getToTashkent()));
//                price.setToRegionCenter(BigDecimal.valueOf(priceDto.getToRegion()));
//                return Optional.of(priceRepo.save(price));
//            } else {
//                return Optional.empty();
//            }
//        }
//    }
//
//    private Price buildPrice(Direction direction, WeightDto weightDto, PriceDto priceDto) {
//        return Price.builder()
//                .direction(direction)
//                .from(BigDecimal.valueOf(weightDto.getFromWeight()))
//                .to(BigDecimal.valueOf(weightDto.getToWeight()))
//                .toTashkentOffice(BigDecimal.valueOf(priceDto.getToTashkent()))
//                .toRegionCenter(BigDecimal.valueOf(priceDto.getToRegion()))
//                .build();
//    }
}
