# Genuine Check - FastAPI Backend Foundation

Clean, modular FastAPI backend foundation for the Genuine Check Android application.

---

## ℹ️ Important Note on CORS & Android HTTP Clients
- **Native Android Applications**: Android app HTTP requests (e.g., via Retrofit / OkHttp) execute natively without a web browser sandbox and **do not enforce CORS security policies**.
- **Browser-Based Clients**: CORS middleware is configured via environment variables (`CORS_ORIGINS`) to support web dashboards, admin panels, or browser-based testing tools during future development.

---

## 📁 Project Structure

```
backend/
├── main.py                # Server entry point (starts server at 127.0.0.1:8000 / 0.0.0.0:8000)
├── requirements.txt       # Python dependencies (FastAPI, Uvicorn, Pydantic)
├── .env.example           # Example environment configuration template
├── README.md              # Setup and execution instructions
└── app/                   # Modular application package
    ├── __init__.py
    ├── main.py            # FastAPI app initialization & middleware configuration
    ├── api/               # API routers & endpoint handlers
    │   ├── __init__.py
    │   ├── router.py      # Main API router combining all endpoint modules
    │   └── v1/
    │       ├── __init__.py
    │       ├── router.py
    │       └── endpoints/
    │           ├── __init__.py
    │           └── health.py
    ├── core/              # Core configuration & error handlers
    │   ├── __init__.py
    │   ├── config.py
    │   └── errors.py
    ├── models/            # Database / domain models (reserved for future use)
    │   └── __init__.py
    ├── schemas/           # Pydantic validation schemas & DTOs
    │   ├── __init__.py
    │   └── health.py
    └── services/          # Business logic services (reserved for future use)
        └── __init__.py
```

---

## 🚀 Windows PowerShell Commands to Setup & Run

Execute the following commands in PowerShell:

```powershell
# 1. Navigate to the backend directory
cd C:\Users\hp\AndroidStudioProjects\GenuineCheck3\backend

# 2. Create Python Virtual Environment
python -m venv venv

# 3. Activate the Virtual Environment
.\venv\Scripts\Activate.ps1

# 4. Copy example environment file (Optional)
Copy-Item .env.example .env

# 5. Install required dependencies
pip install -r requirements.txt

# 6. Start the server using Uvicorn via main.py
python main.py

# Alternatively, start Uvicorn directly from CLI:
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

---

## 🌐 Server Addresses & Connection Summary

- **Local Host Address**: `http://127.0.0.1:8000`
- **Android Emulator Address**: `http://10.0.2.2:8000`
- **Interactive Swagger Docs**: `http://127.0.0.1:8000/docs`
- **ReDoc Documentation**: `http://127.0.0.1:8000/redoc`

---

## 📡 API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| **GET** | `/` | Application name, status, and API version |
| **GET** | `/health` | Server health check with UTC timestamp |
| **GET** | `/docs` | Interactive Swagger API documentation |
| **GET** | `/redoc` | OpenAPI ReDoc documentation |
