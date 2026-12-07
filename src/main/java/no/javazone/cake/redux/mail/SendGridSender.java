package no.javazone.cake.redux.mail;

import com.sendgrid.*;
import no.javazone.cake.redux.Configuration;

import java.io.IOException;
import java.util.Optional;

public class SendGridSender implements MailSenderImplementation {
    private final MailToSend mailToSend;

    public SendGridSender(MailToSend mailToSend) {
        this.mailToSend = mailToSend;
    }

    /** The JSON body SendGrid receives for this mail (serialized with Jackson). */
    static String buildBody(MailToSend mailToSend) throws IOException {
        Email from = new Email(mailToSend.from, mailToSend.fromName);
        Content content = new Content("text/html", mailToSend.content);

        Mail mail = new Mail();

        mail.setFrom(from);
        mail.setSubject(mailToSend.subject);
        Personalization personalization = new Personalization();
        mailToSend.bcc.stream().map(Email::new).forEach(personalization::addBcc);
        mailToSend.to.stream().map(Email::new).forEach(personalization::addTo);
        mail.addPersonalization(personalization);
        mail.addContent(content);
        return mail.build();
    }

    @Override
    public boolean send() {
        SendGrid sg = new SendGrid(Optional.ofNullable(Configuration.sendGridKey()).orElseThrow(() -> new RuntimeException("Send grid key not set")));
        Request request = new Request();
        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(buildBody(mailToSend));
            Response response = sg.api(request);
            return true;
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}
