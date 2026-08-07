from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
import uvicorn

from app.core.config import settings
from app.core.database import check_db_connection
from app.core.exceptions import AppException
from app.routes.delay_routes import router as delay_router
from app.routes.workload_routes import router as workload_router
from app.routes.sprint_risk_routes import router as sprint_risk_router
from app.routes.recommend_employee_routes import router as recommend_router

app = FastAPI(
    title=settings.APP_NAME,
    description=settings.APP_DESCRIPTION,
    version=settings.APP_VERSION,
)

# ── CORS ──────────────────────────────────────────────────────────
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ── Exception handler ────────────────────────────────────────────
@app.exception_handler(AppException)
async def app_exception_handler(request: Request, exc: AppException):
    return JSONResponse(
        status_code=exc.status_code,
        content={"detail": exc.message},
    )

# ── ML-powered routers (XGBoost / RandomForest with rule-based fallback) ──
app.include_router(delay_router, prefix="/ai", tags=["Delay Prediction"])
app.include_router(workload_router, prefix="/ai", tags=["Workload Scoring"])
app.include_router(sprint_risk_router, prefix="/ai", tags=["Sprint Risk"])
app.include_router(recommend_router, prefix="/ai", tags=["Employee Recommendation"])


# ── Health check ──────────────────────────────────────────────────
@app.get("/health", tags=["Health"])
def health():
    db_ok = check_db_connection()
    return {
        "status": "healthy" if db_ok else "degraded",
        "database": "connected" if db_ok else "unreachable",
        "ml_backend": "xgboost",
    }


if __name__ == "__main__":
    uvicorn.run("app.main:app", host="127.0.0.1", port=8001, reload=True)
