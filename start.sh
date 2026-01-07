#!/bin/bash

# Recruiter Mailer - Quick Start Script

echo "🚀 Recruiter Mailer Quick Start"
echo "================================"
echo ""

# Check if MailHog is installed
if ! command -v mailhog &> /dev/null; then
    echo "⚠️  MailHog is not installed."
    echo ""
    echo "Installing MailHog for local email testing..."
    echo "Run: brew install mailhog"
    echo ""
    read -p "Do you want to continue without MailHog? (y/n) " -n 1 -r
    echo ""
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
else
    echo "✅ MailHog is installed"
    echo ""
    echo "Starting MailHog in background..."
    mailhog &
    MAILHOG_PID=$!
    echo "MailHog running (PID: $MAILHOG_PID)"
    echo "MailHog UI: http://localhost:8025"
    echo ""
    sleep 2
fi

# Check if resume exists
if [ ! -f "resume/resume.pdf" ]; then
    echo "⚠️  Resume not found at resume/resume.pdf"
    echo ""
    echo "Please add your resume PDF to the resume/ directory"
    echo "Or update the path in src/main/resources/application.yml"
    echo ""
fi

# Build the application
echo "📦 Building the application..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Build failed. Please check the errors above."
    exit 1
fi

echo ""
echo "✅ Build successful!"
echo ""

# Start the application
echo "🏃 Starting Recruiter Mailer Application..."
echo ""
echo "Application will be available at: http://localhost:8080"
echo "H2 Console: http://localhost:8080/h2-console"
echo "Health Check: http://localhost:8080/actuator/health"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

./mvnw spring-boot:run

