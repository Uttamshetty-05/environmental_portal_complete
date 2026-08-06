const API_URL = "http://localhost:8080/api/users/admin";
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

        const response = await fetch(API_URL + "/all", {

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

    } catch (e) {

        console.error(e);

        alert("Unable to load users.");

    }

}

function displayUsers(users) {

    const tbody = document.getElementById("userTableBody");

    tbody.innerHTML = "";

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

    if (!confirm("Delete this user?"))
        return;

    const response = await fetch(API_URL + "/delete/" + id, {

        method: "DELETE",

        headers: {
            "Authorization": "Bearer " + token
        }

    });

    if (response.ok) {

        alert("User Deleted Successfully");

        loadUsers();

    } else {

        alert("Delete Failed");

    }

}