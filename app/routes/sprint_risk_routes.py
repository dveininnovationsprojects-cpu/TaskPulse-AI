from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.schemas.sprint_risk_schema import (
    SprintRiskRecordCreate,
    SprintRiskRecordOut,
    SprintRiskRequest,
    SprintRiskResponse,
)
from app.services.sprint_risk_service import (
    create_sprint_risk_record,
    get_sprint_risk_record,
    list_sprint_risk_records,
    predict_sprint_risk,
)

router = APIRouter()


@router.post("/sprint-risk", response_model=SprintRiskResponse)
def sprint_risk(payload: SprintRiskRequest):
    score, level = predict_sprint_risk(
        avg_task_delay_risk=payload.avg_task_delay_risk,
        blocker_density=payload.blocker_density,
        planned_story_points=payload.planned_story_points,
        completed_story_points=payload.completed_story_points,
    )
    return SprintRiskResponse(
        sprint_id=payload.sprint_id,
        sprint_risk_score=score,
        risk_level=level,
    )


@router.get("/sprint-risk/history", response_model=list[SprintRiskRecordOut])
def sprint_risk_history(skip: int = Query(0, ge=0), limit: int = Query(50, ge=1, le=500), db: Session = Depends(get_db)):
    return list_sprint_risk_records(db, skip=skip, limit=limit)


@router.get("/sprint-risk/history/{sprint_id}", response_model=SprintRiskRecordOut)
def sprint_risk_history_by_id(sprint_id: int, db: Session = Depends(get_db)):
    return get_sprint_risk_record(db, sprint_id)


@router.post("/sprint-risk/history", response_model=SprintRiskRecordOut, status_code=201)
def create_sprint_risk_history(payload: SprintRiskRecordCreate, db: Session = Depends(get_db)):
    return create_sprint_risk_record(db, payload)
