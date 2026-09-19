package soa.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendCredentialsEmail(
            String toEmail,
            String username,
            String password,
            String role) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom("nivassivala61@gmail.com");
        message.setTo(toEmail);
        message.setSubject("Welcome to SpendWise Financial Analytics");

        String emailBody =
                "Welcome to SpendWise Financial Analytics!\n\n"
                + "Your account has been created by the administrator.\n\n"
                + "Login Credentials\n"
                + "-------------------------\n"
                + "Username: " + username + "\n"
                + "Temporary Password: " + password + "\n"
                + "Role: " + role + "\n\n"
                + "Login URL:\n"
                + "http://localhost:5173/login\n\n"
                + "Please keep these credentials secure.\n"
                + "Please change your password after your first login.\n\n"
                + "Regards,\n"
                + "SpendWise Financial Analytics";

        message.setText(emailBody);

        mailSender.send(message);
    }
}