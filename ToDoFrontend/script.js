// Shared script for login, register, and todos pages
const SERVER_URL = "http://localhost:8080";
//const token = localStorage.getItem("token");
function getToken() {
    return localStorage.getItem("token");
}
async function handleResponse(response) {
    const text = await response.text();   // read raw response
    const data = text ? JSON.parse(text) : {};  // parse only if not empty

    if (!response.ok) {
        throw new Error(data.message || text || "Request failed");
    }

    return data;
}

// Login page logic
function login() {
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    fetch(`${SERVER_URL}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password })
    })
    .then(handleResponse)
    .then(data => {
        localStorage.setItem("token", data.token);
        window.location.href = "todos.html";
    })
    .catch(error => alert(error.message));
}



// Register page logic
function register() {
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    fetch(`${SERVER_URL}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password })
    })
    .then(handleResponse)
    .then(() => {
        alert("Registration successful. Please login.");
        window.location.href = "login.html";
    })
    .catch(error => alert(error.message));
}


// Todos page logic
function createTodoCard(todo) {
    const card = document.createElement("div");
    card.className = "todo-card";
    const checkbox = document.createElement("Input");
    checkbox.type = "checkbox";
    checkbox.checked = todo.isCompleted;
    checkbox.addEventListener("change", function() {
        const updatedTodo ={...todo, isCompleted: checkbox.checked}
        updateTodoStatus(updatedTodo)
    });
    const span = document.createElement("span");
    span.textContent = todo.title;
    if(todo.isCompleted){
        span.style.textDecoration = "line-through";
        span.style.color = "#aaa";
    }

    const deleteBtn = document.createElement("button");
    deleteBtn.textContent = "x";
    deleteBtn.onclick = function(){deleteTodo(todo.id);}

    card.appendChild(checkbox);
    card.appendChild(span);
    card.appendChild(deleteBtn);
    return card;
}

function loadTodos() {
    const token = localStorage.getItem("token");

    if (!token) {
        alert("Please login again");
        window.location.href = "login.html";
        return;
    }

    fetch("http://localhost:8080/todo/findAll", {
        method: "GET",
        headers: {
            "Authorization": `Bearer ${getToken()}`
        }
    })
    .then(response => {
        if (!response.ok) {
            throw new Error("Failed to load todos");
        }
        return response.json();
    })
    .then(todos => {
        const todoList = document.getElementById("todo-list");
        todoList.innerHTML = "";

        if (!todos || todos.length === 0) {
            todoList.innerHTML = "<p>No todos yet</p>";
            return;
        }

        todos.forEach(todo => {
            todoList.appendChild(createTodoCard(todo));
        });
    })
    .catch(err => {
        console.error(err);
        document.getElementById("todo-list").innerHTML =
            "<p style='color:red'>Failed to load todos</p>";
    });
}



function addTodo() {
    const input = document.getElementById("new-Todo");
    const todoText = input.value.trim();
    if (!todoText) return;

    fetch(`${SERVER_URL}/todo/create`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${getToken()}`
        },
        body: JSON.stringify({
            title: todoText,
            description: "",        // ✅ REQUIRED
            isCompleted: false
        })
    })
    .then(response => {
        if (!response.ok) throw new Error("Failed to add todo");
        return response.text(); // ✅ safe
    })
    .then(() => {
        input.value = "";
        loadTodos();
    })
    .catch(err => alert(err.message));
}





function updateTodoStatus(todo) {
    fetch(`${SERVER_URL}/todo/update`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${getToken()}`
        },
        body: JSON.stringify(todo)
    })
    .then(response => {
        if (!response.ok) throw new Error("Update failed");
        loadTodos();
    })
    .catch(err => alert(err.message));
}



function deleteTodo(id) {
    fetch(`${SERVER_URL}/todo/${id}`, {
        method: "DELETE",
        headers: {
            "Authorization": `Bearer ${getToken()}`
        }
    })
    .then(response => {
        if (!response.ok) throw new Error("Delete failed");
        loadTodos(); // ✅ just reload
    })
    .catch(err => alert(err.message));
}


// Page-specific initializations
document.addEventListener("DOMContentLoaded", function () {
    if (document.getElementById("todo-list")) {
        loadTodos();
    }
});