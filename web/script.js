
const API = "/api";

// SHOW LOGIN
function showLogin() {
    document.getElementById("loginSection").classList.remove("hidden");
    document.getElementById("registerSection").classList.add("hidden");
    document.getElementById("dashboardSection").classList.add("hidden");
}

// SHOW REGISTRATION
function showRegister() {
    document.getElementById("loginSection").classList.add("hidden");
    document.getElementById("registerSection").classList.remove("hidden");
    document.getElementById("dashboardSection").classList.add("hidden");
}

// GET LOGGED-IN USER
function currentUser() {
    return localStorage.getItem("emergencyUserId");
}

// API REQUEST FUNCTION
async function apiRequest(path, data = null) {

    let options = {};

    if (data !== null) {
        options = {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams(data)
        };
    }

    const response = await fetch(API + path, options);
    const result = await response.json();

    if (!response.ok || !result.success) {
        throw new Error(result.message || "Something went wrong");
    }

    return result;
}

// SHOW DASHBOARD
function showDashboard(name) {

    document.getElementById("loginSection").classList.add("hidden");
    document.getElementById("registerSection").classList.add("hidden");
    document.getElementById("dashboardSection").classList.remove("hidden");

    document.getElementById("logoutBtn").classList.remove("hidden");
    document.getElementById("welcomeName").textContent = "Welcome, " + name;

    loadContacts();
    loadHistory();
}

// REGISTER
document.getElementById("registerForm").addEventListener("submit", async function(e) {

    e.preventDefault();

    const message = document.getElementById("registerMessage");

    try {

        const result = await apiRequest("/register", {
            name: document.getElementById("regName").value.trim(),
            email: document.getElementById("regEmail").value.trim(),
            password: document.getElementById("regPassword").value
        });

        message.style.color = "green";
        message.textContent = result.message;

        this.reset();

        setTimeout(showLogin, 1000);

    } catch (error) {

        message.style.color = "red";
        message.textContent = error.message;
    }
});

// LOGIN
document.getElementById("loginForm").addEventListener("submit", async function(e) {

    e.preventDefault();

    const message = document.getElementById("loginMessage");

    try {

        const result = await apiRequest("/login", {
            email: document.getElementById("loginEmail").value.trim(),
            password: document.getElementById("loginPassword").value
        });

        localStorage.setItem("emergencyUserId", result.userId);
        localStorage.setItem("emergencyUserName", result.name);

        showDashboard(result.name);

        this.reset();

    } catch (error) {

        message.textContent = error.message;
    }
});

// LOAD CONTACTS
async function loadContacts() {

    const list = document.getElementById("contactList");

    try {

        const result = await apiRequest(
            "/contacts?userId=" + encodeURIComponent(currentUser())
        );

        list.innerHTML = "";

        if (result.contacts.length === 0) {
            list.textContent = "No emergency contacts added yet.";
            return;
        }

        result.contacts.forEach(contact => {

            const item = document.createElement("div");
            item.className = "contact-item";

            const details = document.createElement("span");

            details.textContent =
                contact.name + " - " + contact.phone +
                (contact.relationship ? " (" + contact.relationship + ")" : "");

            const button = document.createElement("button");
            button.className = "delete-btn";
            button.textContent = "Delete";

            button.addEventListener("click", function() {
                deleteContact(contact.id);
            });

            item.appendChild(details);
            item.appendChild(button);

            list.appendChild(item);
        });

    } catch (error) {

        list.textContent = error.message;
    }
}

// ADD CONTACT
document.getElementById("contactForm").addEventListener("submit", async function(e) {

    e.preventDefault();

    try {

        await apiRequest("/contacts/add", {
            userId: currentUser(),
            name: document.getElementById("contactName").value.trim(),
            phone: document.getElementById("contactPhone").value.trim(),
            relationship: document.getElementById("contactRelation").value.trim()
        });

        this.reset();

        loadContacts();

        alert("Emergency contact added successfully!");

    } catch (error) {

        alert(error.message);
    }
});

// DELETE CONTACT
async function deleteContact(id) {

    const confirmed = confirm("Are you sure you want to delete this contact?");

    if (!confirmed) return;

    try {

        await apiRequest("/contacts/delete", {
            userId: currentUser(),
            contactId: id
        });

        alert("Contact deleted successfully!");

        loadContacts();

    } catch (error) {

        alert(error.message);
    }
}

// GENERATE SOS ALERT
async function generateSOS() {

    const confirmed = confirm(
        "Are you sure you want to generate an emergency SOS alert?"
    );

    if (!confirmed) {
        return;
    }

    // ASK FOR LOCATION
    const location = window.prompt(
        "ENTER YOUR CURRENT ADDRESS OR LOCATION:\n\nExample: Solan, Himachal Pradesh"
    );

    if (location === null) {
        alert("SOS cancelled.");
        return;
    }

    if (location.trim() === "") {
        alert("Please enter your address before generating SOS.");
        return;
    }

    try {

        const result = await apiRequest("/sos", {
            userId: currentUser(),
            location: location.trim()
        });

        alert("SOS ALERT GENERATED SUCCESSFULLY!\n\n" + result.message);

        loadHistory();

    } catch (error) {

        alert("SOS FAILED!\n" + error.message);
    }
}

// LOAD ALERT HISTORY
async function loadHistory() {

    const list = document.getElementById("historyList");

    try {

        const result = await apiRequest(
            "/history?userId=" + encodeURIComponent(currentUser())
        );

        list.innerHTML = "";

        if (result.alerts.length === 0) {
            list.textContent = "No SOS alerts generated yet.";
            return;
        }

        result.alerts.forEach(alertData => {

            const item = document.createElement("div");
            item.className = "history-item";

            const details = document.createElement("div");

            details.textContent =
                "Alert #" + alertData.id +
                " | Location: " + alertData.location +
                " | Status: " + alertData.status +
                " | Time: " + alertData.time;

            item.appendChild(details);

            list.appendChild(item);
        });

    } catch (error) {

        list.textContent = error.message;
    }
}

// LOGOUT
function logout() {

    localStorage.removeItem("emergencyUserId");
    localStorage.removeItem("emergencyUserName");

    document.getElementById("logoutBtn").classList.add("hidden");

    showLogin();
}

// RESTORE LOGIN AFTER REFRESH
window.addEventListener("DOMContentLoaded", function() {

    const userId = currentUser();
    const name = localStorage.getItem("emergencyUserName");

    if (userId && name) {
        showDashboard(name);
    } else {
        showLogin();
    }
});
