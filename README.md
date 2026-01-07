# Recruiter Mailer Application

A Spring Boot application for managing and tracking recruitment email campaigns.

## Features

- ✅ Import recruiters from Excel files
- ✅ Send personalized emails with resume attachments
- ✅ Track email opens with pixel tracking
- ✅ Automatic follow-up emails for non-responders
- ✅ Mark recipients as ignored after specified period
- ✅ Manual reply tracking via API
- ✅ Dashboard statistics
- ✅ H2 database for local testing
- ✅ Configurable email throttling to avoid spam flags

## Tech Stack

- Java 17
- Spring Boot 4.0.1
- Spring Data JPA
- Spring Mail
- Thymeleaf (email templates)
- Apache POI (Excel processing)
- H2 Database
- Lombok

## Project Structure

```
src/main/java/com/gorasr6/recruiter_mailer/
├── config/              # Application configuration
├── controller/          # REST controllers
├── domain/              # JPA entities
├── repository/          # Data repositories
├── service/             # Business logic
└── RecruiterMailerApplication.java

src/main/resources/
├── templates/email/     # Thymeleaf email templates
└── application.yml      # Application configuration
```

## Setup Instructions

### 1. Configure Application

Edit `src/main/resources/application.yml`:

```yaml
app:
  email:
    from-address: your-email@example.com
    from-name: Your Name
```

### 2. Add Your Resume

Place your resume PDF in the `resume/` directory:
```
resume/resume.pdf
```

### 3. Setup Email Server

**For Local Testing (MailHog - Recommended):**

Install MailHog:
```bash
# macOS
brew install mailhog

# Start MailHog
mailhog
```

MailHog UI: http://localhost:8025
MailHog SMTP: localhost:1025

The application is already configured for MailHog by default.

**For Production (Gmail):**

1. Enable 2-factor authentication on Gmail
2. Generate App Password: https://myaccount.google.com/apppasswords
3. Update `application.yml`:

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

### 4. Prepare Excel File

Create an Excel file with the following columns:

| email | firstName | lastName |
|-------|-----------|----------|
| recruiter1@company.com | John | Doe |
| recruiter2@company.com | Jane | Smith |

### 5. Customize Email Templates

Edit these files to personalize your emails:
- `src/main/resources/templates/email/initial.html` - Initial outreach
- `src/main/resources/templates/email/followup.html` - Follow-up email

Replace placeholders:
- `[Your Name]`
- `[X] years of experience`
- `[your-email@example.com]`
- `[Your Phone]`
- `[linkedin.com/in/yourprofile]`
- `[github.com/yourusername]`

## Running the Application

### Build the Project

```bash
./mvnw clean install
```

### Run the Application

```bash
./mvnw spring-boot:run
```

The application will start on http://localhost:8080

## API Endpoints

### Admin Endpoints

#### Import Recruiters from Excel
```bash
curl -X POST http://localhost:8080/admin/import \
  -F "file=@recruiters.xlsx"
```

#### Get Statistics
```bash
curl http://localhost:8080/admin/stats
```

#### View All Recipients
```bash
curl http://localhost:8080/admin/recipients
```

#### View Recipients by Status
```bash
curl http://localhost:8080/admin/recipients/status/NEW
curl http://localhost:8080/admin/recipients/status/SENT
curl http://localhost:8080/admin/recipients/status/OPENED
```

#### Send Initial Emails to All NEW Recipients
```bash
curl -X POST http://localhost:8080/admin/send-initial
```

#### Send Email to Specific Recipient
```bash
curl -X POST http://localhost:8080/admin/recipients/{id}/send
```

#### Mark Recipient as Replied
```bash
curl -X POST http://localhost:8080/admin/recipients/{id}/replied
```

### Tracking Endpoint

The tracking pixel is automatically embedded in emails:
```
GET /t/{token}.gif
```

## Database Access

H2 Console: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:file:./data/recruiterdb`
- Username: `sa`
- Password: (leave empty)

## Recipient Status Workflow

```
NEW → SENT → OPENED → FOLLOWUP_SENT → REPLIED/IGNORED
```

- **NEW**: Imported from Excel, not yet contacted
- **SENT**: Initial email sent
- **OPENED**: Recipient opened the email (tracked via pixel)
- **FOLLOWUP_SENT**: Follow-up email sent (after X hours)
- **REPLIED**: Manually marked as replied
- **IGNORED**: No reply after follow-up (after Y days)

## Scheduled Jobs

### Follow-up Job
- **Schedule**: Every hour (cron: `0 0 * * * *`)
- **Action**: Sends follow-up emails to recipients who opened but didn't reply
- **Trigger**: After 48 hours (configurable)

### Ignore Job
- **Schedule**: Daily at 2 AM (cron: `0 0 2 * * *`)
- **Action**: Marks recipients as ignored if no reply after follow-up
- **Trigger**: After 7 days (configurable)

## Configuration Options

### Email Settings
```yaml
app:
  email:
    throttle-min-ms: 300    # Minimum delay between emails
    throttle-max-ms: 800    # Maximum delay between emails
```

### Follow-up Timing
```yaml
app:
  followup:
    after-hours: 48  # Hours to wait before follow-up
  ignore:
    after-days: 7    # Days to wait before marking ignored
```

### Tracking
```yaml
app:
  tracking:
    base-url: http://localhost:8080  # Change for production
```

## Usage Flow

1. **Import recruiters** from Excel file
2. **Customize email templates** with your information
3. **Send initial emails** (manually or all at once)
4. **Monitor opens** via tracking pixel
5. **Automatic follow-ups** for opened emails without reply
6. **Mark replies** manually via API
7. **View statistics** and recipient status

## Testing with MailHog

1. Start MailHog: `mailhog`
2. Run the application
3. Send test emails
4. View emails in MailHog UI: http://localhost:8025
5. Click tracking pixel to test open tracking

## Production Deployment

1. **Change tracking base URL**:
   ```yaml
   app:
     tracking:
       base-url: https://yourdomain.com
   ```

2. **Configure real SMTP** (Gmail, SendGrid, etc.)

3. **Use production database** (PostgreSQL, MySQL)
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/recruiterdb
       username: dbuser
       password: dbpassword
     jpa:
       hibernate:
         ddl-auto: validate
   ```

4. **Secure admin endpoints** with Spring Security

## Monitoring

Health check: http://localhost:8080/actuator/health

Metrics: http://localhost:8080/actuator/metrics

## Troubleshooting

### Emails not sending
- Check SMTP configuration in `application.yml`
- Check MailHog is running (for local testing)
- Check application logs

### Tracking pixel not working
- Verify `app.tracking.base-url` is correct
- Check recipient opened email in HTML-enabled client
- Some email clients block images by default

### Excel import failing
- Ensure Excel format matches: email, firstName, lastName
- Check file is .xlsx format
- Verify email addresses are valid

## Future Enhancements

- [ ] Add Spring Security for admin endpoints
- [ ] Build web UI dashboard
- [ ] Automatic IMAP reply detection
- [ ] Email template versioning
- [ ] A/B testing for subject lines
- [ ] Export reports to CSV
- [ ] Integration with CRM systems
- [ ] Rate limiting per domain
- [ ] Blacklist management

## License

This project is for personal use.

## Contact

For questions or suggestions, please open an issue.

