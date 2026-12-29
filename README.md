# AI Resume Analyzer & Job Matcher

A Java 21 + Spring Boot + MySQL backend with a React/Vite UI and Google Gemini API integration.

## Prerequisites
- JDK 21
- Maven 3.6.3+
- MySQL 8.x (or compatible MySQL server)
- Node.js 20+
- A Google Gemini API key

## 1. Configure MySQL
Start MySQL. The application creates the `resume_analyzer` database automatically when the configured MySQL user has permission. Otherwise run:

```sql
CREATE DATABASE resume_analyzer;
```

## 2. Configure Gemini key (Windows PowerShell)
Create a key in Google AI Studio, then set it in the terminal (do not paste it into source code):

```powershell
$env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

Optional model override:

```powershell
$env:GEMINI_MODEL="gemini-2.5-flash"
```

## 3. Run backend

```powershell
cd backend
mvn spring-boot:run
```

Backend: http://localhost:8080

## 4. Run frontend (new terminal)

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173

## API endpoints
- `POST /api/resumes/analyze` multipart form fields: `file` (PDF), `targetRole` (text)
- `GET /api/resumes` list saved analyses
- `GET /api/resumes/{id}` get one analysis
- `DELETE /api/resumes/{id}` delete analysis

Example PowerShell API test:

```powershell
curl.exe -X POST http://localhost:8080/api/resumes/analyze -F "file=@C:\path	oesume.pdf" -F "targetRole=Java Backend Developer"
```

## Notes and limitations
- This starter accepts text-based PDFs. Scanned/image-only PDFs need OCR (for example, Tesseract) and are intentionally rejected when no text can be extracted.
- Resume text is sent to Google Gemini for analysis. Do not upload sensitive documents unless you are comfortable with the provider's data handling terms. Use test/sample resumes while learning.
- The demo stores extracted resume text and AI output in MySQL. Add authentication, authorization, retention controls and encryption before production use.
- AI scores and job recommendations are estimates, not hiring decisions or guarantees.
- Keep API keys out of Git. The backend reads `GEMINI_API_KEY` from the environment.
