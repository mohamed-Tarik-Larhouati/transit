"""Create a local .env once. Requires only Python 3."""
import base64
import secrets
from pathlib import Path
path = Path(__file__).resolve().parents[1] / ".env"
if path.exists():
    raise SystemExit(".env already exists; refusing to overwrite your secrets.")
env = {
    "AUTH_DB_PASSWORD": secrets.token_urlsafe(24),
    "TRANSPORT_DB_PASSWORD": secrets.token_urlsafe(24),
    "REDIS_PASSWORD": secrets.token_urlsafe(24),
    "JWT_SECRET_BASE64": base64.b64encode(secrets.token_bytes(32)).decode(),
    "ADMIN_EMAIL": "admin@example.test",
    "ADMIN_PASSWORD": secrets.token_urlsafe(18),
    "FARE_PER_SEGMENT": "40.00",
}
with path.open("x") as handle:
    handle.write("\n".join(f"{k}={v}" for k, v in env.items()) + "\n")
try:
    path.chmod(0o600)
except OSError:
    pass
print("Created .env. Keep it private. Admin email and password are inside.")
