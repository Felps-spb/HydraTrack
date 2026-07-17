def test_register_duplicate_email(client, auth_headers):
    response = client.post(
        "/auth/register",
        json={
            "name": "Outro",
            "username": "outro",
            "email": "tester@test.com",
            "password": "secret123",
        },
    )
    assert response.status_code == 409


def test_login_success(client):
    response = client.post(
        "/auth/login",
        json={"email": "tester@test.com", "password": "secret123"},
    )
    assert response.status_code == 200
    assert "access_token" in response.json()


def test_login_wrong_password(client):
    response = client.post(
        "/auth/login",
        json={"email": "tester@test.com", "password": "errada"},
    )
    assert response.status_code == 401


def test_me_requires_auth(client):
    response = client.get("/users/me")
    assert response.status_code == 401


def test_add_water_and_today(client, auth_headers):
    response = client.post("/water", json={"amount_ml": 500}, headers=auth_headers)
    assert response.status_code == 201
    body = response.json()
    assert body["total_ml"] == 500

    response = client.post("/water", json={"amount_ml": 1500}, headers=auth_headers)
    assert response.json()["total_ml"] == 2000


def test_stats_streak_after_goal(client, auth_headers):
    response = client.get("/users/me/stats", headers=auth_headers)
    assert response.status_code == 200
    stats = response.json()
    assert stats["today_ml"] == 2000
    assert stats["streak"] == 1


def test_achievements_first_glass(client, auth_headers):
    response = client.get("/users/me/achievements", headers=auth_headers)
    achievements = {item["code"]: item["unlocked"] for item in response.json()}
    assert achievements["first_glass"] is True
    assert achievements["streak_30"] is False


def test_challenges_progress(client, auth_headers):
    response = client.get("/users/me/challenges", headers=auth_headers)
    assert response.status_code == 200
    challenges = {item["code"]: item for item in response.json()}
    assert challenges["streak_7"]["progress"] == 1
    assert challenges["week_perfect"]["completed"] is False


def test_group_flow(client, auth_headers):
    response = client.post(
        "/groups",
        json={"name": "Grupo Teste", "daily_goal_ml": 2000, "duration_days": 30},
        headers=auth_headers,
    )
    assert response.status_code == 201
    group = response.json()
    assert len(group["code"]) == 6
    assert group["member_count"] == 1

    response = client.get(
        f"/groups/{group['id']}/ranking?period=daily", headers=auth_headers
    )
    assert response.status_code == 200
    ranking = response.json()
    assert ranking[0]["position"] == 1
    assert ranking[0]["total_ml"] == 2000


def test_feed_like_and_comment(client, auth_headers):
    feed = client.get("/groups/feed", headers=auth_headers).json()
    assert len(feed) >= 1
    log_id = feed[0]["log_id"]

    response = client.post(f"/water/{log_id}/like", headers=auth_headers)
    assert response.json() == {"liked": True, "like_count": 1}

    response = client.post(f"/water/{log_id}/like", headers=auth_headers)
    assert response.json() == {"liked": False, "like_count": 0}

    response = client.post(
        f"/water/{log_id}/comments",
        json={"text": "Mandou bem!"},
        headers=auth_headers,
    )
    assert response.status_code == 201

    comments = client.get(f"/water/{log_id}/comments", headers=auth_headers).json()
    assert len(comments) == 1
    assert comments[0]["text"] == "Mandou bem!"


def test_join_group_invalid_code(client, auth_headers):
    response = client.post(
        "/groups/join", json={"code": "XXXXXX"}, headers=auth_headers
    )
    assert response.status_code == 404
