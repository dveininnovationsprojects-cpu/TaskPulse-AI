"""
Synthetic training data generators.

No real historical task/sprint/employee outcome data exists yet (see
README — this service originally shipped with rule-based formulas for
exactly that reason). These generators produce data consistent with the
documented business rules and field ranges so the XGBoost/RandomForest
models in train.py have real signal to learn from now. Swap these out for
real logged outcomes (see "Required Dataset Fields" in the README) once the
Java backend has collected enough production history, per the README's
original "Next Steps" plan.
"""

import numpy as np
import pandas as pd

RANDOM_SEED = 42


def _rng(seed: int) -> np.random.Generator:
    return np.random.default_rng(seed)


def generate_delay_dataset(n_samples: int = 6000, seed: int = RANDOM_SEED) -> pd.DataFrame:
    rng = _rng(seed)

    estimated_hours = rng.uniform(2, 120, n_samples)
    progress_ratio_raw = np.clip(rng.normal(0.6, 0.35, n_samples), 0, 1.8)
    hours_logged = estimated_hours * progress_ratio_raw
    total_days = rng.integers(3, 30, n_samples)
    days_remaining = rng.integers(low=0, high=total_days + 1, size=n_samples)
    blocker_count = rng.poisson(1.0, n_samples)
    employee_past_delay_rate = np.clip(rng.beta(2, 4, n_samples), 0, 1)

    progress_ratio = np.minimum(hours_logged / estimated_hours, 1.5)
    time_pressure = 1 - (days_remaining / total_days)
    blocker_factor = np.minimum(blocker_count / 5, 1.0)

    base_score = (
        0.35 * progress_ratio
        + 0.30 * time_pressure
        + 0.20 * blocker_factor
        + 0.15 * employee_past_delay_rate
    )
    noise = rng.normal(0, 0.06, n_samples)
    delay_risk_score = np.clip(base_score + noise, 0, 1)

    return pd.DataFrame({
        "estimated_hours": estimated_hours,
        "hours_logged": hours_logged,
        "days_remaining": days_remaining,
        "total_days": total_days,
        "blocker_count": blocker_count,
        "employee_past_delay_rate": employee_past_delay_rate,
        "progress_ratio": progress_ratio,
        "time_pressure": time_pressure,
        "blocker_factor": blocker_factor,
        "delay_risk_score": delay_risk_score,
    })


def generate_sprint_risk_dataset(n_samples: int = 5000, seed: int = RANDOM_SEED + 1) -> pd.DataFrame:
    rng = _rng(seed)

    avg_task_delay_risk = np.clip(rng.beta(2, 3, n_samples), 0, 1)
    blocker_density = rng.poisson(1.5, n_samples).astype(float)
    planned_story_points = rng.uniform(10, 80, n_samples)
    completion_ratio_raw = np.clip(rng.normal(0.65, 0.3, n_samples), 0, 1.3)
    completed_story_points = planned_story_points * completion_ratio_raw

    velocity_gap = np.maximum(1 - completed_story_points / planned_story_points, 0)
    blocker_density_capped = np.minimum(blocker_density / 5, 1.0)

    base_score = (
        0.5 * avg_task_delay_risk
        + 0.2 * blocker_density_capped
        + 0.3 * velocity_gap
    )
    noise = rng.normal(0, 0.05, n_samples)
    sprint_risk_score = np.clip(base_score + noise, 0, 1)

    return pd.DataFrame({
        "avg_task_delay_risk": avg_task_delay_risk,
        "blocker_density": blocker_density,
        "planned_story_points": planned_story_points,
        "completed_story_points": completed_story_points,
        "velocity_gap": velocity_gap,
        "blocker_density_capped": blocker_density_capped,
        "sprint_risk_score": sprint_risk_score,
    })


def generate_workload_dataset(n_samples: int = 4000, seed: int = RANDOM_SEED + 2) -> pd.DataFrame:
    rng = _rng(seed)

    available_capacity_hours = rng.uniform(20, 45, n_samples)
    load_ratio_raw = np.clip(rng.normal(0.75, 0.4, n_samples), 0, 1.8)
    active_task_hours = available_capacity_hours * load_ratio_raw
    priority_weight = np.clip(rng.normal(1.0, 0.25, n_samples), 0.5, 2.0)

    base_score = (active_task_hours * priority_weight) / available_capacity_hours
    noise = rng.normal(0, 0.04, n_samples)
    workload_score = np.clip(base_score + noise, 0, 2.5)

    return pd.DataFrame({
        "active_task_hours": active_task_hours,
        "priority_weight": priority_weight,
        "available_capacity_hours": available_capacity_hours,
        "workload_score": workload_score,
    })


def generate_recommend_dataset(n_samples: int = 5000, seed: int = RANDOM_SEED + 3) -> pd.DataFrame:
    rng = _rng(seed)

    skill_match_score = rng.uniform(0, 1, n_samples)
    availability_score = np.clip(rng.beta(2, 2, n_samples), 0, 1)
    performance_score = np.clip(rng.beta(3, 2, n_samples), 0, 1)

    base_score = (
        0.5 * skill_match_score
        + 0.3 * availability_score
        + 0.2 * performance_score
    )
    noise = rng.normal(0, 0.05, n_samples)
    recommendation_score = np.clip(base_score + noise, 0, 1)

    return pd.DataFrame({
        "skill_match_score": skill_match_score,
        "availability_score": availability_score,
        "performance_score": performance_score,
        "recommendation_score": recommendation_score,
    })
