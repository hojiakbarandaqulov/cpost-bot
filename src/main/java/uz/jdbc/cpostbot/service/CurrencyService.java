package uz.jdbc.cpostbot.service;

import org.springframework.stereotype.Service;
import uz.jdbc.cpostbot.entity.Currency;
import uz.jdbc.cpostbot.repo.CurrencyRepo;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CurrencyService {
    private final CurrencyRepo currencyRepo;

    public CurrencyService(CurrencyRepo currencyRepo) {
        this.currencyRepo = currencyRepo;
    }

    public Optional<Currency> getCurrency() {
        return currencyRepo.findById(1L);
    }

    public Currency setCurrency(double rate) {
        Optional<Currency> optionalCurrency = getCurrency();
        if (optionalCurrency.isPresent()) {
            Currency currency = optionalCurrency.get();
            currency.setValue(BigDecimal.valueOf(rate));
            return currencyRepo.save(currency);
        } else {
            return currencyRepo.save(Currency.builder()
                    .value(BigDecimal.valueOf(rate))
                    .build());
        }
    }
}
