# 📧 Recruiter Mailer - Complete Build Summary

## ✅ What I Built

A production-ready Spring Boot application for automated recruiter outreach with email tracking and follow-ups.

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│                  Excel Import                        │
│          (recruiters.xlsx → Database)                │
└────────────────┬────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────┐
│              Send Initial Emails                     │
│        (with resume attachment + tracking)           │
└────────────────┬────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────┐
│             Track Email Opens                        │
│           (1x1 pixel tracking)                       │
└────────────────┬────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────┐
│        Automatic Follow-ups (48 hours)               │
│      (for opened emails without reply)               │
└────────────────┬────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────┐
│         Mark as Ignored (7 days)                     │
│    (no reply after follow-up → ignored)              │
└─────────────────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
recruiter-mailer/
├── src/main/java/com/gorasr6/recruiter_mailer/
│   ├── config/
│   │   ├── AppProperties.java          # App configuration
│   │   └── SchedulingConfig.java       # Enable scheduling
│   ├── controller/
│   │   ├── AdminController.java        # REST API endpoints
│   │   └── TrackingController.java     # Pixel tracking endpoint
│   ├── domain/
│   │   ├── Recipient.java              # JPA entity
│   │   └── RecipientStatus.java        # Status enum
│   ├── repository/
│   │   └── RecipientRepository.java    # Data access
│   ├── service/
│   │   ├── EmailSenderService.java     # Email sending logic
│   │   ├── ExcelImportService.java     # Excel parsing
│   │   ├── FollowupSchedulerService.java # Scheduled jobs
│   │   └── TrackingService.java        # Open tracking
│   └── RecruiterMailerApplication.java # Main app
├── src/main/resources/
│   ├── templates/email/
│   │   ├── initial.html                # Initial email template
│   │   └── followup.html               # Follow-up template
│   └── application.yml                 # Configuration
├── resume/
│   └── resume.pdf                      # Your resume (add this)
├── data/                               # H2 database files
├── README.md                           # Full documentation
├── QUICKSTART.md                       # Quick start guide
├── start.sh                            # Easy start script
└── test.sh                             # API test script
```

---

## 🎯 Key Features Implemented

### ✅ Core Features
- **Excel Import**: Upload .xlsx files with recruiter data
- **Personalized Emails**: Thymeleaf templates with firstName/lastName
- **Resume Attachment**: Automatic PDF attachment
- **Email Tracking**: 1x1 transparent pixel tracking
- **Follow-up Automation**: Scheduled follow-ups after 48 hours
- **Ignore Automation**: Auto-mark ignored after 7 days
- **Manual Reply Marking**: API endpoint to mark replies
- **Statistics Dashboard**: Real-time status tracking
- **Throttling**: 300-800ms delays to avoid spam flags

### ✅ Technical Features
- **Spring Boot 4.0.1** (Java 17)
- **Spring Data JPA** (H2 database)
- **Spring Mail** (SMTP integration)
- **Apache POI** (Excel processing)
- **Thymeleaf** (HTML email templates)
- **Scheduled Jobs** (cron-based automation)
- **RESTful API** (full admin control)
- **Actuator** (health monitoring)

---

## 📊 Database Schema

```sql
CREATE TABLE recipients (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    tracking_token VARCHAR(255) NOT NULL UNIQUE,
    sent_at TIMESTAMP,
    opened_at TIMESTAMP,
    followup_sent_at TIMESTAMP,
    ignored_at TIMESTAMP,
    replied_at TIMESTAMP,
    message_id VARCHAR(255),
    open_user_agent TEXT,
    open_ip VARCHAR(45)
);
```

### Status Flow:
```
NEW → SENT → OPENED → FOLLOWUP_SENT → REPLIED/IGNORED
```

---

## 🔌 API Endpoints

### Import & Management
- `POST /admin/import` - Upload Excel file
- `GET /admin/recipients` - List all recipients
- `GET /admin/recipients/status/{status}` - Filter by status
- `GET /admin/stats` - Get dashboard statistics

### Email Operations
- `POST /admin/send-initial` - Send to all NEW recipients
- `POST /admin/recipients/{id}/send` - Send to specific recipient
- `POST /admin/recipients/{id}/replied` - Mark as replied

### Tracking
- `GET /t/{token}.gif` - Tracking pixel (embedded in emails)

### Monitoring
- `GET /actuator/health` - Health check
- `GET /actuator/metrics` - Application metrics

---

## ⚙️ Configuration (application.yml)

```yaml
app:
  resume:
    path: resume/resume.pdf          # Resume location
  
  tracking:
    base-url: http://localhost:8080  # Change for production
  
  followup:
    after-hours: 48                  # Follow-up delay
  
  ignore:
    after-days: 7                    # Ignore delay
  
  email:
    from-address: your-email@example.com
    from-name: Your Name
    subject: "Software Engineering Opportunities"
    followup-subject: "Following up..."
    throttle-min-ms: 300             # Min delay between emails
    throttle-max-ms: 800             # Max delay between emails
```

---

## 🚀 How to Use

### 1. First Time Setup

```bash
# Install MailHog (for testing)
brew install mailhog

# Add your resume
cp your-resume.pdf resume/resume.pdf

# Update configuration
# Edit: src/main/resources/application.yml
# - Set your email address
# - Set your name

# Customize email templates
# Edit: src/main/resources/templates/email/initial.html
# Edit: src/main/resources/templates/email/followup.html
```

### 2. Start Application

```bash
# Terminal 1: Start MailHog
mailhog

# Terminal 2: Start Application
./start.sh
```

### 3. Import Recruiters

Create `recruiters.xlsx`:
| email | firstName | lastName |
|-------|-----------|----------|
| recruiter@company.com | John | Doe |

```bash
curl -X POST http://localhost:8080/admin/import \
  -F "file=@recruiters.xlsx"
```

### 4. Send Emails

```bash
curl -X POST http://localhost:8080/admin/send-initial
```

### 5. Monitor

- **Emails**: http://localhost:8025 (MailHog)
- **Database**: http://localhost:8080/h2-console
- **Health**: http://localhost:8080/actuator/health
- **Stats**: `curl http://localhost:8080/admin/stats`

---

## 🎓 Excel Format

Your Excel file must have exactly these columns:

| Column | Required | Description |
|--------|----------|-------------|
| email | Yes | Recruiter's email address |
| firstName | Yes | First name for personalization |
| lastName | Yes | Last name for personalization |

**Example:**
```
email                    | firstName | lastName
john.doe@techcorp.com   | John      | Doe
jane.smith@startup.com  | Jane      | Smith
```

---

## 🔄 Automated Jobs

### Follow-up Job
- **Schedule**: Every hour (`0 0 * * * *`)
- **Trigger**: 48 hours after email opened
- **Condition**: Opened + No reply
- **Action**: Send follow-up email

### Ignore Job
- **Schedule**: Daily at 2 AM (`0 0 2 * * *`)
- **Trigger**: 7 days after follow-up sent
- **Condition**: Follow-up sent + No reply
- **Action**: Mark as IGNORED

---

## 📧 Email Templates

### Initial Email Template
Location: `src/main/resources/templates/email/initial.html`

**Features:**
- Personalized greeting with first name
- Professional summary
- Skills list
- Call-to-action
- Resume attachment
- Tracking pixel

### Follow-up Email Template
Location: `src/main/resources/templates/email/followup.html`

**Features:**
- Polite follow-up message
- Key highlights
- Another CTA
- Tracking pixel

**Customize these templates with:**
- Your actual experience
- Your real contact information
- Your LinkedIn/GitHub profiles
- Your specific skills

---

## 🧪 Testing

### Automated Test Script

```bash
./test.sh
```

This script will:
1. Check health
2. Get statistics
3. Create sample Excel file
4. Import recruiters
5. View recipients
6. Optionally send test emails

### Manual Testing

```bash
# 1. Import test data
curl -X POST http://localhost:8080/admin/import \
  -F "file=@test-recruiters.xlsx"

# 2. Check stats
curl http://localhost:8080/admin/stats

# 3. Send emails
curl -X POST http://localhost:8080/admin/send-initial

# 4. View in MailHog
open http://localhost:8025

# 5. Mark as replied
curl -X POST http://localhost:8080/admin/recipients/1/replied

# 6. Check stats again
curl http://localhost:8080/admin/stats
```

---

## 🌐 Production Deployment

### 1. Use Real SMTP (Gmail Example)

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password  # Generate from Google
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

### 2. Update Tracking URL

```yaml
app:
  tracking:
    base-url: https://yourdomain.com
```

### 3. Use Production Database

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/recruiterdb
    username: dbuser
    password: dbpassword
  jpa:
    hibernate:
      ddl-auto: validate  # Don't auto-create in prod
```

### 4. Add Security

Consider adding Spring Security to protect admin endpoints.

---

## 💡 Suggestions & Best Practices

### 1. Email Personalization
- Update templates with your real information
- Add industry-specific skills
- Mention specific projects/achievements
- Keep it concise (recruiters are busy)

### 2. Timing
- Adjust follow-up delay based on industry norms
- Consider time zones when sending
- Avoid weekends for initial sends

### 3. Volume Management
- Start small (10-20 recruiters)
- Monitor open rates
- Adjust subject lines based on performance
- Keep throttling enabled

### 4. Tracking
- Remember: email clients may block images
- Open rates aren't 100% accurate
- Manual reply checking is still needed

### 5. Legal Compliance
- Include unsubscribe mechanism (future enhancement)
- Follow CAN-SPAM Act guidelines
- Respect privacy regulations (GDPR if applicable)

### 6. Enhancements to Consider

**Easy Wins:**
- [ ] Add Spring Security for admin endpoints
- [ ] Build simple web UI (React/Vue)
- [ ] Export reports to CSV
- [ ] Email preview before sending

**Advanced:**
- [ ] IMAP reply detection (automatic)
- [ ] A/B testing for subject lines
- [ ] Email template versioning
- [ ] CRM integration (Salesforce, HubSpot)
- [ ] Rate limiting per domain
- [ ] Blacklist/whitelist management
- [ ] Bounce detection
- [ ] Multi-language support

**Nice to Have:**
- [ ] Email scheduling (send at specific times)
- [ ] Bulk operations UI
- [ ] Email analytics dashboard
- [ ] Template editor in UI
- [ ] Webhook notifications
- [ ] Slack/Discord notifications on replies

---

## 🐛 Common Issues & Solutions

### Issue: MailHog not starting
```bash
killall mailhog
mailhog
```

### Issue: Port 8080 already in use
```bash
lsof -ti:8080 | xargs kill -9
```

### Issue: Resume not found
- Check path in `application.yml`
- Verify file exists: `ls -la resume/`

### Issue: Emails not sending
- Verify SMTP configuration
- Check MailHog is running
- Look at application logs

### Issue: Tracking not working
- Verify tracking URL is accessible
- Check if recipient's email client blocks images
- Test with MailHog first

---

## 📚 Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Apache POI**: https://poi.apache.org/
- **MailHog**: https://github.com/mailhog/MailHog
- **Thymeleaf**: https://www.thymeleaf.org/

---

## 🎉 Success Metrics

Track these to measure success:
- Import rate (valid emails imported)
- Send rate (successfully sent)
- Open rate (tracking pixel triggered)
- Reply rate (manually tracked)
- Follow-up effectiveness

---

## 🤝 Support

For issues or questions:
1. Check the README.md
2. Review QUICKSTART.md
3. Test with MailHog first
4. Check application logs

---

**Built with ❤️ using Spring Boot**

Good luck with your job search! 🚀

