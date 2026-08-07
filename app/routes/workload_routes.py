from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.schemas.workload_schema import (
    WorkloadRecordCreate,
    WorkloadRecordOut,
    WorkloadScoreRequest,
    WorkloadScoreResponse,
)
from app.services.workload_service import (
    calculate_workload_score,
    create_workload_record,
    get_workload_record,
    list_workload_records,
)

router = APIRouter()


@router.post("/workload-score", response_model=WorkloadScoreResponse)
def workload_score(payload: WorkloadScoreRequest):
    score, level = calculate_workload_score(
        active_task_hours=payload.active_task_hours,
        priority_weight=payload.priority_weight,
        available_capacity_hours=payload.available_capacity_hours,
    )
    return WorkloadScoreResponse(
        employee_id=payload.employee_id,
        workload_score=score,
        workload_level=level,
    )


@router.get("/workload-score/history", response_model=list[WorkloadRecordOut])
def workload_history(skip: int = Query(0, ge=0), limit: int = Query(50, ge=1, le=500), db: Session = Depends(get_db)):
    return list_workload_records(db, skip=skip, limit=limit)


@router.get("/workload-score/history/{snapshot_id}", response_model=WorkloadRecordOut)
def workload_history_by_id(snapshot_id: int, db: Session = Depends(get_db)):
    return get_workload_record(db, snapshot_id)


@router.post("/workload-score/history", response_model=WorkloadRecordOut, status_code=201)
def create_workload_history(payload: WorkloadRecordCreate, db: Session = Depends(get_db)):
    return create_workload_record(db, payload)
