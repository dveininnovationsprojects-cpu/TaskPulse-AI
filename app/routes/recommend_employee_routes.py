from fastapi import APIRouter

from app.schemas.recommend_employee_schema import RecommendEmployeeRequest, RecommendEmployeeResponse
from app.services.recommend_employee_service import recommend_employee

router = APIRouter()


@router.post("/recommend-employee", response_model=RecommendEmployeeResponse)
def recommend_employee_route(payload: RecommendEmployeeRequest):
    ranked = recommend_employee(payload.required_skills, payload.candidates)
    top = ranked[0]
    return RecommendEmployeeResponse(
        task_id=payload.task_id,
        recommended_employee_id=top["employee_id"],
        recommendation_score=top["recommendation_score"],
        recommendation_level=top["recommendation_level"],
        ranked=ranked,
    )
