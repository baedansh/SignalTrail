# SignalTrail local demo

Use Docker Desktop with Linux containers. From the repository root in PowerShell, run the following on first setup. Keep an existing .env if present.

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
docker compose -p signaltrailqa up --build -d
docker compose -p signaltrailqa ps
curl.exe --retry 12 --retry-all-errors --retry-delay 3 -f http://localhost:8080/api/trains
```

The API takes several seconds to start. Wait for ten trains before opening the map. The supplied placeholders are for an isolated loopback demo only. Choose private values before first startup for any shared environment. No railway key is required. Keep the same database password on subsequent starts.

1. Open [the map](http://localhost:5173/map) and search for 11055. Ten stations form nine colored segments. Gray means insufficient data.
2. Switch from JIO to AIRTEL. Compare the newly green sections. Set progress to 80% and click Apply. Look for the cyan marker between Bhusaval and Nashik Road. Use Live to resume the simulated clock.
3. Open [analytics](http://localhost:5173/analytics). A fresh database has 350 synthetic reports. Compare the total with [the summary API](http://localhost:8080/api/analytics/summary).
4. Explore [Swagger](http://localhost:8080/swagger-ui/index.html). Optional sign-in uses the seed values in .env.

![Airtel coverage at 80 percent](demo/map.png)

![Carrier and corridor analytics](demo/analytics.png)

Stop with `docker compose -p signaltrailqa down`. This retains the database volume.
