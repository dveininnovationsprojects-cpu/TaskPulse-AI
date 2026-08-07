from pydantic import BaseModel, ConfigDict, Field


class SprintRiskRequest(BaseModel):
    sprint_id: str
    avg_task_delay_risk: float = Field(..., ge=0, le=1)
    blocker_density: float = Field(..., ge=0)
    planned_story_points: float = Field(..., gt=0)
    completed_story_points: float = Field(..., ge=0)


class SprintRiskResponse(BaseModel):
    sprint_id: str
    sprint_risk_score: float
    risk_level: str


class SprintRiskRecordCreate(BaseModel):
    sprint_id: int
    total_tasks: int = Field(..., ge=0)
    overdue_tasks: int = Field(..., ge=0)
    avg_progress_percent: float = Field(..., ge=0, le=100)
    high_severity_blockers: int = Field(..., ge=0)
    team_capacity_hours: int = Field(..., gt=0)
    committed_hours: int = Field(..., ge=0)
    remaining_days: int = Field(..., ge=0)
    sprint_risk_score: float = Field(..., ge=0, le=1)
    sprint_health: str


class SprintRiskRecordOut(SprintRiskRecordCreate):
    model_config = ConfigDict(from_attributes=True)
