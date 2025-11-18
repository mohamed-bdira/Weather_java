let socket = null; // prevent multiple connections

function main() {
    const country = document.querySelector("input").value.trim();
    if (country === "") {
        alert("Please enter a country or city name.");
        return;
    }

    // Clear old weather cards
    const weatherDiv = document.querySelector(".weather");
    weatherDiv.innerHTML = "";

    // Show loading indicator
    const loading = document.querySelector(".loading");
    loading.style.display = "block";

    // Close existing socket before creating a new one
    if (socket !== null && socket.readyState === WebSocket.OPEN) {
        socket.close();
    }

    socket = new WebSocket("ws://localhost:8080/ws/weather");

    socket.onopen = () => {
        console.log("WebSocket connected");
        socket.send(country);
    };

    socket.onmessage = (event) => {
        loading.style.display = "none";

        const msg = JSON.parse(event.data);
        displayWeather(msg);
    };

    socket.onerror = (err) => {
        console.error("WebSocket error:", err);
        loading.style.display = "none";
    };

    socket.onclose = () => {
        console.log("WebSocket closed");
    };
}

function displayWeather(msg) {
    const div = document.querySelector(".weather");
    div.innerHTML = "";

    const items = [
        { label: "Location", value: msg.location.name },
        { label: "Region", value: msg.location.region },
        { label: "Country", value: msg.location.country },
        { label: "Local Time", value: msg.location.localtime },
        { label: "Condition", value: msg.current.condition.text }
    ];

    items.forEach(i => {
        const item = document.createElement("div");
        item.className = "weather-item";
        item.innerHTML = `<span class="label">${i.label}:</span> ${i.value}`;
        div.appendChild(item);
    });

    const img = document.createElement("img");
    img.src = msg.current.condition.icon;
    div.appendChild(img);
}