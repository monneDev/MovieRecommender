const BASE_URL = 'http://localhost:8080/api/v1/';

let form, descriptionInput, countSelect, resultsSection, submitBtn, mainTitle, recoH2;
let dailyMovieEl, weeklyMovieEl, dailyTvEl, weeklyTvEl;

document.addEventListener('DOMContentLoaded', () => {
    form = document.querySelector(".recommendationForm");
    descriptionInput = document.getElementById("description");
    countSelect = document.getElementById("count");
    resultsSection = document.getElementById("results");
    submitBtn = document.getElementById("submitBtn");
    mainTitle = document.getElementById("mainTitle");
    recoH2 = document.getElementById("reco");
    dailyMovieEl = document.getElementById("dailyMovie");
    weeklyMovieEl = document.getElementById("weeklyMovie");
    dailyTvEl = document.getElementById("dailyTv");
    weeklyTvEl = document.getElementById("weeklyTv");
    document.querySelectorAll('.carousel').forEach(initCarousel);

    recoH2.style.display = "none";

    document.querySelectorAll('input[name="contentType"]').forEach(radio => {
        radio.addEventListener("change", () => {
            const value = document.querySelector('input[name="contentType"]:checked').value;

            if (value === "movie") {
                mainTitle.textContent = "Discover Your Next Favorite Movie";
                submitBtn.textContent = "Find My Movies";
            } else {
                mainTitle.textContent = "Discover Your Next Favorite TV Show";
                submitBtn.textContent = "Find My TV Shows";
            }
        });
    });

    fetchTrending("movie", "day", dailyMovieEl);
    fetchTrending("movie", "week", weeklyMovieEl);
    fetchTrending("tv", "day", dailyTvEl);
    fetchTrending("tv", "week", weeklyTvEl);

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const description = descriptionInput.value.trim();
        const count = countSelect.value;
        const contentType = document.querySelector('input[name="contentType"]:checked').value;

        if (!description) {
            alert("Please describe what you want to watch.");
            return;
        }

        await fetchRecommendations(description, count, contentType)
        recoH2.style.display = "flex";
    });
});

async function fetchRecommendations(description, count, contentType) {
    submitBtn.disabled = true;
    submitBtn.textContent = "Finding...";

    try {
        const response = await fetch(`${BASE_URL}recommend?userPrompt=${encodeURIComponent(description)}&count=${count}&type=${contentType}`);

        if (!response.ok) throw new Error("Failed to fetch recommendations");

        const data = await response.json();
        renderResults(data, resultsSection);

    } catch (error) {
        alert("Something went wrong while fetching recommendations")
    } finally {
        submitBtn.disabled = false;
        const value = document.querySelector('input[name="contentType"]:checked').value;
        submitBtn.textContent = (value === "movie") ? "Find My Movies" : "Find My TV Shows";
    }
}

function renderResults(items, container) {
    container.innerHTML = "";

    if (!items || items.length === 0) {
        container.innerHTML = "<p>No results found. Try a different prompt!</p>";
        return;
    }

    items.forEach(item => {
        const card = document.createElement("div");
        card.classList.add("result-card");

        card.innerHTML = `
      <img src="${item.posterUrl || ""}" alt="${item.title}" />
      <h3>${item.title}</h3>
      <p>${item.genres?.join(" • ") || ""}</p>
      <p class="rating">⭐ ${item.rating?.toFixed(1) || "N/A "}</p>
    `;

        card.addEventListener("click", () => openModal(item))

        container.appendChild(card);

    });
}

function openModal(item) {
    const modal = document.getElementById("movieModal");
    const modalBody = document.getElementById("modalBody");
    const modalClose = document.getElementById("modalClose");

    const providers = item.providers || [];

    const flatRate = providers.filter(p => p.type === "flatrate");
    const rent = providers.filter(p => p.type === "rent");
    const buy = providers.filter(p => p.type === "buy");

    modalBody.innerHTML = `
    <img class="poster" src="${item.posterUrl || ''}" alt="${item.title}">
    <div class="details">
      <h2>${item.title}</h2>
      <p class="modal-meta">
        ${item.genres?.join(" • ") || "Unknown"}
        ${item.release ? " • " + item.release : ""}
        ${typeof item.rating === "number" ? ` • ⭐ ${item.rating.toFixed(1)}` : ""}
      </p>
      <p class="modal-overview">${item.overview || "No description available."}</p>
      
      <h4>Watch Providers</h4>

<div class="provider-grid">

    <div class="provider-column">
        <h5>Stream</h5>
        ${buildProviderList(flatRate)}
    </div>

    <div class="provider-column">
        <h5>Rent</h5>
        ${buildProviderList(rent)}
    </div>

    <div class="provider-column">
        <h5>Buy</h5>
        ${buildProviderList(buy)}
    </div>

</div>
    </div>
  `;

    modal.style.display = "flex";

    modalClose.onclick = () => {
        modal.style.display = "none";
    }

    window.onclick = (event) => {
        if (event.target === modal) {
            modal.style.display = "none";
        }
    }
}

function buildProviderList(list) {
    if (!list || list.length === 0) {
        return `<p class="empty">No Providers</p>`;
    }

    return list.map(p => `
        <div class="provider">
            <div class="provider-logo-wrapper">
                <img class="provider-logo"
                     src="https://image.tmdb.org/t/p/original${p.logoPath}"
                     alt="${p.name}">
            </div>
            <span>${p.name}</span>
        </div>
    `).join("");
}

async function fetchTrending(type, timeWindow, container) {
    try {
        const res = await fetch(`${BASE_URL}trending?type=${type}&timeWindow=${timeWindow}`);
        if (!res.ok) throw new Error("Failed to fetch trending content");

        const data = await res.json();
        renderRow(data, container);
    } catch (e) {
        console.error(e);
        container.innerHTML = "<p>Could not load trending right now.</p>";
    }
}

// --- NYT: render vandret række (til trending) ---
function renderRow(items, container) {
    container.innerHTML = "";

    if (!items || items.length === 0) {
        container.innerHTML = "<p>No trending right now.</p>";
        return;
    }

    items.forEach(item => {
        const card = document.createElement("div");
        card.classList.add("result-card");
        card.innerHTML = `
      <img src="${item.posterUrl || ""}" alt="${item.title}" />
      <h3>${item.title}</h3>
      <p>${item.genres?.join(" • ") || ""}</p>
      <p class="rating">⭐ ${item.rating?.toFixed(1) || "N/A "}</p>
    `;
        card.addEventListener("click", () => openModal(item));
        container.appendChild(card);
    });
}

// --- NYT: init pile for hver .carousel ---
function initCarousel(carouselEl) {
    const row = carouselEl.querySelector(".row");
    const prev = carouselEl.querySelector(".prev");
    const next = carouselEl.querySelector(".next");

    const page = () => Math.max(0, Math.floor(row.clientWidth * 0.9)); // scroll “næsten en side”
    const updateButtons = () => {
        // Vis/skjul pile afhængigt af scrollposition
        const atStart = row.scrollLeft <= 0;
        const atEnd = Math.ceil(row.scrollLeft + row.clientWidth) >= row.scrollWidth;
        prev.style.visibility = atStart ? "hidden" : "visible";
        next.style.visibility = atEnd ? "hidden" : "visible";
    };

    prev.addEventListener("click", () => {
        row.scrollBy({left: -page(), behavior: "smooth"});
    });
    next.addEventListener("click", () => {
        row.scrollBy({left: page(), behavior: "smooth"});
    });

    row.addEventListener("scroll", updateButtons);
    window.addEventListener("resize", updateButtons);

    updateButtons();
}
