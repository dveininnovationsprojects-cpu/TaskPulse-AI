from sqlalchemy import Float, Integer, String
from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import Base


class WorkloadScoreRecord(Base):
    """Maps to the pre-existing `ml_workload_score` table (real historical workload data)."""

    __tablename__ = "ml_workload_score"

    snapshot_id: Mapped[int] = mapped_column(Integer, primary_key=True)
    employee_id: Mapped[int] = mapped_column(Integer)
    assigned_tasks: Mapped[int] = mapped_column(Integer)
    pending_hours: Mapped[float] = mapped_column(Float)
    avg_complexity: Mapped[float] = mapped_column(Float)
    complexity_load: Mapped[float] = mapped_column(Float)
    capacity_hours_weekly: Mapped[int] = mapped_column(Integer)
    active_blockers: Mapped[int] = mapped_column(Integer)
    workload_score: Mapped[float] = mapped_column(Float)
    overload_flag: Mapped[int] = mapped_column(Integer)
    utilization_label: Mapped[str] = mapped_column(String(20))
