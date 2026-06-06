package ua.lpnu.taxipark.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.MessagingException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SmtpEmailNotifierTest {

    @BeforeAll
    public static void setUpClass() {
        System.setProperty("mail.smtp.host", "smtp.test.com");
        System.setProperty("mail.smtp.port", "1234");
        System.setProperty("mail.from", "testuser@test.com");
        System.setProperty("mail.password", "secretpassword");
        System.setProperty("mail.to", "receiver@test.com");
    }

    @Test
    public void testSendCriticalAlertUnconfigured() {
        System.clearProperty("mail.from");
        System.clearProperty("mail.password");
        System.clearProperty("mail.to");

        SmtpEmailNotifier.sendCriticalAlert("Test Subject", "Test Body");

        System.setProperty("mail.from", "testuser@test.com");
        System.setProperty("mail.password", "secretpassword");
        System.setProperty("mail.to", "receiver@test.com");
    }

    @Test
    public void testSendCriticalAlertWithConfiguredPassword() throws Exception {
        Constructor<SmtpEmailNotifier> constructor = SmtpEmailNotifier.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        SmtpEmailNotifier instance = constructor.newInstance();
        assertNotNull(instance);

        try (MockedStatic<Session> mockedSession = mockStatic(Session.class);
             MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {

            mockedSession.when(() -> Session.getInstance(any(Properties.class), any(Authenticator.class)))
                    .thenAnswer(invocation -> {
                        Properties props = invocation.getArgument(0);
                        assertEquals("true", props.getProperty("mail.smtp.auth"));
                        assertEquals("true", props.getProperty("mail.smtp.starttls.enable"));
                        assertEquals("smtp.test.com", props.getProperty("mail.smtp.host"));
                        assertEquals("1234", props.getProperty("mail.smtp.port"));

                        Authenticator auth = invocation.getArgument(1);
                        assertNotNull(auth);

                        Method getPasswordAuth = Authenticator.class.getDeclaredMethod("getPasswordAuthentication");
                        getPasswordAuth.setAccessible(true);
                        PasswordAuthentication pa = (PasswordAuthentication) getPasswordAuth.invoke(auth);
                        assertNotNull(pa);
                        assertEquals("testuser@test.com", pa.getUserName());
                        assertEquals("secretpassword", pa.getPassword());

                        return Session.getDefaultInstance(props);
                    });

            SmtpEmailNotifier.sendCriticalAlert("Subject", "Body");

            mockedTransport.when(() -> Transport.send(any())).thenThrow(new MessagingException("Connection failed"));
            SmtpEmailNotifier.sendCriticalAlert("Subject", "Body");
        }
    }
}
