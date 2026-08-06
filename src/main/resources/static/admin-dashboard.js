 const API_URL = window.location.origin + "/api/report";

const token = localStorage.getItem("token");

if (!token) {
    window.location.href = "login.html";
}

let allReports = [];
let currentPage = 1;
const reportsPerPage = 10;

window.onload = function () {
    loadReports();
};

async function loadReports() {

    try {

        const response = await fetch(API_URL + "/all", {
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        if (!response.ok) {
            alert("Access Denied");
            return;
        }

        allReports = await response.json();

        updateStatistics();

        displayReports();
    } catch (error) {

        console.error(error);

        alert("Unable to load reports.");

    }

}

function updateStatistics() {

    let pending = 0;
    let approved = 0;
    let rejected = 0;
    let resolved = 0;

    allReports.forEach(report => {

        switch (report.status) {

            case "Pending":
                pending++;
                break;

            case "Approved":
                approved++;
                break;

            case "Rejected":
                rejected++;
                break;

            case "Resolved":
                resolved++;
                break;

        }

    });

    document.getElementById("totalReports").innerText = allReports.length;
    document.getElementById("pendingReports").innerText = pending;
    document.getElementById("approvedReports").innerText = approved;
    document.getElementById("rejectedReports").innerText = rejected;
    document.getElementById("resolvedReports").innerText = resolved;

}

function displayReports(reports = allReports) {

    const tbody = document.getElementById("reportTableBody");

    tbody.innerHTML = "";

    const start = (currentPage - 1) * reportsPerPage;
    const end = start + reportsPerPage;

    const pageReports = reports.slice(start, end);

    pageReports.forEach(report => {

        let image = "No Image";

        if (report.imageUrl) {

            image = `
            <img
            src="${report.imageUrl}"
            width="70"
            height="70"
            style="border-radius:8px;cursor:pointer;object-fit:cover;"
            onclick="openImage('${report.imageUrl}')">
            `;

        }

        let reporter = report.user ? report.user.email : "Unknown";

        let submitted = report.submittedAt
            ? new Date(report.submittedAt).toLocaleString()
            : "-";

        let status = "";

        switch(report.status){

            case "Pending":
                status = `<span class="pending">${report.status}</span>`;
                break;

            case "Approved":
                status = `<span class="approved">${report.status}</span>`;
                break;

            case "Rejected":
                status = `<span class="rejected">${report.status}</span>`;
                break;

            case "Resolved":
                status = `<span class="resolved">${report.status}</span>`;
                break;

        }

        tbody.innerHTML += `

<tr>

<td>${report.id}</td>

<td>${image}</td>

<td>${report.location}</td>

<td>
<a href="https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(report.location)}" target="_blank">
📍 View Map
</a>
</td>

<td>${report.pollutionType}</td>

<td>${report.description}</td>

<td>${reporter}</td>

<td>${submitted}</td>

<td>${status}</td>

<td>

<button class="approve-btn"
onclick="approveReport(${report.id})">

Approve

</button>

<button class="reject-btn"
onclick="rejectReport(${report.id})">

Reject

</button>

<button class="resolve-btn"
onclick="resolveReport(${report.id})">

Resolve

</button>

</td>

</tr>

`;

    });

    updatePagination(reports.length);

}

function searchReports() {

    const keyword = document
        .getElementById("searchInput")
        .value
        .toLowerCase();

    const filtered = allReports.filter(report =>

        report.location.toLowerCase().includes(keyword)

    );

    currentPage = 1;
    displayReports(filtered);

}

function filterReports() {

    const status = document
        .getElementById("statusFilter")
        .value;

    if (status === "ALL") {

        currentPage = 1;
displayReports();

        return;

    }

    const filtered = allReports.filter(report =>

        report.status === status

    );

    currentPage = 1;
    displayReports(filtered);
}

async function approveReport(id) {

    if (!confirm("Approve this report?"))
        return;

    await fetch(API_URL + "/approve/" + id, {

        method: "PUT",

        headers: {

            "Authorization": "Bearer " + token

        }

    });

    loadReports();

}

async function rejectReport(id) {

    if (!confirm("Reject this report?"))
        return;

    await fetch(API_URL + "/reject/" + id, {

        method: "PUT",

        headers: {

            "Authorization": "Bearer " + token

        }

    });

    loadReports();

}

async function resolveReport(id) {

    if (!confirm("Resolve this report?"))
        return;

    await fetch(API_URL + "/resolve/" + id, {

        method: "PUT",

        headers: {

            "Authorization": "Bearer " + token

        }

    });

    loadReports();

}
function updatePagination(totalReports){

    const totalPages = Math.ceil(totalReports / reportsPerPage);

    document.getElementById("pageInfo").innerText =
        "Page " + currentPage + " of " + totalPages;

    document.getElementById("prevBtn").disabled =
        currentPage === 1;

    document.getElementById("nextBtn").disabled =
        currentPage === totalPages || totalPages === 0;

}

function nextPage(){

    if(currentPage * reportsPerPage < allReports.length){

        currentPage++;

        displayReports();

    }

}

function previousPage(){

    if(currentPage > 1){

        currentPage--;

        displayReports();

    }

}
function toggleTheme(){

    document.body.classList.toggle("dark");

    if(document.body.classList.contains("dark")){

        localStorage.setItem("theme","dark");

        document.getElementById("themeBtn").innerHTML="☀ Light Mode";

    }else{

        localStorage.setItem("theme","light");

        document.getElementById("themeBtn").innerHTML="🌙 Dark Mode";

    }

}

window.addEventListener("load",()=>{

    if(localStorage.getItem("theme")==="dark"){

        document.body.classList.add("dark");

        document.getElementById("themeBtn").innerHTML="☀ Light Mode";

    }

});

function logout() {

    localStorage.clear();

    window.location.href = "login.html";

}