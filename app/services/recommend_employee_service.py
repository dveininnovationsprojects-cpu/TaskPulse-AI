from app.ml.predictor import predict as ml_predict
from app.schemas.recommend_employee_schema import EmployeeCandidate
from app.utils.helpers import bucket_score, clamp_score
from app.utils.validators import safe_ratio

# Skill fit matters most for matching the right person to the right project;
# availability and past performance break ties between similarly-skilled candidates.
W_SKILL_MATCH, W_AVAILABILITY, W_PERFORMANCE = 0.5, 0.3, 0.2


def _skill_match_score(required_skills: list[str], candidate_skills: list[str]) -> float:
    required_set = {s.strip().lower() for s in required_skills if s.strip()}
    if not required_set:
        return 0.0
    candidate_set = {s.strip().lower() for s in candidate_skills if s.strip()}
    return len(required_set & candidate_set) / len(required_set)


def _availability_score(active_task_hours: float, available_capacity_hours: float) -> float:
    # Reuses the same workload formula as workload_service, then inverts it:
    # a fully/over-loaded employee (workload >= 1) has zero spare availability.
    workload_score = safe_ratio(active_task_hours, available_capacity_hours)
    return max(1 - workload_score, 0.0)


def _score_candidate(required_skills: list[str], candidate: EmployeeCandidate) -> dict:
    skill_match = _skill_match_score(required_skills, candidate.skills)
    availability = _availability_score(candidate.active_task_hours, candidate.available_capacity_hours)
    performance = candidate.past_performance_score

    ml_score = ml_predict("recommend_employee", [skill_match, availability, performance])

    if ml_score is not None:
        score = clamp_score(ml_score)
    else:
        score = clamp_score(
            W_SKILL_MATCH * skill_match
            + W_AVAILABILITY * availability
            + W_PERFORMANCE * performance
        )
    level = bucket_score(score, "Not Suitable", "Possible Match", "Strong Match")

    return {
        "employee_id": candidate.employee_id,
        "recommendation_score": score,
        "recommendation_level": level,
        "skill_match_score": round(skill_match, 2),
        "availability_score": round(availability, 2),
        "performance_score": round(performance, 2),
    }


def recommend_employee(required_skills: list[str], candidates: list[EmployeeCandidate]) -> list[dict]:
    ranked = [_score_candidate(required_skills, candidate) for candidate in candidates]
    ranked.sort(key=lambda c: c["recommendation_score"], reverse=True)
    return ranked
