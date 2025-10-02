package uz.jdbc.cpostbot.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.jdbc.cpostbot.entity.RegistrationRequest;
import uz.jdbc.cpostbot.enums.RegistrationStatus;

import java.util.Optional;


@Repository
public interface RegistrationRequestRepo extends JpaRepository<RegistrationRequest, Long> {
    boolean existsByStatus(RegistrationStatus status);
}
