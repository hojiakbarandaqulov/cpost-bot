package uz.jdbc.cpostbot.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.jdbc.cpostbot.entity.Currency;

@Repository
public interface CurrencyRepo extends JpaRepository<Currency, Long> {

}
