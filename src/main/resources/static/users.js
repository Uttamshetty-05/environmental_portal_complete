const API_URL = window.location.origin + "/api/users";

const token = localStorage.getItem("token");

if (!token) {
    window.location.href = "login.html";
}

let allUsers = [];

window.onload = function () {
    loadUsers();
};

async function loadUsers() {

    try {

        const response = await fetch(API_URL + "/admin/all", {

            method: "GET",

            headers: {
                "Authorization": "Bearer " + token
            }

        });

        if (!response.ok) {

            alert("Access Denied");

            return;

        }

        allUsers = await response.json();

        displayUsers(allUsers);

    } catch (error) {

        console.error(error);

        alert("Unable to load users.");

    }

}

function displayUsers(users) {

    const tbody = document.getElementById("userTableBody");

    tbody.innerHTML = "";

    if (users.length === 0) {

        tbody.innerHTML = `
            <tr>
                <td colspan="5">No Users Found</td>
            </tr>
        `;

        return;

    }

    users.forEach(user => {

        tbody.innerHTML += `

        <tr>

            <td>${user.id}</td>

            <td>${user.username}</td>

            <td>${user.email}</td>

            <td>${user.role}</td>

            <td>

                <button onclick="deleteUser(${user.id})">
                    Delete
                </button>

            </td>

        </tr>

        `;

    });

}

function searchUsers() {

    const keyword = document
        .getElementById("searchInput")
        .value
        .toLowerCase();

    const filtered = allUsers.filter(user =>

        user.username.toLowerCase().includes(keyword) ||

        user.email.toLowerCase().includes(keyword)

    );

    displayUsers(filtered);

}

async function deleteUser(id) {

    if (!confirm("Delete this user?")) {
        return;
    }

    try {

        const response = await fetch(API_URL + "/admin/delete/" + id, {

            method: "DELETE",

            headers: {
                "Authorization": "Bearer " + token
            }

        });

        const message = await response.text();

        if (response.ok) {

            alert(message);

            loadUsers();

        } else {

            alert(message);

        }

    } catch (error) {

        console.error(error);

        alert("Unable to delete user.");

    }

}