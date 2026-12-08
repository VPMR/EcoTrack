// EcoTrack JavaScript

const form = document.getElementById("carbonForm");
const calculateBtn = document.getElementById("calculateBtn");
const errorMessage = document.getElementById("errorMessage");

const resultsSection = document.getElementById("results");


// CALCULATE FOOTPRINT

form.addEventListener("submit", async function (event) {

    event.preventDefault();

    errorMessage.textContent = "";

    calculateBtn.disabled = true;
    calculateBtn.textContent = "Calculating...";

    try {

        const formData = new URLSearchParams(
            new FormData(form)
        );

        const response = await fetch("/api/calculate", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Calculation failed");
        }

        // Show total emissions
        document.getElementById("totalEmission").textContent =
            result.total.toFixed(2);

        // Show individual category emissions
        document.getElementById("electricityResult").textContent =
            result.electricity.toFixed(2) + " kg";

        document.getElementById("petrolResult").textContent =
            result.petrol.toFixed(2) + " kg";

        document.getElementById("transportResult").textContent =
            result.transport.toFixed(2) + " kg";

        document.getElementById("foodResult").textContent =
            result.food.toFixed(2) + " kg";


        // Update progress bars
        updateBar("electricityBar", result.electricity, result.total);
        updateBar("petrolBar", result.petrol, result.total);
        updateBar("transportBar", result.transport, result.total);
        updateBar("foodBar", result.food, result.total);


        // Generate recommendations
        showSuggestions(result);

        // Display results
        resultsSection.hidden = false;

        resultsSection.scrollIntoView({
            behavior: "smooth"
        });

        // Refresh history
        loadHistory();

    } catch (error) {

        errorMessage.textContent =
            "Error: " + error.message;

    } finally {

        calculateBtn.disabled = false;
        calculateBtn.textContent =
            "Calculate My Carbon Footprint 🌱";
    }

});


// UPDATE PROGRESS BARS

function updateBar(id, value, total) {

    const percentage = total > 0
        ? (value / total) * 100
        : 0;

    document.getElementById(id).style.width =
        percentage + "%";
}


// GENERATE GREEN RECOMMENDATIONS

function showSuggestions(result) {

    let suggestions = [];

    if (result.electricity > 40) {
        suggestions.push(
            "Switch off lights and appliances when not in use."
        );
        suggestions.push(
            "Use energy-efficient LED bulbs."
        );
    } else {
        suggestions.push(
            "Continue maintaining energy-efficient habits."
        );
    }

    if (result.petrol > 30) {
        suggestions.push(
            "Consider carpooling or using public transport."
        );
    } else {
        suggestions.push(
            "Keep reducing unnecessary vehicle trips."
        );
    }

    if (result.transport > 20) {
        suggestions.push(
            "Combine trips and consider walking or cycling for short distances."
        );
    }

    if (result.food > 100) {
        suggestions.push(
            "Try incorporating more plant-based meals into your diet."
        );
    } else {
        suggestions.push(
            "Continue making environmentally conscious food choices."
        );
    }

    suggestions.push(
        "Track your monthly footprint regularly to monitor your progress."
    );

    const list = document.createElement("ul");

    suggestions.forEach(function (item) {

        const li = document.createElement("li");
        li.textContent = item;
        list.appendChild(li);

    });

    const container = document.getElementById("suggestions");

    container.replaceChildren(list);
}


// LOAD CALCULATION HISTORY

async function loadHistory() {

    const historyBody =
        document.getElementById("historyBody");

    try {

        const response = await fetch("/api/history");

        if (!response.ok) {
            throw new Error("Could not load history");
        }

        const history = await response.json();

        historyBody.replaceChildren();

        if (history.length === 0) {

            const row = document.createElement("tr");
            const cell = document.createElement("td");

            cell.colSpan = 3;
            cell.textContent = "No calculations yet. Try the calculator!";

            row.appendChild(cell);
            historyBody.appendChild(row);

            return;
        }

        history.forEach(function (record) {

            const row = document.createElement("tr");

            const dateCell = document.createElement("td");
            dateCell.textContent = record.date;

            const totalCell = document.createElement("td");
            totalCell.textContent =
                Number(record.total).toFixed(2);

            const unitCell = document.createElement("td");
            unitCell.textContent = "kg CO₂e";

            row.appendChild(dateCell);
            row.appendChild(totalCell);
            row.appendChild(unitCell);

            historyBody.appendChild(row);

        });

    } catch (error) {

        historyBody.textContent = "Unable to load history.";

    }
}


// REFRESH HISTORY BUTTON

document.getElementById("refreshHistory")
    .addEventListener("click", loadHistory);


// LOAD HISTORY WHEN WEBSITE OPENS

loadHistory();