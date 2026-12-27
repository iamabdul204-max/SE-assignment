import uvicorn
from app.main import app

if __name__ == "__main__":
    # Host 0.0.0.0 allows connections from external interfaces / Android Emulator (10.0.2.2:5000)
    uvicorn.run(
        "app.main:app",
        host="0.0.0.0",
        port=5000,
        reload=True,
    )
