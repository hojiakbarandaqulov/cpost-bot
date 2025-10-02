package uz.jdbc.cpostbot.service;

import org.springframework.stereotype.Service;
import uz.jdbc.cpostbot.entity.CargoIdSequence;
import uz.jdbc.cpostbot.enums.Region;
import uz.jdbc.cpostbot.repo.CargoIdSequenceRepo;

import java.util.Optional;

@Service
public class CargoIdSequenceService {
    private final CargoIdSequenceRepo cargoIdSequenceRepo;

    public CargoIdSequenceService(CargoIdSequenceRepo cargoIdSequenceRepo) {
        this.cargoIdSequenceRepo = cargoIdSequenceRepo;
    }

    public synchronized long incrementAndGet(Region region) {
        Optional<CargoIdSequence> optionalCargoIdSequence = cargoIdSequenceRepo.findByRegion(region);
        CargoIdSequence sequence;
        if (optionalCargoIdSequence.isEmpty()) {
            sequence = CargoIdSequence.builder()
                    .region(region)
                    .next(1L)
                    .build();
        } else {
            sequence = optionalCargoIdSequence.get();
            sequence.setNext(sequence.getNext() + 1);
        }
        return cargoIdSequenceRepo.save(sequence).getNext();
    }
}
