"""
Loads trained XGBoost/RandomForest artifacts produced by train.py and
exposes a single predict() helper. Returns None if a module hasn't been
trained yet (artifact missing), so callers can fall back to the original
rule-based formula instead of breaking.
"""

from functools import lru_cache
from pathlib import Path

try:
    import joblib
except ImportError:
    joblib = None

ARTIFACT_DIR = Path(__file__).parent / "artifacts"


@lru_cache(maxsize=None)
def _load(name: str):
    if joblib is None:
        return None
    path = ARTIFACT_DIR / f"{name}.joblib"
    if not path.exists():
        return None
    return joblib.load(path)


def predict(name: str, features: list[float]) -> float | None:
    model = _load(name)
    if model is None:
        return None
    return float(model.predict([features])[0])
