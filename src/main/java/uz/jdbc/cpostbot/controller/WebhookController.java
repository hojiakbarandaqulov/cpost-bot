/*
package uz.jdbc.cpostbot.controller;

import org.springframework.web.bind.annotation.*;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import uz.jdbc.cpostbot.bot.Bot;

@RestController
public class WebhookController {

    private final Bot bot;

    public WebhookController(Bot bot) {
        this.bot = bot;
    }

    @PostMapping("/webhook")
    public BotApiMethod<?> onUpdateReceived(@RequestBody Update update) {
        return bot.onWebhookUpdateReceived(update);
    }

}
*/
