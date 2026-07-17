import os
import sys
import tempfile
from pathlib import Path

TEST_DB_PATH = Path(tempfile.gettempdir()) / "hydratrack_test.db"

os.environ["DATABASE_URL"] = f"sqlite:///{TEST_DB_PATH}"
os.environ["JWT_SECRET"] = "test-secret"
os.environ["PHOTOS_DIR"] = str(Path(tempfile.gettempdir()) / "hydratrack_test_photos")

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import pytest
from fastapi.testclient import TestClient

from app.database import Base, engine
from app.main import app


@pytest.fixture(scope="session")
def client():
    Base.metadata.drop_all(bind=engine)
    Base.metadata.create_all(bind=engine)
    with TestClient(app) as test_client:
        yield test_client
    Base.metadata.drop_all(bind=engine)
    if TEST_DB_PATH.exists():
        TEST_DB_PATH.unlink()


@pytest.fixture(scope="session")
def auth_headers(client):
    response = client.post(
        "/auth/register",
        json={
            "name": "Tester",
            "username": "tester",
            "email": "tester@test.com",
            "password": "secret123",
        },
    )
    assert response.status_code == 201
    token = response.json()["access_token"]
    return {"Authorization": f"Bearer {token}", "X-TZ-Offset": "-180"}
