import os
from pathlib import Path

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from sqlalchemy import text

from .database import Base, engine
from .routers import auth, groups, users, water

Base.metadata.create_all(bind=engine)

if engine.dialect.name == "postgresql":
    with engine.connect() as conn:
        conn.execute(
            text("ALTER TABLE water_logs ADD COLUMN IF NOT EXISTS photo_path VARCHAR(64)")
        )
        conn.execute(
            text("ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar_path VARCHAR(64)")
        )
        conn.commit()

app = FastAPI(title="HydraTrack API", version="1.1.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

PHOTOS_DIR = Path(os.getenv("PHOTOS_DIR", "photos"))
PHOTOS_DIR.mkdir(parents=True, exist_ok=True)
app.mount("/photos", StaticFiles(directory=str(PHOTOS_DIR)), name="photos")

app.include_router(auth.router)
app.include_router(users.router)
app.include_router(water.router)
app.include_router(groups.router)


@app.get("/health")
def health():
    return {"status": "ok"}
