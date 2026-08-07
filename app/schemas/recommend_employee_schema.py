from pydantic import BaseModel, Field


class EmployeeCandidate(BaseModel):
    employee_id: str
    skills: list[str] = Field(default_factory=list)
    active_task_hours: float = Field(..., ge=0)
    available_capacity_hours: float = Field(..., gt=0)
    past_performance_score: float = Field(..., ge=0, le=1)


class RankedCandidate(BaseModel):
    employee_id: str
    recommendation_score: float
    recommendation_level: str
    skill_match_score: float
    availability_score: float
    performance_score: float


class RecommendEmployeeRequest(BaseModel):
    task_id: str
    required_skills: list[str] = Field(..., min_length=1)
    candidates: list[EmployeeCandidate] = Field(..., min_length=1)


class RecommendEmployeeResponse(BaseModel):
    task_id: str
    recommended_employee_id: str
    recommendation_score: float
    recommendation_level: str
    ranked: list[RankedCandidate]
