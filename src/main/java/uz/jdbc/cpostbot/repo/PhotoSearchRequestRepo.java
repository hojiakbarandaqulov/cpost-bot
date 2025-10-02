package uz.jdbc.cpostbot.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.jdbc.cpostbot.entity.PhotoSearchRequest;

@Repository
public interface PhotoSearchRequestRepo extends JpaRepository<PhotoSearchRequest, Long> {
}
