"""Optional, one-time seed for a fresh local deployment. Never contacts external systems."""
import datetime as dt
import json
import secrets
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import HTTPError
root = Path(__file__).resolve().parents[1]
env = dict(line.split("=",1) for line in (root/".env").read_text().splitlines() if "=" in line and not line.startswith("#"))
base = "http://127.0.0.1:5173"
def call(path, method="GET", body=None, token=None):
    headers={"Content-Type":"application/json"}
    if token: headers["Authorization"]="Bearer "+token
    req=Request(base+path, method=method, headers=headers, data=json.dumps(body).encode() if body is not None else None)
    try:
        with urlopen(req,timeout=15) as res:
            raw=res.read()
            return json.loads(raw) if raw else None
    except HTTPError as e:
        raise SystemExit(f"{method} {path}: HTTP {e.code} {e.read().decode()}") from e
token=call("/api/auth/login","POST",{"email":env["ADMIN_EMAIL"],"password":env["ADMIN_PASSWORD"]})["accessToken"]
def post(path, payload):
    return call(path,"POST",payload,token)
if call("/api/v1/lines",token=token):
    raise SystemExit("Demo seed expects an empty transport database; no changes made.")
origin=post("/api/v1/stations",{"code":"CAS","name":"Casablanca","address":"Demo station","status":"ACTIVE"})
dest=post("/api/v1/stations",{"code":"RBA","name":"Rabat","address":"Demo station","status":"ACTIVE"})
line=post("/api/v1/lines",{"code":"CAS-RBA","name":"Casablanca – Rabat","description":"Illustrative demo route"})
for i,station in enumerate([origin,dest],1):
    post(f"/api/v1/lines/{line['id']}/stations",{"stationId":station["id"],"sequenceOrder":i})
date=dt.date.today()+dt.timedelta(days=1)
schedule=post("/api/v1/schedules",{"lineId":line["id"],"name":"Demo service","validFrom":date.isoformat(),"validUntil":(date+dt.timedelta(days=30)).isoformat(),"firstDepartureTime":"10:00","lastDepartureTime":"10:00","frequencyMinutes":60,"operatingDays":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"]})
trips=post("/api/v1/trips/generate",{"scheduleId":schedule["id"],"date":date.isoformat(),"minutesPerSegment":75})
driver_password=secrets.token_urlsafe(18)
driver=post("/api/auth/drivers",{"firstName":"Demo","lastName":"Driver","email":"driver@example.test","password":driver_password})
vehicle=post("/api/v1/vehicles",{"registrationNumber":"DEMO-001","brand":"Demo","model":"Coach","capacity":32,"type":"BUS"})
post(f"/api/v1/trips/{trips[0]['id']}/assignments",{"vehicleId":vehicle["id"],"driverId":driver["id"]})
print(f"Demo journey created: Casablanca → Rabat on {date.isoformat()}.")
print(f"Demo driver account: driver@example.test / {driver_password} — keep this private.")
print("Create a passenger account in the web UI and search the demo date.")
