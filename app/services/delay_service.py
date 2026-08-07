"""
Predicts task delay risk with a trained XGBoost/RandomForest model
(see app/ml/train.py). Falls back to the original rule-based weighted
formula if no trained artifact is present, so the API contract never
breaks regardless of ML availability.
"""

from app.ml.predictor import predict as ml_predict
from app.utils.helpers import bucket_score, clamp_score
from app.utils.validators import safe_ratio

# Weights - used only for the rule-based fallback
W_PROGRESS, W_TIME_PRESSURE, W_BLOCKERS, W_PAST_DELAY = 0.35, 0.30, 0.20, 0.15


def predict_task_delay(estimated_hours, hours_logged, days_remaining, total_days,
                        blocker_count, employee_past_delay_rate):
    progress_ratio = min(safe_ratio(hours_logged, estimated_hours), 1.5)
    time_pressure = 1 - safe_ratio(days_remaining, total_days)
    blocker_factor = min(blocker_count / 5, 1.0)  # cap influence

    ml_score = ml_predict("delay", [
        estimated_hours, hours_logged, days_remaining, total_days,
        blocker_count, employee_past_delay_rate,
        progress_ratio, time_pressure, blocker_factor,
    ])

    if ml_score is not None:
        score = clamp_score(ml_score)
    else:
        score = clamp_score(
            W_PROGRESS * progress_ratio
            + W_TIME_PRESSURE * time_pressure
            + W_BLOCKERS * blocker_factor
            + W_PAST_DELAY * employee_past_delay_rate
        )
    level = bucket_score(score, "Low", "Medium", "High")

    return score, level
