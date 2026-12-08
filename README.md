# EcoTrack

A web-based carbon footprint calculator that estimates monthly emissions from electricity, petrol, public transport and food habits.

## Live Website

https://ecotrack-msb7.onrender.com

## Main Features

- Calculate an estimated monthly carbon footprint (kg CO₂e).
- See a breakdown of emissions by category.
- Get green recommendations based on the results.
- Save each calculation and view the history.

## Technologies Used

- **Frontend:** HTML, CSS, JavaScript
- **Backend:** Java 21 (built-in `HttpServer`, no external libraries)
- **Storage:** Text file (`data/history.txt`)
- **Container:** Docker

## Project Structure

```
EcoTrack/
├── src/
│   ├── Main.java              # Web server and API
│   └── CarbonCalculator.java  # Emission calculations
├── web/
│   ├── index.html
│   ├── script.js
│   └── style.css
├── Dockerfile
└── Start-EcoTrack.bat         # One-click start on Windows
```

## How It Is Calculated

| Category | Factor used |
|---|---|
| Electricity | 0.716 kg CO₂e per kWh |
| Petrol | 2.31 kg CO₂e per litre |
| Bus travel | 0.08 kg CO₂e per km |
| Food | 60 (vegetarian), 120 (mixed) or 180 (non-vegetarian) kg CO₂e per month |

These are illustrative factors, so results are estimates.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/calculate` | Calculate and save a footprint |
| GET | `/api/history` | List saved calculations, newest first |

## Running the Project

**Windows:** install JDK 21, then double-click `Start-EcoTrack.bat`. It opens http://127.0.0.1:8081.

**Command line:**

```
javac --add-modules jdk.httpserver -d out src/Main.java src/CarbonCalculator.java
java --add-modules jdk.httpserver -cp out Main
```

Then open http://localhost:8080. Set the `PORT` environment variable to use another port.

**Docker:**

```
docker build -t ecotrack .
docker run -p 8080:8080 ecotrack
```
