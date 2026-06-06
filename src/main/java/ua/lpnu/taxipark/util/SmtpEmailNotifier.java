package ua.lpnu.taxipark.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * Утиліта для відправлення email-сповіщень про критичні помилки.
 * Конфігурація зчитується із системних властивостей (System.getProperty):
 * <ul>
 *   <li>{@code mail.smtp.host} — SMTP сервер (за замовчуванням smtp.gmail.com)</li>
 *   <li>{@code mail.smtp.port} — порт (за замовчуванням 587)</li>
 *   <li>{@code mail.from} — адреса відправника</li>
 *   <li>{@code mail.password} — пароль відправника</li>
 *   <li>{@code mail.to} — адреса отримувача</li>
 * </ul>
 */
public final class SmtpEmailNotifier {

    private static final Logger LOG = LogManager.getLogger(SmtpEmailNotifier.class);

    private SmtpEmailNotifier() {
    }

    /**
     * Надіслати критичне сповіщення на email.
     * Якщо конфігурація відсутня — тільки логує попередження.
     */
    public static void sendCriticalAlert(String subject, String body) {
        String from = System.getProperty("mail.from");
        String password = System.getProperty("mail.password");
        String to = System.getProperty("mail.to");

        if (from == null || password == null || to == null) {
            LOG.warn("Email-нотифікація не налаштована. Тема: {}", subject);
            return;
        }

        String host = System.getProperty("mail.smtp.host", "smtp.gmail.com");
        String port = System.getProperty("mail.smtp.port", "587");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject("[TAXIPARK CRITICAL] " + subject);
            message.setText(body);
            Transport.send(message);
            LOG.info("Email-нотифікацію надіслано на {}", to);
        } catch (MessagingException e) {
            LOG.error("Не вдалося надіслати email: {}", e.getMessage(), e);
        }
    }
}
