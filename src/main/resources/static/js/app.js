
const API_URL = "http://localhost:8080";

// Safe HTML display
function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    }[char]));
}

// Get login token
function getToken() {
    return localStorage.getItem("token");
}

// Read API response safely
async function readResponse(response) {
    const text = await response.text();
    let result = {};

    try {
        result = text ? JSON.parse(text) : {};
    } catch (error) {
        result = { message: text };
    }

    if (!response.ok) {
        throw new Error(
            result.message ||
            result.error ||
            `Request failed: ${response.status}`
        );
    }

    return result;
}

// ======================================
// REGISTRATION
// ======================================

const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const userData = {
            fullName: document.getElementById("fullName").value,
            email: document.getElementById("email").value,
            phone: document.getElementById("phone").value,
            password: document.getElementById("password").value
        };

        const message = document.getElementById("registerMessage");

        try {
            const response = await fetch(`${API_URL}/api/users`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(userData)
            });

            await readResponse(response);

            message.textContent = "Registration successful! Please login.";
            message.style.color = "green";
            registerForm.reset();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}


// ======================================
// LOGIN
// ======================================

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const loginData = {
            email: document.getElementById("email").value,
            password: document.getElementById("password").value
        };

        const message = document.getElementById("loginMessage");

        try {
            const response = await fetch(`${API_URL}/api/auth/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(loginData)
            });

            const result = await readResponse(response);

            if (!result.token) {
                throw new Error("Login token not received.");
            }

            localStorage.setItem("token", result.token);

            message.textContent = "Login successful!";
            message.style.color = "green";

            // Decode JWT payload to get user role
            const payload = JSON.parse(
                atob(result.token.split(".")[1])
            );

            const role = payload.role;

            if (role === "ADMIN") {
                window.location.href = "admin-dashboard.html";
            } else if (role === "OWNER") {
                window.location.href = "owner-dashboard.html";
            } else if (role === "TENANT") {
                window.location.href = "tenant-dashboard.html";
            } else {
                window.location.href = "index.html";
            }

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}



// ======================================
// PROPERTY FORM DATA
// ======================================

function getPropertyFormData() {
    return {
        title: document.getElementById("title").value,
        description: document.getElementById("description").value,
        propertyType: document.getElementById("propertyType").value,
        address: document.getElementById("address").value,
        city: document.getElementById("city").value,
        state: document.getElementById("state").value,
        pincode: document.getElementById("pincode").value,
        rentAmount: document.getElementById("rentAmount").value,
        bedrooms: document.getElementById("bedrooms").value,
        bathrooms: document.getElementById("bathrooms").value,
        area: document.getElementById("area").value
    };
}

// ======================================
// ADD PROPERTY
// ======================================

const addPropertyForm = document.getElementById("addPropertyForm");

if (addPropertyForm) {
    addPropertyForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const token = getToken();
        const message = document.getElementById("propertyMessage");

        if (!token) {
            message.textContent = "Please login first.";
            message.style.color = "red";
            return;
        }

        try {
            const response = await fetch(`${API_URL}/api/owner/properties`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify(getPropertyFormData())
            });

            await readResponse(response);

            message.textContent = "Property added successfully!";
            message.style.color = "green";
            addPropertyForm.reset();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}

// ======================================
// AVAILABLE PROPERTIES
// ======================================

const propertyList = document.getElementById("property-list");

async function loadProperties(city = "") {
    if (!propertyList) return;

    propertyList.innerHTML = "<p>Loading properties...</p>";

    const token = getToken();

    if (!token) {
        propertyList.innerHTML =
            '<p>Please <a href="login.html">login</a> to view properties.</p>';
        return;
    }

    try {
        const endpoint = city.trim()
            ? `${API_URL}/api/tenant/properties/search?city=${encodeURIComponent(city)}`
            : `${API_URL}/api/tenant/properties`;

        const response = await fetch(endpoint, {
            headers: { "Authorization": `Bearer ${token}` }
        });

        const result = await readResponse(response);

        if (!Array.isArray(result) || result.length === 0) {
            propertyList.innerHTML = "<p>No properties found.</p>";
            return;
        }

        propertyList.innerHTML = result.map(property => `
            <div class="property-card">
                <div class="property-card-content">
                    <h3>${escapeHTML(property.title)}</h3>
                    <p>${escapeHTML(property.address)}, ${escapeHTML(property.city)}</p>
                    <p>Type: ${escapeHTML(property.propertyType)}</p>
                    <h4>₹${escapeHTML(property.rentAmount)} / month</h4>
                    <p>
                        Bedrooms: ${escapeHTML(property.bedrooms)}
                        | Bathrooms: ${escapeHTML(property.bathrooms)}
                    </p>
                    <button class="primary-button"
                        onclick="viewProperty(${Number(property.propertyId)})">
                        View Details
                    </button>
                </div>
            </div>
        `).join("");

    } catch (error) {
        propertyList.innerHTML = `<p>${escapeHTML(error.message)}</p>`;
    }
}

// Property search
const searchButton = document.getElementById("searchButton");

if (searchButton) {
    searchButton.addEventListener("click", function () {
        loadProperties(document.getElementById("citySearch").value);
    });
}

// Navigate to property details
function viewProperty(propertyId) {
    window.location.href = `property-details.html?id=${propertyId}`;
}

// ======================================
// PROPERTY DETAILS
// ======================================

const propertyDetails = document.getElementById("propertyDetails");

async function loadPropertyDetails() {
    if (!propertyDetails) return;

    const token = getToken();

    if (!token) {
        propertyDetails.innerHTML =
            '<p>Please <a href="login.html">login</a> to view property details.</p>';
        return;
    }

    const propertyId = new URLSearchParams(window.location.search).get("id");

    if (!propertyId || !/^\d+$/.test(propertyId)) {
        propertyDetails.innerHTML = "<p>Invalid property ID.</p>";
        return;
    }

    propertyDetails.innerHTML = "<p>Loading property details...</p>";

    try {
        const response = await fetch(`${API_URL}/api/tenant/properties`, {
            headers: { "Authorization": `Bearer ${token}` }
        });

        const properties = await readResponse(response);

        const property = properties.find(
            item => Number(item.propertyId) === Number(propertyId)
        );

        if (!property) {
            propertyDetails.innerHTML = "<p>Property not found or unavailable.</p>";
            return;
        }

        const today = new Date().toISOString().split("T")[0];

        propertyDetails.innerHTML = `
            <div class="property-detail-card">
                <h1>${escapeHTML(property.title)}</h1>
                <h2>₹${escapeHTML(property.rentAmount)} / month</h2>

                <div class="property-detail-info">
                    <p><strong>Description:</strong> ${escapeHTML(property.description)}</p>
                    <p><strong>Property Type:</strong> ${escapeHTML(property.propertyType)}</p>
                    <p><strong>Address:</strong> ${escapeHTML(property.address)}</p>
                    <p><strong>City:</strong> ${escapeHTML(property.city)}</p>
                    <p><strong>State:</strong> ${escapeHTML(property.state)}</p>
                    <p><strong>Pincode:</strong> ${escapeHTML(property.pincode)}</p>
                    <p><strong>Bedrooms:</strong> ${escapeHTML(property.bedrooms)}</p>
                    <p><strong>Bathrooms:</strong> ${escapeHTML(property.bathrooms)}</p>
                    <p><strong>Area:</strong> ${escapeHTML(property.area)}</p>
                </div>

                <section class="booking-section">
                    <h2>Request to Rent</h2>
                    <p>Select your preferred rental dates.</p>

                    <form id="bookingForm">
                        <label for="requestedStartDate">Rental Start Date</label>
                        <input type="date"
                            id="requestedStartDate"
                            min="${today}"
                            required>

                        <label for="requestedEndDate">Rental End Date</label>
                        <input type="date"
                            id="requestedEndDate"
                            min="${today}"
                            required>

                        <label for="bookingMessage">Message to Owner</label>
                        <textarea
                            id="bookingMessage"
                            rows="4"
                            placeholder="Write a message to the owner"></textarea>

                        <button type="submit" class="primary-button">
                            Request to Rent
                        </button>

                        <p id="bookingMessageStatus"></p>
                    </form>
                </section>

                <section class="booking-section">
                    <h2>Schedule a House Visit</h2>
                    <p>Choose your preferred date and time to visit this property.</p>

                    <form id="houseVisitForm">
                        <label for="visitDate">Visit Date</label>
                        <input
                            type="date"
                            id="visitDate"
                            min="${today}"
                            required>

                        <label for="visitTime">Visit Time</label>
                        <input
                            type="time"
                            id="visitTime"
                            required>

                        <button type="submit" class="primary-button">
                            Request House Visit
                        </button>

                        <p id="visitMessage"></p>
                    </form>
                </section>

                <!-- REVIEWS & RATINGS -->
                <section class="booking-section">
                    <h2>Reviews & Ratings</h2>

                    <div id="propertyReviews">
                        <p>Loading reviews...</p>
                    </div>

                    <h3>Write a Review</h3>

                    <form id="reviewForm">
                        <label for="reviewRating">Rating</label>

                        <select id="reviewRating" required>
                            <option value="">Select Rating</option>
                            <option value="5">5 - Excellent</option>
                            <option value="4">4 - Very Good</option>
                            <option value="3">3 - Good</option>
                            <option value="2">2 - Fair</option>
                            <option value="1">1 - Poor</option>
                        </select>

                        <label for="reviewComment">Comment</label>

                        <textarea
                            id="reviewComment"
                            rows="4"
                            maxlength="1000"
                            placeholder="Write your review here"></textarea>

                        <button type="submit" class="primary-button">
                            Submit Review
                        </button>

                        <p id="reviewMessage"></p>
                    </form>
                </section>

                <a href="properties.html" class="primary-button">
                    Back to Properties
                </a>
            </div>
        `;

        setupBookingForm(propertyId);
        setupHouseVisitForm(propertyId);
        loadPropertyReviews(propertyId);
        setupReviewForm(propertyId);

    } catch (error) {
        propertyDetails.innerHTML = `<p>${escapeHTML(error.message)}</p>`;
    }
}

// ======================================
// TENANT - SUBMIT BOOKING REQUEST
// ======================================

function setupBookingForm(propertyId) {
    const form = document.getElementById("bookingForm");

    if (!form) return;

    form.addEventListener("submit", async function (event) {
        event.preventDefault();

        const token = getToken();
        const message = document.getElementById("bookingMessageStatus");

        if (!token) {
            message.textContent = "Please login first.";
            message.style.color = "red";
            return;
        }

        const startDate = document.getElementById("requestedStartDate").value;
        const endDate = document.getElementById("requestedEndDate").value;

        if (endDate <= startDate) {
            message.textContent = "End date must be after start date.";
            message.style.color = "red";
            return;
        }

        const bookingData = {
            requestedStartDate: startDate,
            requestedEndDate: endDate,
            message: document.getElementById("bookingMessage").value
        };

        try {
            const response = await fetch(
                `${API_URL}/api/tenant/properties/${propertyId}/requests`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },
                    body: JSON.stringify(bookingData)
                }
            );

            await readResponse(response);

            message.textContent = "Rental request submitted successfully!";
            message.style.color = "green";
            form.reset();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}

// ======================================
// TENANT - SUBMIT HOUSE VISIT REQUEST
// ======================================

function setupHouseVisitForm(propertyId) {
    const form = document.getElementById("houseVisitForm");

    if (!form) return;

    form.addEventListener("submit", async function (event) {
        event.preventDefault();

        const token = getToken();
        const message = document.getElementById("visitMessage");

        if (!token) {
            message.textContent = "Please login first.";
            message.style.color = "red";
            return;
        }

        const visitData = {
            visitDate: document.getElementById("visitDate").value,
            visitTime: document.getElementById("visitTime").value
        };

        if (!visitData.visitDate || !visitData.visitTime) {
            message.textContent = "Please select visit date and time.";
            message.style.color = "red";
            return;
        }

        try {
            const response = await fetch(
                `${API_URL}/api/tenant/properties/${propertyId}/visits`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },
                    body: JSON.stringify(visitData)
                }
            );

            await readResponse(response);

            message.textContent =
                "House visit request submitted successfully!";

            message.style.color = "green";
            form.reset();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}

// ======================================
// RENTAL REQUESTS
// ======================================

const rentalRequestList =
    document.getElementById("rental-request-list");

// Tenant - View My Requests
async function loadTenantRequests() {
    if (!rentalRequestList) return;

    rentalRequestList.innerHTML = "<p>Loading your rental requests...</p>";

    try {
        const response = await fetch(`${API_URL}/api/tenant/requests`, {
            headers: {
                "Authorization": `Bearer ${getToken()}`
            }
        });

        const requests = await readResponse(response);

        if (!Array.isArray(requests) || requests.length === 0) {
            rentalRequestList.innerHTML = "<p>You have no rental requests.</p>";
            return;
        }

        rentalRequestList.innerHTML = requests.map(request => {
            const property = request.property || {};

            return `
                <div class="property-card">
                    <div class="property-card-content">
                        <h3>${escapeHTML(property.title || "Property")}</h3>
                        <p>City: ${escapeHTML(property.city)}</p>
                        <p>Start Date: ${escapeHTML(request.requestedStartDate)}</p>
                        <p>End Date: ${escapeHTML(request.requestedEndDate)}</p>
                        <p>Message: ${escapeHTML(request.message)}</p>
                        <p><strong>Status: ${escapeHTML(request.status)}</strong></p>
                    </div>
                </div>
            `;
        }).join("");

    } catch (error) {
        rentalRequestList.innerHTML = `<p>${escapeHTML(error.message)}</p>`;
    }
}

// Owner - View Incoming Requests
const ownerRequestList =
    document.getElementById("owner-rental-request-list");

async function loadOwnerRequests() {
    if (!ownerRequestList) return;

    ownerRequestList.innerHTML = "<p>Loading incoming requests...</p>";

    try {
        const response = await fetch(`${API_URL}/api/owner/requests`, {
            headers: {
                "Authorization": `Bearer ${getToken()}`
            }
        });

        const requests = await readResponse(response);

        if (!Array.isArray(requests) || requests.length === 0) {
            ownerRequestList.innerHTML = "<p>No rental requests received.</p>";
            return;
        }

        ownerRequestList.innerHTML = requests.map(request => {
            const property = request.property || {};
            const tenant = request.tenant || {};

            const actionButtons = request.status === "PENDING"
                ? `
                    <button class="primary-button"
                        onclick="updateRentalRequest(${Number(request.requestId)}, 'ACCEPTED')">
                        Accept
                    </button>

                    <button class="delete-button"
                        onclick="updateRentalRequest(${Number(request.requestId)}, 'REJECTED')">
                        Reject
                    </button>
                `
                : "";

            return `
                <div class="property-card">
                    <div class="property-card-content">
                        <h3>${escapeHTML(property.title || "Property")}</h3>
                        <p>Tenant: ${escapeHTML(tenant.fullName)}</p>
                        <p>Tenant Email: ${escapeHTML(tenant.email)}</p>
                        <p>Start Date: ${escapeHTML(request.requestedStartDate)}</p>
                        <p>End Date: ${escapeHTML(request.requestedEndDate)}</p>
                        <p>Message: ${escapeHTML(request.message)}</p>
                        <p><strong>Status: ${escapeHTML(request.status)}</strong></p>
                        ${actionButtons}
                    </div>
                </div>
            `;
        }).join("");

    } catch (error) {
        ownerRequestList.innerHTML = `<p>${escapeHTML(error.message)}</p>`;
    }
}

// Owner - Accept or Reject Request
async function updateRentalRequest(requestId, status) {
    const confirmed = confirm(
        `Are you sure you want to ${status.toLowerCase()} this request?`
    );

    if (!confirmed) return;

    try {
        const response = await fetch(
            `${API_URL}/api/owner/requests/${requestId}/status`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${getToken()}`
                },
                body: JSON.stringify({ status: status })
            }
        );

        await readResponse(response);

        alert(`Rental request ${status.toLowerCase()} successfully!`);
        await loadOwnerRequests();

    } catch (error) {
        alert(error.message);
    }
}

// ======================================
// OWNER DASHBOARD - MY PROPERTIES
// ======================================

const ownerPropertyList = document.getElementById("ownerPropertyList");

async function loadOwnerProperties() {
    if (!ownerPropertyList) return;

    ownerPropertyList.innerHTML = "<p>Loading your properties...</p>";

    try {
        const response = await fetch(`${API_URL}/api/owner/properties`, {
            headers: {
                "Authorization": `Bearer ${getToken()}`
            }
        });

        const result = await readResponse(response);

        if (!Array.isArray(result) || result.length === 0) {
            ownerPropertyList.innerHTML =
                "<p>You have not added any properties yet.</p>";
            return;
        }

        ownerPropertyList.innerHTML = result.map(property => `
            <div class="property-card">
                <div class="property-card-content">
                    <h3>${escapeHTML(property.title)}</h3>
                    <p>${escapeHTML(property.address)}, ${escapeHTML(property.city)}</p>
                    <p>Type: ${escapeHTML(property.propertyType)}</p>
                    <h4>₹${escapeHTML(property.rentAmount)} / month</h4>
                    <p>
                        Bedrooms: ${escapeHTML(property.bedrooms)}
                        | Bathrooms: ${escapeHTML(property.bathrooms)}
                    </p>
                    <p>Area: ${escapeHTML(property.area)} sq.ft</p>
                    <p>Status: ${property.isAvailable ? "Available" : "Not Available"}</p>

                    <div class="property-actions">
                        <button type="button" class="primary-button"
                            onclick="editProperty(${Number(property.propertyId)})">
                            Edit Property
                        </button>

                        <button type="button" class="delete-button"
                            onclick="deleteProperty(${Number(property.propertyId)})">
                            Delete Property
                        </button>
                    </div>
                </div>
            </div>
        `).join("");

    } catch (error) {
        ownerPropertyList.innerHTML = `<p>${escapeHTML(error.message)}</p>`;
    }
}

// Navigate to Edit Property
function editProperty(propertyId) {
    window.location.href = `edit-property.html?id=${propertyId}`;
}

// Delete Property
async function deleteProperty(propertyId) {
    if (!confirm("Are you sure you want to delete this property?")) return;

    try {
        const response = await fetch(
            `${API_URL}/api/owner/properties/${propertyId}`,
            {
                method: "DELETE",
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        await readResponse(response);
        alert("Property deleted successfully!");
        await loadOwnerProperties();

    } catch (error) {
        alert(error.message);
    }
}

// ======================================
// EDIT PROPERTY
// ======================================

const editPropertyForm = document.getElementById("editPropertyForm");

async function loadEditProperty() {
    if (!editPropertyForm) return;

    const message = document.getElementById("editPropertyMessage");
    const propertyId = new URLSearchParams(window.location.search).get("id");

    if (!getToken() || !propertyId || !/^\d+$/.test(propertyId)) {
        message.textContent = "Login or valid property ID is required.";
        message.style.color = "red";
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/api/owner/properties/${propertyId}`,
            {
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        const property = await readResponse(response);

        document.getElementById("propertyId").value = property.propertyId;
        document.getElementById("title").value = property.title ?? "";
        document.getElementById("description").value = property.description ?? "";
        document.getElementById("propertyType").value = property.propertyType ?? "";
        document.getElementById("address").value = property.address ?? "";
        document.getElementById("city").value = property.city ?? "";
        document.getElementById("state").value = property.state ?? "";
        document.getElementById("pincode").value = property.pincode ?? "";
        document.getElementById("rentAmount").value = property.rentAmount ?? "";
        document.getElementById("bedrooms").value = property.bedrooms ?? "";
        document.getElementById("bathrooms").value = property.bathrooms ?? "";
        document.getElementById("area").value = property.area ?? "";

        message.textContent = "Property details loaded.";
        message.style.color = "green";

    } catch (error) {
        message.textContent = error.message;
        message.style.color = "red";
    }
}

if (editPropertyForm) {
    editPropertyForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const message = document.getElementById("editPropertyMessage");
        const propertyId = document.getElementById("propertyId").value;

        try {
            const response = await fetch(
                `${API_URL}/api/owner/properties/${propertyId}`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${getToken()}`
                    },
                    body: JSON.stringify(getPropertyFormData())
                }
            );

            await readResponse(response);

            message.textContent = "Property updated successfully!";
            message.style.color = "green";

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}

// ======================================
// HOUSE VISITS
// ======================================

// Tenant - View My Visit Requests
const tenantVisitList =
    document.getElementById("tenant-visit-list");

async function loadTenantVisits() {
    if (!tenantVisitList) return;

    tenantVisitList.innerHTML =
        "<p>Loading your visit requests...</p>";

    try {
        const response = await fetch(
            `${API_URL}/api/tenant/visits`,
            {
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        const visits = await readResponse(response);

        if (!Array.isArray(visits) || visits.length === 0) {
            tenantVisitList.innerHTML =
                "<p>You have no house visit requests.</p>";
            return;
        }

        tenantVisitList.innerHTML = visits.map(visit => `
            <div class="property-card">
                <div class="property-card-content">
                    <h3>${escapeHTML(visit.property?.title || "Property")}</h3>
                    <p>Visit Date: ${escapeHTML(visit.visitDate)}</p>
                    <p>Visit Time: ${escapeHTML(visit.visitTime)}</p>
                    <p><strong>Status: ${escapeHTML(visit.status)}</strong></p>
                </div>
            </div>
        `).join("");

    } catch (error) {
        tenantVisitList.innerHTML =
            `<p>${escapeHTML(error.message)}</p>`;
    }
}

// Owner - View Received Visit Requests
const ownerVisitList =
    document.getElementById("owner-visit-list");

async function loadOwnerVisits() {
    if (!ownerVisitList) return;

    ownerVisitList.innerHTML =
        "<p>Loading received visit requests...</p>";

    try {
        const response = await fetch(
            `${API_URL}/api/owner/visits`,
            {
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        const visits = await readResponse(response);

        if (!Array.isArray(visits) || visits.length === 0) {
            ownerVisitList.innerHTML =
                "<p>No house visit requests received.</p>";
            return;
        }

        ownerVisitList.innerHTML = visits.map(visit => {
            const tenant = visit.tenant || {};

            const buttons = visit.status === "PENDING"
                ? `
                    <button class="primary-button"
                        onclick="updateVisitStatus(${Number(visit.visitId)}, 'APPROVED')">
                        Approve
                    </button>

                    <button class="delete-button"
                        onclick="updateVisitStatus(${Number(visit.visitId)}, 'REJECTED')">
                        Reject
                    </button>
                `
                : "";

            return `
                <div class="property-card">
                    <div class="property-card-content">
                        <h3>${escapeHTML(visit.property?.title || "Property")}</h3>
                        <p>Tenant: ${escapeHTML(tenant.fullName || "")}</p>
                        <p>Tenant Email: ${escapeHTML(tenant.email || "")}</p>
                        <p>Visit Date: ${escapeHTML(visit.visitDate)}</p>
                        <p>Visit Time: ${escapeHTML(visit.visitTime)}</p>
                        <p><strong>Status: ${escapeHTML(visit.status)}</strong></p>
                        ${buttons}
                    </div>
                </div>
            `;
        }).join("");

    } catch (error) {
        ownerVisitList.innerHTML =
            `<p>${escapeHTML(error.message)}</p>`;
    }
}

// Owner - Approve or Reject Visit
async function updateVisitStatus(visitId, status) {
    if (!confirm(`Are you sure you want to ${status.toLowerCase()} this visit?`)) {
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/api/owner/visits/${visitId}/status`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${getToken()}`
                },
                body: JSON.stringify({ status: status })
            }
        );

        await readResponse(response);

        alert(`House visit ${status.toLowerCase()} successfully!`);

        await loadOwnerVisits();

    } catch (error) {
        alert(error.message);
    }
}

// ======================================
// PAGE INITIALIZATION
// ======================================

if (propertyList) loadProperties();
if (propertyDetails) loadPropertyDetails();
if (ownerPropertyList) loadOwnerProperties();
if (editPropertyForm) loadEditProperty();

if (rentalRequestList) loadTenantRequests();
if (ownerRequestList) loadOwnerRequests();

if (tenantVisitList) loadTenantVisits();
if (ownerVisitList) loadOwnerVisits();


// ======================================
// NOTIFICATIONS
// ======================================

// Get notification list element
const notificationList =
    document.getElementById("notification-list");

// Load notifications
async function loadNotifications() {

    if (!notificationList) return;

    notificationList.innerHTML =
        "<p>Loading notifications...</p>";

    const token = getToken();

    if (!token) {
        notificationList.innerHTML =
            '<p>Please login first.</p>';
        return;
    }

    try {

        const response = await fetch(
            `${API_URL}/api/notifications`,
            {
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            }
        );

        const notifications = await readResponse(response);

        if (!Array.isArray(notifications) ||
            notifications.length === 0) {

            notificationList.innerHTML =
                "<p>No notifications available.</p>";

            return;
        }

        notificationList.innerHTML = notifications.map(notification => {

            const notificationId =
                Number(notification.notificationId);

            const isRead = notification.isRead === true;

            return `
                <div class="property-card">

                    <div class="property-card-content">

                        <h3>
                            ${escapeHTML(notification.message)}
                        </h3>

                        <p>
                            Status:
                            <strong>
                                ${isRead ? "Read" : "Unread"}
                            </strong>
                        </p>

                        <p>
                            ${escapeHTML(notification.createdAt || "")}
                        </p>

                        ${!isRead ? `
                            <button
                                class="primary-button"
                                onclick="markNotificationAsRead(${notificationId})">
                                Mark as Read
                            </button>
                        ` : ""}

                    </div>

                </div>
            `;

        }).join("");

    } catch (error) {

        notificationList.innerHTML =
            `<p>${escapeHTML(error.message)}</p>`;

    }

}


// Mark notification as read
async function markNotificationAsRead(notificationId) {

    try {

        const response = await fetch(
            `${API_URL}/api/notifications/${notificationId}/read`,
            {
                method: "PUT",
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        await readResponse(response);

        alert("Notification marked as read!");

        await loadNotifications();

    } catch (error) {

        alert(error.message);

    }

}


// Initialize notifications page
if (notificationList) {
    loadNotifications();
}


// ======================================
// ADMIN DASHBOARD
// ======================================

// Admin - View All Users
const adminUsers = document.getElementById("admin-users");

async function loadAdminUsers() {

    if (!adminUsers) return;

    adminUsers.innerHTML = "<p>Loading users...</p>";

    try {
        const response = await fetch(
            `${API_URL}/api/admin/users`,
            {
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        const users = await readResponse(response);

        if (!Array.isArray(users) || users.length === 0) {
            adminUsers.innerHTML = "<p>No users found.</p>";
            return;
        }

        adminUsers.innerHTML = users.map(user => `
            <div class="property-card">
                <div class="property-card-content">

                    <h3>${escapeHTML(user.fullName)}</h3>
                    <p>Email: ${escapeHTML(user.email)}</p>
                    <p>Phone: ${escapeHTML(user.phone)}</p>
                    <p>Role: ${escapeHTML(user.role)}</p>

                    <p>
                        Status:
                        <strong>
                            ${user.isActive ? "Active" : "Inactive"}
                        </strong>
                    </p>

                    <button
                        class="primary-button"
                        onclick="updateAdminUserStatus(
                            ${Number(user.userId)},
                            ${!user.isActive}
                        )">
                        ${user.isActive ? "Deactivate" : "Activate"}
                    </button>

                </div>
            </div>
        `).join("");

    } catch (error) {
        adminUsers.innerHTML =
            `<p>${escapeHTML(error.message)}</p>`;
    }
}


// Admin - Activate or Deactivate User
async function updateAdminUserStatus(userId, isActive) {

    if (!confirm(
        `Are you sure you want to ${isActive ? "activate" : "deactivate"} this user?`
    )) return;

    try {
        const response = await fetch(
            `${API_URL}/api/admin/users/${userId}/status?isActive=${isActive}`,
            {
                method: "PUT",
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        await readResponse(response);

        alert("User status updated successfully!");

        await loadAdminUsers();

    } catch (error) {
        alert(error.message);
    }
}


// Admin - View All Properties
const adminProperties =
    document.getElementById("admin-properties");

async function loadAdminProperties() {

    if (!adminProperties) return;

    adminProperties.innerHTML =
        "<p>Loading properties...</p>";

    try {
        const response = await fetch(
            `${API_URL}/api/admin/properties`,
            {
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        const properties = await readResponse(response);

        if (!Array.isArray(properties) || properties.length === 0) {
            adminProperties.innerHTML =
                "<p>No properties found.</p>";
            return;
        }

        adminProperties.innerHTML = properties.map(property => `
            <div class="property-card">
                <div class="property-card-content">

                    <h3>${escapeHTML(property.title)}</h3>

                    <p>City: ${escapeHTML(property.city)}</p>

                    <p>
                        Rent: ₹${escapeHTML(property.rentAmount)} / month
                    </p>

                    <p>
                        Status:
                        ${property.isAvailable ? "Available" : "Not Available"}
                    </p>

                    <button
                        class="delete-button"
                        onclick="deleteAdminProperty(
                            ${Number(property.propertyId)}
                        )">
                        Delete Property
                    </button>

                </div>
            </div>
        `).join("");

    } catch (error) {
        adminProperties.innerHTML =
            `<p>${escapeHTML(error.message)}</p>`;
    }
}


// Admin - Delete Property
async function deleteAdminProperty(propertyId) {

    if (!confirm("Are you sure you want to delete this property?")) {
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/api/admin/properties/${propertyId}`,
            {
                method: "DELETE",
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        await readResponse(response);

        alert("Property deleted successfully!");

        await loadAdminProperties();

    } catch (error) {
        alert(error.message);
    }
}


// Admin - Dashboard Statistics
async function loadAdminDashboard() {

    try {
        const response = await fetch(
            `${API_URL}/api/admin/dashboard`,
            {
                headers: {
                    "Authorization": `Bearer ${getToken()}`
                }
            }
        );

        const result = await readResponse(response);

        console.log("Admin Dashboard:", result);

    } catch (error) {
        console.error("Dashboard Error:", error.message);
    }
}


// Admin Page Initialization
if (adminUsers) {
    loadAdminUsers();
}

if (adminProperties) {
    loadAdminProperties();
    loadAdminDashboard();
}


// ======================================
// REVIEWS & RATINGS
// ======================================

// Load reviews for a property
async function loadPropertyReviews(propertyId) {
    const reviewList = document.getElementById("propertyReviews");

    if (!reviewList) return;

    const token = getToken();

    try {
        const response = await fetch(
            `${API_URL}/api/properties/${propertyId}/reviews`,
            {
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            }
        );

        const reviews = await readResponse(response);

        if (!Array.isArray(reviews) || reviews.length === 0) {
            reviewList.innerHTML = "<p>No reviews yet.</p>";
            return;
        }

        const average = (
            reviews.reduce((sum, review) => sum + Number(review.rating || 0), 0)
            / reviews.length
        ).toFixed(1);

        reviewList.innerHTML = `
            <h3>⭐ ${average} / 5 (${reviews.length} reviews)</h3>

            ${reviews.map(review => `
                <div class="review-card">
                    <p>⭐ ${escapeHTML(review.rating)} / 5</p>
                    <p>${escapeHTML(review.comment || "No comment")}</p>
                    <small>${escapeHTML(review.createdAt || "")}</small>
                </div>
            `).join("")}
        `;

    } catch (error) {
        reviewList.innerHTML =
            `<p>${escapeHTML(error.message)}</p>`;
    }
}


// Submit a review
function setupReviewForm(propertyId) {
    const reviewForm = document.getElementById("reviewForm");
    const reviewMessage = document.getElementById("reviewMessage");

    if (!reviewForm) return;

    reviewForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const token = getToken();

        if (!token) {
            reviewMessage.textContent = "Please login first.";
            reviewMessage.style.color = "red";
            return;
        }

        const rating = document.getElementById("reviewRating").value;
        const comment = document.getElementById("reviewComment").value.trim();

        if (!rating) {
            reviewMessage.textContent = "Please select a rating.";
            reviewMessage.style.color = "red";
            return;
        }

        try {
            const response = await fetch(
                `${API_URL}/api/tenant/properties/${propertyId}/reviews`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },
                    body: JSON.stringify({
                        rating: Number(rating),
                        comment: comment
                    })
                }
            );

            await readResponse(response);

            reviewMessage.textContent = "Review submitted successfully!";
            reviewMessage.style.color = "green";

            reviewForm.reset();

            await loadPropertyReviews(propertyId);

        } catch (error) {
            reviewMessage.textContent = error.message;
            reviewMessage.style.color = "red";
        }
    });
}
