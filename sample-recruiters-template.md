# Sample Recruiters Data

Copy this data to an Excel file (.xlsx) with these exact column headers:

| email | firstName | lastName |
|-------|-----------|----------|
| john.doe@techcorp.com | John | Doe |
| jane.smith@startupco.com | Jane | Smith |
| mike.johnson@bigtech.com | Mike | Johnson |

## Instructions:

1. Open Excel or Google Sheets
2. Create a new spreadsheet
3. Add the header row: email, firstName, lastName
4. Add your recruiter data below the header
5. Save as .xlsx file
6. Upload via the API endpoint

## Example curl command:

```bash
curl -X POST http://localhost:8080/admin/import \
  -F "file=@recruiters.xlsx"
```

