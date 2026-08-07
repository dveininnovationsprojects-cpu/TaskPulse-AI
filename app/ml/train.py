"""
Trains an XGBoost regressor and a RandomForest regressor for each scoring
module (delay, sprint risk, workload, employee recommendation) on the
synthetic datasets in datasets.py, evaluates both on a held-out split, and
persists whichever one scores lower MAE per module to app/ml/artifacts/.

Run with:  python -m app.ml.train
"""

import json
from pathlib import Path

import joblib
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error, r2_score
from sklearn.model_selection import train_test_split
from xgboost import XGBRegressor

from app.ml.datasets import (
    generate_delay_dataset,
    generate_recommend_dataset,
    generate_sprint_risk_dataset,
    generate_workload_dataset,
)

ARTIFACT_DIR = Path(__file__).parent / "artifacts"

MODULES = {
    "delay": {
        "generator": generate_delay_dataset,
        "features": [
            "estimated_hours", "hours_logged", "days_remaining", "total_days",
            "blocker_count", "employee_past_delay_rate",
            "progress_ratio", "time_pressure", "blocker_factor",
        ],
        "target": "delay_risk_score",
    },
    "sprint_risk": {
        "generator": generate_sprint_risk_dataset,
        "features": [
            "avg_task_delay_risk", "blocker_density", "planned_story_points",
            "completed_story_points", "velocity_gap", "blocker_density_capped",
        ],
        "target": "sprint_risk_score",
    },
    "workload": {
        "generator": generate_workload_dataset,
        "features": ["active_task_hours", "priority_weight", "available_capacity_hours"],
        "target": "workload_score",
    },
    "recommend_employee": {
        "generator": generate_recommend_dataset,
        "features": ["skill_match_score", "availability_score", "performance_score"],
        "target": "recommendation_score",
    },
}


def _build_candidates() -> dict:
    return {
        "xgboost": XGBRegressor(
            n_estimators=300,
            max_depth=4,
            learning_rate=0.05,
            subsample=0.9,
            colsample_bytree=0.9,
            reg_lambda=1.0,
            random_state=42,
            n_jobs=-1,
        ),
        "random_forest": RandomForestRegressor(
            n_estimators=300,
            max_depth=8,
            min_samples_leaf=3,
            random_state=42,
            n_jobs=-1,
        ),
    }


def train_module(name: str, spec: dict) -> dict:
    df = spec["generator"]()
    X = df[spec["features"]]
    y = df[spec["target"]]

    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

    results = {}
    for algo_name, model in _build_candidates().items():
        model.fit(X_train, y_train)
        preds = model.predict(X_test)
        results[algo_name] = {
            "model": model,
            "mae": mean_absolute_error(y_test, preds),
            "r2": r2_score(y_test, preds),
        }

    best_algo = min(results, key=lambda k: results[k]["mae"])
    best = results[best_algo]

    ARTIFACT_DIR.mkdir(parents=True, exist_ok=True)
    joblib.dump(best["model"], ARTIFACT_DIR / f"{name}.joblib")

    metadata = {
        "module": name,
        "chosen_algorithm": best_algo,
        "features": spec["features"],
        "target": spec["target"],
        "metrics": {
            algo: {"mae": round(r["mae"], 5), "r2": round(r["r2"], 5)}
            for algo, r in results.items()
        },
        "n_train": len(X_train),
        "n_test": len(X_test),
    }
    (ARTIFACT_DIR / f"{name}.json").write_text(json.dumps(metadata, indent=2))

    print(f"[{name}] chosen={best_algo}  mae={best['mae']:.4f}  r2={best['r2']:.4f}")
    for algo, r in results.items():
        print(f"    {algo:14s} mae={r['mae']:.4f}  r2={r['r2']:.4f}")

    return metadata


def main() -> dict:
    all_metadata = {name: train_module(name, spec) for name, spec in MODULES.items()}
    print(f"\nTraining complete. Artifacts written to {ARTIFACT_DIR}")
    return all_metadata


if __name__ == "__main__":
    main()
