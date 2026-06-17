package com.quickplants.quickplants.service;

import java.io.File;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class WelcomeEmailService {
    private static final Logger logger = LoggerFactory.getLogger(WelcomeEmailService.class);

    @Autowired
    JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.name}")
    private String appName;

    @Value("${app.support.email}")
    private String supportEmail;

    // String welcomeGraphicPath
    public void sendWelcomeEmail (String username, String userEmail) throws MessagingException {
        try{
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            //This throws an exception

            helper.setTo(userEmail);
            helper.setFrom(fromEmail);
            helper.setSubject("Welcome to " + appName + "!");

            String htmlContent = createWelcomeEmailContent(username);
            helper.setText(htmlContent, true); // true indicates HTML content

            // addWelcomeGraphic(helper, welcomeGraphicPath);

            // Send the email
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            logger.error("Failed to send welcome email to user: {} at {}", username, userEmail, e);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error sending welcome email to user: {} at {}", username, userEmail, e);
            throw new MessagingException("Failed to send welcome email", e);
        }

    }

    private String createWelcomeEmailContent(String username) {
            return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Welcome to %s</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        max-width: 600px;
                        margin: 0 auto;
                        padding: 20px;
                        background-color: #f4f4f4;
                    }
                    .container {
                        background-color: white;
                        padding: 30px;
                        border-radius: 10px;
                        box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        text-align: center;
                        color: #2c3e50;
                        margin-bottom: 30px;
                    }
                    .welcome-text {
                        font-size: 18px;
                        margin-bottom: 20px;
                    }
                    .username {
                        color: #3498db;
                        font-weight: bold;
                    }
                    .features {
                        background-color: #f8f9fa;
                        padding: 20px;
                        border-radius: 5px;
                        margin: 20px 0;
                    }
                    .footer {
                        text-align: center;
                        margin-top: 30px;
                        padding-top: 20px;
                        border-top: 1px solid #eee;
                        color: #666;
                        font-size: 14px;
                    }
                    .cta-button {
                        display: inline-block;
                        background-color: #3498db;
                        color: white;
                        padding: 12px 30px;
                        text-decoration: none;
                        border-radius: 5px;
                        margin: 20px 0;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🎉 Welcome to %s!</h1>
                    </div>
                    
                    <div class="welcome-text">
                        <p>Hi <span class="username">%s</span>,</p>
                        
                        <p>Welcome to our amazing platform! We're thrilled to have you join our community of users who are already experiencing the benefits of our service.</p>
                        
                        <p>Your account has been successfully created and you're all set to get started.</p>
                    </div>
                    
                    <div class="features">
                        <h3>🚀 What you can do now:</h3>
                        <ul>
                            <li>Complete your profile setup</li>
                            <li>Explore our feature-rich dashboard</li>
                            <li>Connect with other users</li>
                            <li>Access exclusive content and tools</li>
                        </ul>
                    </div>
                    
                    <div style="text-align: center;">
                        <a href="/login" class="cta-button">Get Started Now</a>
                    </div>
                    
                    <p>We've attached a special welcome graphic for you - feel free to share it on your social media!</p>
                    
                    <p>If you have any questions or need assistance, don't hesitate to reach out to our support team at <a href="mailto:%s">%s</a>.</p>
                    
                    <div class="footer">
                        <p>Thank you for choosing %s!</p>
                        <p>Best regards,<br>The %s Team</p>
                        <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                        <p><small>This is an automated message. Please do not reply directly to this email.</small></p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(appName, appName, username, supportEmail, supportEmail, appName, appName);
    }
    
    //Will implement this later
    // private void addWelcomeGraphic (MimeMessageHelper helper, String welcomeGraphicPath) throws MessagingException {
    //     try {
    //         if (welcomeGraphicPath.startsWith("classpath:")) {
    //             ClassPathResource resource = new ClassPathResource (welcomeGraphicPath.substring(10));
    //             if (resource.exists()) {
    //                 helper.addAttachment("welcome", resource);
    //                 logger.debug("Added welcome graphic from classpath: {}", welcomeGraphicPath);
    //                 return;                
    //             }
    //         }

    //         File file = new File (welcomeGraphicPath);
    //         if (file.exists() && file.isFile()) {
    //             FileSystemResource resource = new FileSystemResource(file);
    //             helper.addAttachment("welcome" , resource);
    //             logger.debug("Added welcome graphic from file system: {}", welcomeGraphicPath);
    //         }

    //     } catch (Exception e) {
    //         logger.error("Failed to attach welcome graphic: {}", welcomeGraphicPath, e);
    //     }
        
    // }

}