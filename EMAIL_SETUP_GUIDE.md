# Email Notification System Setup Guide

## Overview
The NextHire platform now includes a comprehensive real-time email notification system that automatically sends professional HTML emails for key events.

## Features
✅ **User applies for a job** - Confirmation email to user + notification email to HR  
✅ **HR shortlists a user** - Congratulations email to user  
✅ **HR rejects a user** - Update email to user  
✅ **User clears an exam** (score ≥ 60%) - Success email to user  
✅ **User fails an exam** (score < 60%) - Encouragement email to user  
✅ **HR posts a new job** - Notification email to all users  

## Email Configuration

### Step 1: Gmail Setup (Recommended)

1. **Enable 2-Factor Authentication** on your Gmail account
2. **Generate an App Password**:
   - Go to: https://myaccount.google.com/apppasswords
   - Select "Mail" and "Other (Custom name)"
   - Enter "NextHire" as the name
   - Copy the generated 16-character password

3. **Update `application.properties`**:
   ```properties
   spring.mail.host=smtp.gmail.com
   spring.mail.port=587
   spring.mail.username=your-email@gmail.com
   spring.mail.password=your-16-character-app-password
   spring.mail.properties.mail.smtp.auth=true
   spring.mail.properties.mail.smtp.starttls.enable=true
   spring.mail.properties.mail.smtp.starttls.required=true
   ```

### Step 2: Other Email Providers

#### Outlook/Hotmail
```properties
spring.mail.host=smtp-mail.outlook.com
spring.mail.port=587
spring.mail.username=your-email@outlook.com
spring.mail.password=your-password
```

#### Yahoo Mail
```properties
spring.mail.host=smtp.mail.yahoo.com
spring.mail.port=587
spring.mail.username=your-email@yahoo.com
spring.mail.password=your-app-password
```

#### Custom SMTP Server
```properties
spring.mail.host=your-smtp-server.com
spring.mail.port=587
spring.mail.username=your-username
spring.mail.password=your-password
```

## Email Templates

All email templates are located in: `src/main/resources/templates/email/`

- `job_application.html` - User application confirmation
- `hr_application_notification.html` - HR notification for new application
- `shortlisted.html` - User shortlisted notification
- `rejected.html` - User rejection notification
- `exam_cleared.html` - Exam passed notification
- `exam_failed.html` - Exam failed notification
- `new_job_posted.html` - New job opportunity notification

## How It Works

### Automatic Email Triggers

1. **User Applies for Job** (`ApplicationController`)
   - User receives: "Application Submitted Successfully"
   - HR receives: "New Candidate Application"

2. **HR Updates Application Status** (`HrApplicationsController`)
   - If SHORTLISTED: User receives congratulations email
   - If REJECTED: User receives rejection email

3. **User Completes Exam** (`UserQuizController`)
   - If score ≥ 60%: User receives "Exam Cleared" email
   - If score < 60%: User receives "Keep Practicing" email

4. **HR Posts New Job** (`JobController`)
   - All users receive "New Job Opportunity" email

## Technical Details

- **Async Processing**: All emails are sent asynchronously using Spring's `@Async` annotation
- **HTML Templates**: Professional HTML emails using Thymeleaf templates
- **Error Handling**: Email failures are logged but don't interrupt the main flow
- **Thread Pool**: Configured with 2-5 threads for email processing

## Testing

1. **Test Email Sending**:
   - Apply for a job → Check user email
   - Shortlist a user → Check user email
   - Complete an exam → Check user email
   - Post a new job → Check all user emails

2. **Check Logs**:
   - Look for `[EmailService]` messages in console
   - Successful: `[EmailService] HTML email sent to: user@example.com`
   - Errors: `[EmailService] Error sending email...`

## Troubleshooting

### Emails Not Sending

1. **Check SMTP Configuration**:
   - Verify username and password in `application.properties`
   - Ensure port 587 is not blocked by firewall

2. **Gmail Issues**:
   - Make sure you're using an App Password, not your regular password
   - Check that "Less secure app access" is enabled (if not using App Password)

3. **Check Logs**:
   - Look for `[EmailService] Error` messages
   - Common errors: Authentication failed, Connection timeout

### Email Goes to Spam

- Use a professional email address
- Configure SPF/DKIM records for your domain
- Avoid spam trigger words in subject lines

## Security Notes

- **Never commit email passwords to Git**
- Use environment variables or secure configuration management
- Consider using a dedicated email service (SendGrid, Mailgun, AWS SES) for production

## Production Recommendations

1. **Use Email Service Provider**:
   - SendGrid (free tier: 100 emails/day)
   - Mailgun (free tier: 5,000 emails/month)
   - AWS SES (very affordable)

2. **Rate Limiting**:
   - Implement rate limiting for bulk emails
   - Use email queues for better reliability

3. **Monitoring**:
   - Track email delivery rates
   - Monitor bounce rates
   - Set up alerts for email failures

## Support

For issues or questions, check the application logs or contact the development team.

