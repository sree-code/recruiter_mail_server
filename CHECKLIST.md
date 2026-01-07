# ✅ Pre-Launch Checklist

Use this checklist before sending your first real emails.

## 📋 Configuration Checklist

### 1. Email Configuration
- [ ] Updated `from-address` in `application.yml`
- [ ] Updated `from-name` in `application.yml`
- [ ] Customized email subjects
- [ ] Set up SMTP (MailHog for testing, Gmail for production)

### 2. Resume
- [ ] Added resume PDF to `resume/` directory
- [ ] Verified resume path in `application.yml`
- [ ] Resume is up-to-date and properly formatted

### 3. Email Templates
- [ ] Replaced `[Your Name]` with actual name
- [ ] Replaced `[X] years` with actual experience
- [ ] Updated `[your-email@example.com]`
- [ ] Updated `[Your Phone]`
- [ ] Updated LinkedIn URL
- [ ] Updated GitHub URL
- [ ] Customized skills list to match your profile
- [ ] Reviewed initial email tone
- [ ] Reviewed follow-up email tone

### 4. Timing Configuration
- [ ] Set appropriate `followup.after-hours` (default: 48)
- [ ] Set appropriate `ignore.after-days` (default: 7)
- [ ] Reviewed email throttling settings

### 5. Tracking Setup
- [ ] Set correct `tracking.base-url`
- [ ] For production: ensure URL is publicly accessible
- [ ] For testing: use localhost

## 🧪 Testing Checklist

### 1. Local Testing
- [ ] Installed MailHog (`brew install mailhog`)
- [ ] Started MailHog
- [ ] Verified MailHog UI accessible (http://localhost:8025)
- [ ] Built application successfully (`./mvnw clean package`)
- [ ] Started application successfully (`./start.sh`)

### 2. Functionality Testing
- [ ] Created test Excel file with sample data
- [ ] Imported test recruiters successfully
- [ ] Verified data in H2 console
- [ ] Sent test email to yourself
- [ ] Received email in MailHog
- [ ] Verified resume attachment
- [ ] Clicked tracking pixel (check recipient status changed to OPENED)
- [ ] Verified statistics endpoint works
- [ ] Tested manual reply marking

### 3. Template Testing
- [ ] Email displays correctly in MailHog
- [ ] All personalization fields populated correctly
- [ ] No template errors or missing values
- [ ] Links work correctly
- [ ] Formatting looks professional

## 📊 Data Preparation Checklist

### 1. Recruiter List
- [ ] Compiled list of target recruiters
- [ ] Verified all email addresses are valid
- [ ] Collected first names
- [ ] Collected last names
- [ ] Created Excel file with correct format
- [ ] Verified no duplicate emails
- [ ] Removed any test/invalid emails

### 2. Excel File Format
- [ ] Header row: `email`, `firstName`, `lastName`
- [ ] All required columns present
- [ ] No empty email cells
- [ ] Saved as .xlsx format
- [ ] File size reasonable (<10MB)

## 🚀 Production Checklist (Real Sending)

### 1. SMTP Configuration
- [ ] Gmail 2FA enabled (if using Gmail)
- [ ] Generated App Password
- [ ] Updated SMTP settings in `application.yml`
- [ ] Removed MailHog configuration
- [ ] Tested with single test email to yourself

### 2. Domain & Tracking
- [ ] Updated `tracking.base-url` to production URL
- [ ] Verified tracking URL is accessible
- [ ] Ensured no firewall blocking

### 3. Volume & Rate Limiting
- [ ] Decided on batch size (start small: 10-20)
- [ ] Throttling enabled (300-800ms)
- [ ] Scheduled appropriate sending time (weekday mornings)
- [ ] Not sending to too many recipients at once

### 4. Legal & Compliance
- [ ] Reviewed email content for professionalism
- [ ] No spam trigger words
- [ ] Real sender information
- [ ] Professional signature
- [ ] Consider unsubscribe mechanism (future)

## 📈 Post-Launch Checklist

### 1. Monitoring
- [ ] Check application logs regularly
- [ ] Monitor statistics dashboard
- [ ] Track open rates
- [ ] Watch for bounce/error messages
- [ ] Review database for status changes

### 2. Manual Tasks
- [ ] Check email inbox for replies
- [ ] Mark replies via API endpoint
- [ ] Respond to interested recruiters promptly
- [ ] Update recipient notes (future feature)

### 3. Optimization
- [ ] Track which subject lines perform better
- [ ] Note which templates get more responses
- [ ] Adjust follow-up timing if needed
- [ ] Refine recipient targeting

## 🎯 First Real Send Checklist

### Day 0 (Preparation)
- [ ] Complete all above checklists
- [ ] Test with 1-2 personal email addresses
- [ ] Verify everything works end-to-end

### Day 1 (Initial Send)
- [ ] Import first batch (10-20 recruiters)
- [ ] Double-check recipient list
- [ ] Send initial emails during business hours
- [ ] Monitor for immediate errors
- [ ] Check sent emails yourself

### Day 2-3 (Monitoring)
- [ ] Check tracking for opens
- [ ] Monitor for replies
- [ ] Mark any replies in system
- [ ] Watch for bounce/error emails

### Day 3-4 (Follow-ups)
- [ ] Verify scheduled follow-ups are working
- [ ] Check follow-up email quality
- [ ] Monitor reply rate

### Day 7+ (Review)
- [ ] Calculate open rate
- [ ] Calculate reply rate
- [ ] Identify improvements
- [ ] Adjust strategy if needed

## ⚠️ Red Flags to Watch For

- [ ] Very low open rate (<10%) - check subject lines
- [ ] Bounce backs - verify email addresses
- [ ] Spam folder - adjust content
- [ ] No tracking - check pixel implementation
- [ ] High unsubscribe - review tone/targeting

## 🎉 Ready to Launch?

If all items are checked, you're ready!

**Final verification command:**
```bash
# Run the test script
./test.sh
```

**Start sending:**
```bash
# Import your real recruiter list
curl -X POST http://localhost:8080/admin/import \
  -F "file=@my-recruiters.xlsx"

# Review imported data
curl http://localhost:8080/admin/recipients

# Send when ready
curl -X POST http://localhost:8080/admin/send-initial
```

**Good luck! 🚀**

