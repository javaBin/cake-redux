package no.javazone.cake.redux.mail;

import org.junit.Test;

import java.io.IOException;
import java.util.Collections;

import static org.junit.Assert.assertTrue;

// Exercises the SendGrid mail JSON, which is serialized with Jackson. Guards
// against a Jackson upgrade changing the request body.
public class SendGridSenderBodyTest {

    @Test
    public void bodyCarriesSubjectRecipientsAndHtmlContent() throws IOException {
        MailToSend mail = new MailToSend(
                "program@java.no", "Program", Collections.singletonList("bcc@java.no"),
                Collections.singletonList("speaker@java.no"), "Hello", "<p>hi</p>");

        String body = SendGridSender.buildBody(mail);

        assertTrue(body, body.contains("\"subject\":\"Hello\""));
        assertTrue(body, body.contains("\"email\":\"program@java.no\""));
        assertTrue(body, body.contains("\"email\":\"speaker@java.no\""));
        assertTrue(body, body.contains("\"email\":\"bcc@java.no\""));
        assertTrue(body, body.contains("\"type\":\"text/html\""));
        assertTrue(body, body.contains("\"value\":\"<p>hi</p>\""));
    }
}
