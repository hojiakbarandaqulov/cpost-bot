package uz.jdbc.cpostbot.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.jdbc.cpostbot.entity.Price;
import uz.jdbc.cpostbot.enums.Direction;
import uz.jdbc.cpostbot.enums.Where;

import java.util.List;

@Repository
public interface PriceRepo extends JpaRepository<Price, Long> {
    List<Price> findByDirectionAndWhere(Direction direction, Where where);
}
