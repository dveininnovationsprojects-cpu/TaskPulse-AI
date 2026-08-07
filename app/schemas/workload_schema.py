from pydantic import BaseModel, ConfigDict, Field


class WorkloadScoreRequest(BaseModel):
    employee_id: str
    active_task_hours: float = Field(..., ge=0)
    priority_weight: float = Field(1.0, gt=0)
    available_capacity_hours: float = Field(..., gt=0)


class WorkloadScoreResponse(BaseModel):
    employee_id: str
    workload_score: float
    workload_level: str


class WorkloadRecordCreate(BaseModel):
    snapshot_id: int
    employee_id: int
    assigned_tasks: int = Field(..., ge=0)
    pending_hours: float = Field(..., ge=0)
    avg_complexity: float = Field(..., ge=0)
    complexity_load: float = Field(..., ge=0)
    capacity_hours_weekly: int = Field(..., gt=0)
    active_blockers: int = Field(..., ge=0)
    workload_score: float = Field(..., ge=0)
    overload_flag: int = Field(..., ge=0, le=1)
    utilization_label: str


class WorkloadRecordOut(WorkloadRecordCreate):
    model_config = ConfigDict(from_attributes=True)
