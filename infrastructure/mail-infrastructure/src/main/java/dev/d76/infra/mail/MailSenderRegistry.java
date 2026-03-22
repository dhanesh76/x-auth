package dev.d76.infra.mail;

import dev.d76.notification.contract.model.MailContentType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MailSenderRegistry {

    private final Map<MailContentType, MailSender> mailSenderRegistry;

    public MailSenderRegistry(List<MailSender> mailSenders) {
        this.mailSenderRegistry = mailSenders.stream().collect(
                Collectors.toMap(
                        MailSender::supportedType,
                        Function.identity()
                )
        );
    }

    public MailSender resolve(MailContentType type){
        MailSender sender = mailSenderRegistry.get(type);
        if (sender == null) {
            throw new IllegalArgumentException(
                    "No mail sender registered for type: " + type);
        }
        return sender;
    }
}
