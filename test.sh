#!/bin/bash

# Test Script for Recruiter Mailer

BASE_URL="http://localhost:8080"

echo "🧪 Testing Recruiter Mailer API"
echo "================================"
echo ""

# Test 1: Health Check
echo "1️⃣  Testing Health Check..."
curl -s $BASE_URL/actuator/health | python3 -m json.tool
echo ""
echo ""

# Test 2: Get Statistics
echo "2️⃣  Getting Statistics..."
curl -s $BASE_URL/admin/stats | python3 -m json.tool
echo ""
echo ""

# Test 3: Create sample Excel file (requires Python)
echo "3️⃣  Creating sample Excel file..."
python3 - <<EOF
from openpyxl import Workbook

wb = Workbook()
ws = wb.active
ws.append(['email', 'firstName', 'lastName'])
ws.append(['test1@example.com', 'John', 'Doe'])
ws.append(['test2@example.com', 'Jane', 'Smith'])
ws.append(['test3@example.com', 'Mike', 'Johnson'])

wb.save('test-recruiters.xlsx')
print("✅ Created test-recruiters.xlsx")
EOF
echo ""

# Test 4: Import recruiters
echo "4️⃣  Importing recruiters..."
curl -s -X POST $BASE_URL/admin/import \
  -F "file=@test-recruiters.xlsx" | python3 -m json.tool
echo ""
echo ""

# Test 5: View all recipients
echo "5️⃣  Viewing all recipients..."
curl -s $BASE_URL/admin/recipients | python3 -m json.tool
echo ""
echo ""

# Test 6: Get statistics again
echo "6️⃣  Getting updated statistics..."
curl -s $BASE_URL/admin/stats | python3 -m json.tool
echo ""
echo ""

# Test 7: Send initial emails (only if MailHog is running)
read -p "Do you want to send test emails? (Make sure MailHog is running) (y/n) " -n 1 -r
echo ""
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "7️⃣  Sending initial emails..."
    curl -s -X POST $BASE_URL/admin/send-initial | python3 -m json.tool
    echo ""
    echo ""
    echo "✅ Check MailHog UI: http://localhost:8025"
fi

echo ""
echo "🎉 Testing complete!"
echo ""
echo "Next steps:"
echo "- Open MailHog UI: http://localhost:8025"
echo "- View H2 Console: http://localhost:8080/h2-console"
echo "- Check recipient status: curl $BASE_URL/admin/recipients"

