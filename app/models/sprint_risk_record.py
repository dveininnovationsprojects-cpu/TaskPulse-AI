from sqlalchemy import Float, Integer, String
from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import Base


class SprintRiskRecord(Base):
    """Maps to the pre-existing `ml_sprint_risk` table (real historical sprint data)."""

    __tablename__ = "ml_sprint_risk"

    sprint_id: Mapped[int] = mapped_column(Integer, primary_key=True)
    total_tasks: Mapped[int] = mapped_column(Integer)
    overdue_tasks: Mapped[int] = mapped_column(Integer)
    avg_progress_percent: Mapped[float] = mapped_column(Float)
    high_severity_blockers: Mapped[int] = mapped_column(Integer)
    team_capacity_hours: Mapped[int] = mapped_column(Integer)
    committed_hours: Mapped[int] = mapped_column(Integer)
    remaining_days: Mapped[int] = mapped_column(Integer)
    sprint_risk_score: Mapped[float] = mapped_column(Float)
    sprint_health: Mapped[str] = mapped_column(String(20))
