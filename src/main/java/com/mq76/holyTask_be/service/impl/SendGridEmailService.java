package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.service.EmailService;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SendGridEmailService implements EmailService {

    @Value("${sendgrid.api-key}")
    private String apiKey;

    @Value("${sendgrid.from-email}")
    private String fromEmail;

    @Value("${sendgrid.from-name}")
    private String fromName;

    @Override
    public void send(String to, String subject, String plainContent) throws IOException {
        String htmlContent = """
        <p>%s</p>
        <p>🙏 Xin lưu ý đến lịch trình của bạn.</p>
        """.formatted(plainContent.replace("\n", "<br>"));

        Mail mail = new Mail();
        mail.setFrom(new Email(fromEmail, fromName));
        mail.setSubject(subject);

        Personalization personalization = new Personalization();
        personalization.addTo(new Email(to));
        mail.addPersonalization(personalization);

        // dual-content: text/plain + text/html
        mail.addContent(new Content("text/plain", plainContent));
        mail.addContent(new Content("text/html", htmlContent));

        mail.addHeader("X-Mailer", "HolyTask Notification");
        mail.addHeader("X-Priority", "1");
        mail.addHeader("Precedence", "bulk");

        Request request = new Request();
        request.setMethod(Method.POST);
        request.setEndpoint("mail/send");
        request.setBody(mail.build());

        Response response = new SendGrid(apiKey).api(request);
        log.info("SendGrid status: {}", response.getStatusCode());

        if (response.getStatusCode() >= 400) {
            throw new IOException("SendGrid error: " + response.getBody());
        }
    }
}
