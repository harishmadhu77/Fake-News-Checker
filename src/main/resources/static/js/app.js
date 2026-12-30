const pages = document.querySelectorAll(".page");
const navLinks = document.querySelectorAll("[data-page]");
const menuToggle = document.getElementById("menu-toggle");
const navMenu = document.getElementById("nav-links");
const themeToggle = document.getElementById("theme-toggle");
const themeIcon = document.getElementById("theme-icon");

function showPage(pageName) {
    pages.forEach(page => page.classList.toggle("active", page.id === `${pageName}-page`));
    document.querySelectorAll(".nav-link").forEach(link =>
        link.classList.toggle("active", link.dataset.page === pageName));
    navMenu.classList.remove("open");
    menuToggle.setAttribute("aria-expanded", "false");
    window.scrollTo({ top: 0, behavior: "smooth" });
    if (pageName === "history") loadHistory();
    if (pageName === "check") loadStats();
}

navLinks.forEach(link => link.addEventListener("click", () => showPage(link.dataset.page)));
menuToggle.addEventListener("click", () => {
    const open = navMenu.classList.toggle("open");
    menuToggle.setAttribute("aria-expanded", String(open));
});

function applyTheme(theme) {
    document.documentElement.dataset.theme = theme;
    themeIcon.textContent = theme === "dark" ? "☀" : "☾";
    localStorage.setItem("theme", theme);
}

const savedTheme = localStorage.getItem("theme");
applyTheme(savedTheme || (window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light"));
themeToggle.addEventListener("click", () =>
    applyTheme(document.documentElement.dataset.theme === "dark" ? "light" : "dark"));

const form = document.getElementById("prediction-form");
const headlineInput = document.getElementById("headline");
const characterCount = document.getElementById("character-count");
const checkButton = document.getElementById("check-button");
const formMessage = document.getElementById("form-message");
const resultCard = document.getElementById("result-card");

headlineInput.addEventListener("input", () =>
    characterCount.textContent = `${headlineInput.value.length} / 500`);

form.addEventListener("submit", async event => {
    event.preventDefault();
    const headline = headlineInput.value.trim();
    if (!headline) {
        showMessage(formMessage, "Enter a headline before checking.");
        return;
    }

    setLoading(true);
    hideMessage(formMessage);
    resultCard.classList.add("hidden");
    try {
        const response = await fetch("/api/predict", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ headline })
        });
        const data = await response.json();
        if (!response.ok) throw new Error(data.error || "Prediction failed.");

        document.getElementById("result-title").textContent = data.label;
        document.getElementById("result-confidence").textContent =
            `${Math.round(data.confidence * 100)}%`;
        resultCard.classList.remove("hidden");
        loadStats();
    } catch (error) {
        showMessage(formMessage, error.message);
    } finally {
        setLoading(false);
    }
});

function setLoading(loading) {
    checkButton.disabled = loading;
    checkButton.querySelector(".button-label").textContent =
        loading ? "Checking..." : "Check headline";
    checkButton.querySelector(".spinner").classList.toggle("hidden", !loading);
}

function showMessage(element, message) {
    element.textContent = message;
    element.classList.remove("hidden");
}

function hideMessage(element) {
    element.classList.add("hidden");
}

async function loadStats() {
    try {
        const response = await fetch("/api/stats");
        const data = await response.json();
        if (!response.ok) throw new Error(data.error || "Stats unavailable.");
        document.getElementById("accuracy").textContent = formatPercent(data.accuracy);
        document.getElementById("precision").textContent = formatPercent(data.precision);
        document.getElementById("recall").textContent = formatPercent(data.recall);
    } catch (error) {
        document.getElementById("accuracy").textContent = "—";
        document.getElementById("precision").textContent = "—";
        document.getElementById("recall").textContent = "—";
        showMessage(formMessage, error.message);
    }
}

function formatPercent(value) {
    return `${Math.round(value * 100)}%`;
}

const historyMessage = document.getElementById("history-message");
const historyBody = document.getElementById("history-body");
const historyCount = document.getElementById("history-count");

async function loadHistory() {
    historyMessage.classList.add("hidden");
    historyBody.innerHTML = '<tr><td colspan="4" class="empty-row">Loading history...</td></tr>';
    try {
        const response = await fetch("/api/history");
        const data = await response.json();
        if (!response.ok) throw new Error(data.error || "History unavailable.");
        historyCount.textContent = `${data.length} ${data.length === 1 ? "check" : "checks"}`;
        if (data.length === 0) {
            historyBody.innerHTML = '<tr><td colspan="4" class="empty-row">No checks saved yet.</td></tr>';
            return;
        }
        historyBody.innerHTML = data.map(item => `
            <tr>
                <td>${escapeHtml(item.headline)}</td>
                <td>${escapeHtml(item.label)}</td>
                <td>${Math.round(item.confidence * 100)}%</td>
                <td>${new Date(item.checkedAt).toLocaleString()}</td>
            </tr>`).join("");
    } catch (error) {
        historyCount.textContent = "0 checks";
        historyBody.innerHTML = '<tr><td colspan="4" class="empty-row">History unavailable.</td></tr>';
        showMessage(historyMessage, error.message);
    }
}

document.getElementById("refresh-history").addEventListener("click", loadHistory);

function escapeHtml(value) {
    const element = document.createElement("div");
    element.textContent = value;
    return element.innerHTML;
}
