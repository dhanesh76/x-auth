package dev.d76.infra.mail;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.List;

@AutoConfiguration
public class MailInfraAutoConfiguration {

    @Bean
    MailSenderRegistry mailSenderRegistry(List<MailSender> mailSenderList){
        return new MailSenderRegistry(mailSenderList);
    }

    @Bean
    HtmlMailSender htmlMailSender(JavaMailSender javaMailSender){
        return new HtmlMailSender(javaMailSender);
    }

    @Bean
    TextMailSender textMailSender(JavaMailSender javaMailSender){
        return new TextMailSender(javaMailSender);
    }
}
