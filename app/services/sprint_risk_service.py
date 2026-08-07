from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.core.exceptions import ConflictException, NotFoundException
from app.ml.predictor import predict as ml_predict
from app.models.sprint_risk_record import SprintRiskRecord
from app.utils.helpers import bucket_score, clamp_score
from app.utils.validators import safe_ratio

W_DELAY_RISK, W_BLOCKER_DENSITY, W_VELOCITY_GAP = 0.5, 0.2, 0.3


def predict_sprint_risk(avg_task_delay_risk, blocker_density, planned_story_points,
                         completed_story_points):
    velocity_gap = max(1 - safe_ratio(completed_story_points, planned_story_points), 0)
    blocker_density_capped = min(blocker_density / 5, 1.0)

    ml_score = ml_predict("sprint_risk", [
        avg_task_delay_risk, blocker_density, planned_story_points,
        completed_story_points, velocity_gap, blocker_density_capped,
    ])

    if ml_score is not None:
        score = clamp_score(ml_score)
    else:
        score = clamp_score(
            W_DELAY_RISK * avg_task_delay_risk
            + W_BLOCKER_DENSITY * blocker_density_capped
            + W_VELOCITY_GAP * velocity_gap
        )
    level = bucket_score(score, "Healthy", "At Risk", "Critical")

    return score, level


def list_sprint_risk_records(db: Session, skip: int = 0, limit: int = 50) -> list[SprintRiskRecord]:
    stmt = select(SprintRiskRecord).order_by(SprintRiskRecord.sprint_id).offset(skip).limit(limit)
    return list(db.execute(stmt).scalars().all())


def get_sprint_risk_record(db: Session, sprint_id: int) -> SprintRiskRecord:
    record = db.get(SprintRiskRecord, sprint_id)
    if record is None:
        raise NotFoundException(f"No sprint risk record found for sprint_id={sprint_id}.")
    return record


def create_sprint_risk_record(db: Session, payload) -> SprintRiskRecord:
    record = SprintRiskRecord(**payload.model_dump())
    db.add(record)
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise ConflictException(f"A sprint risk record with sprint_id={payload.sprint_id} already exists.")
    db.refresh(record)
    return record
