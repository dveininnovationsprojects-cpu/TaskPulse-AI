from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.core.exceptions import ConflictException, NotFoundException
from app.ml.predictor import predict as ml_predict
from app.models.workload_score_record import WorkloadScoreRecord
from app.utils.validators import safe_ratio


def calculate_workload_score(active_task_hours, priority_weight, available_capacity_hours):
    ml_score = ml_predict("workload", [active_task_hours, priority_weight, available_capacity_hours])

    if ml_score is not None:
        score = round(max(ml_score, 0.0), 2)
    else:
        score = round(safe_ratio(active_task_hours * priority_weight, available_capacity_hours), 2)

    if score < 0.6:
        level = "Underloaded"
    elif score <= 1.0:
        level = "Balanced"
    else:
        level = "Overloaded"

    return score, level


def list_workload_records(db: Session, skip: int = 0, limit: int = 50) -> list[WorkloadScoreRecord]:
    stmt = select(WorkloadScoreRecord).order_by(WorkloadScoreRecord.snapshot_id).offset(skip).limit(limit)
    return list(db.execute(stmt).scalars().all())


def get_workload_record(db: Session, snapshot_id: int) -> WorkloadScoreRecord:
    record = db.get(WorkloadScoreRecord, snapshot_id)
    if record is None:
        raise NotFoundException(f"No workload record found for snapshot_id={snapshot_id}.")
    return record


def create_workload_record(db: Session, payload) -> WorkloadScoreRecord:
    record = WorkloadScoreRecord(**payload.model_dump())
    db.add(record)
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise ConflictException(f"A workload record with snapshot_id={payload.snapshot_id} already exists.")
    db.refresh(record)
    return record
