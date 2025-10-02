package uz.jdbc.cpostbot.repo;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.jdbc.cpostbot.entity.User;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByChatId(long chatId);

    Optional<User> findByAviaCargoId(String aviaCargoId);
    Optional<User> findByAutoCargoId(String autoCargoId);
}
