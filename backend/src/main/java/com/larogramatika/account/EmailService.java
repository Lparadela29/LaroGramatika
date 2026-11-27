package com.larogramatika.account;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Sends verification and reset emails through SMTP. Runs asynchronously so learners don't wait.
 * If SMTP is not configured (MAIL_HOST empty), the link is printed to the console for local testing.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String from;
    private final String mailHost;

    public EmailService(ObjectProvider<JavaMailSender> mailSender,
                        @Value("${app.mail.from}") String from,
                        @Value("${spring.mail.host:}") String mailHost) {
        this.mailSender = mailSender;
        this.from = from;
        this.mailHost = mailHost;
    }

    @Async
    public void sendVerification(String to, String nickname, String link) {
        send(to, "LaroGramatika: I-verify ang email",
                "Magandang araw!\n\nIdinagdag ang email na ito sa LaroGramatika account ni " + nickname
                        + ".\nPindutin ang link para i-verify:\n" + link
                        + "\n\nKung hindi mo ito ginawa, huwag pansinin ang email na ito.");
    }

    @Async
    public void sendPasswordReset(String to, String nickname, String link) {
        send(to, "LaroGramatika: Palitan ang password",
                "Magandang araw!\n\nMay humiling na palitan ang password ng LaroGramatika account ni " + nickname
                        + ".\nPindutin ang link sa loob ng 30 minuto:\n" + link
                        + "\n\nKung hindi mo ito hiniling, huwag pansinin ang email na ito.");
    }

    private void send(String to, String subject, String body) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null || mailHost == null || mailHost.isBlank()) {
            log.warn("SMTP not configured. Email to {} | {} | {}", to, subject, body);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            sender.send(msg);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
