package uz.jdbc.cpostbot.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.jdbc.cpostbot.entity.CargoIdSequence;
import uz.jdbc.cpostbot.enums.Region;

import java.util.Optional;


@Repository
public interface CargoIdSequenceRepo extends JpaRepository<CargoIdSequence, Long> {
    Optional<CargoIdSequence> findByRegion(Region region);

}
