# Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Step 1: Install MailHog (Local Email Testing)

```bash
brew install mailhog
```

### Step 2: Start MailHog

```bash
mailhog
```

Keep this terminal open. MailHog UI will be at: http://localhost:8025

### Step 3: Add Your Resume

Copy your resume PDF to `resume/resume.pdf`

### Step 4: Configure Your Email (in application.yml)

Update these lines in `src/main/resources/application.yml`:

```yaml
app:
  email:
    from-address: your-email@example.com
    from-name: Your Name
```

### Step 5: Customize Email Templates

Edit these files to add your information:
- `src/main/resources/templates/email/initial.html`
- `src/main/resources/templates/email/followup.html`

Replace placeholders like `[Your Name]`, `[X] years`, etc.

### Step 6: Start the Application

```bash
./start.sh
```

Or manually:

```bash
./mvnw spring-boot:run
```

### Step 7: Test with Sample Data

Create a file `recruiters.xlsx` with:

| email | firstName | lastName |
|-------|-----------|----------|
| test1@example.com | John | Doe |
| test2@example.com | Jane | Smith |

### Step 8: Import Recruiters

```bash
curl -X POST http://localhost:8080/admin/import \
  -F "file=@recruiters.xlsx"
```

### Step 9: Send Emails

```bash
curl -X POST http://localhost:8080/admin/send-initial
```

### Step 10: View Emails in MailHog

Open http://localhost:8025 to see the emails!

---

## 📊 Check Statistics

```bash
curl http://localhost:8080/admin/stats
```

## 🔍 View All Recipients

```bash
curl http://localhost:8080/admin/recipients
```

## ✅ Mark Someone as Replied

```bash
curl -X POST http://localhost:8080/admin/recipients/1/replied
```

---

## 🔧 For Production Use

### Use Real SMTP (Gmail Example)

1. Enable 2FA on Gmail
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

app:
  tracking:
    base-url: https://yourdomain.com  # Your public URL
```

---

## 🎯 What Happens Automatically?

1. **Follow-up emails**: Sent after 48 hours to people who opened but didn't reply
2. **Mark as ignored**: After 7 days of no reply to follow-up
3. **Open tracking**: Pixel tracking records when emails are opened

---

## 💡 Tips

- **Test first with MailHog** before using real SMTP
- **Throttling is enabled** (300-800ms between emails) to avoid spam flags
- **Tracking requires HTML emails** - plain text clients won't trigger opens
- **Mark replies manually** via API (automatic IMAP detection not included)

---

## 🐛 Troubleshooting

### MailHog not starting?
```bash
killall mailhog
mailhog
```

### Port 8080 already in use?
```bash
lsof -ti:8080 | xargs kill
```

### Can't find resume?
Check the path in `application.yml` matches your resume location

---

Enjoy! 🎉

