from datetime import datetime
from pydantic import BaseModel, Field


class RootStatusResponse(BaseModel):
    app_name: str = Field(..., json_schema_extra={"example": "Genuine Check API"})
    status: str = Field(..., json_schema_extra={"example": "running"})
    version: str = Field(..., json_schema_extra={"example": "1.0.0"})


class HealthCheckResponse(BaseModel):
    status: str = Field(..., json_schema_extra={"example": "healthy"})
    timestamp: datetime
    version: str = Field(..., json_schema_extra={"example": "1.0.0"})
    environment: str = Field(..., json_schema_extra={"example": "development"})
