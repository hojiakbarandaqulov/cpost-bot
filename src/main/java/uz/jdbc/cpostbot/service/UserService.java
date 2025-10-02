package uz.jdbc.cpostbot.service;


import org.springframework.stereotype.Service;
import uz.jdbc.cpostbot.entity.User;
import uz.jdbc.cpostbot.enums.Lang;
import uz.jdbc.cpostbot.enums.Role;
import uz.jdbc.cpostbot.enums.Status;
import uz.jdbc.cpostbot.repo.UserRepo;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepo userRepo;

    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public User saveAndReturn(long chatId) {
        Optional<User> byChatId = userRepo.findByChatId(chatId);
        return byChatId.orElseGet(() -> userRepo.save(User.builder()
                .chatId(chatId)
                .status(Status.LANG)
                .lang(Lang.NONE)
                .role(Role.CLIENT)
                .registered(false)
                .build()));
    }

    public Optional<User> findByChatId(long chatId) {
        return userRepo.findByChatId(chatId);
    }

    public void update(User user, Status status, Lang lang) {
        user.setStatus(status);
        user.setLang(lang);
        userRepo.save(user);
    }

    public User update(User user) {
        return userRepo.save(user);
    }

    public Optional<User> findById(long id) {
        return userRepo.findById(id);
    }

    public Optional<User> findByCargoId(String cargoId) {
        Optional<User> optionalUser = userRepo.findByAviaCargoId(cargoId);
        if (optionalUser.isPresent()) {
            return optionalUser;
        } else {
            return userRepo.findByAutoCargoId(cargoId);
        }
    }
}
