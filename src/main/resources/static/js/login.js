"use strict";

document.querySelector("#year").textContent = new Date().getFullYear();

// Already signed in — go straight to the chat page.
if (isAuthenticated()) {
	window.location.replace("/chat.html");
}

const loginForm = document.querySelector("#loginForm");
const loginButton = document.querySelector("#loginButton");
const usernameInput = document.querySelector("#username");
const passwordInput = document.querySelector("#passwordInput");
const alertBox = document.querySelector("#alert");
const togglePasswordBtn = document.querySelector("#togglePassword");

function showError(message) {
	alertBox.textContent = message;
	alertBox.classList.remove("hidden");
}

function hideError() {
	alertBox.classList.add("hidden");
}

function setLoading(isLoading) {
	loginButton.disabled = isLoading;
	loginButton.querySelector(".btn-label").classList.toggle("hidden", isLoading);
	loginButton.querySelector(".spinner").classList.toggle("hidden", !isLoading);
}

togglePasswordBtn.addEventListener("click", () => {
	const isPassword = passwordInput.type === "password";
	passwordInput.type = isPassword ? "text" : "password";
	togglePasswordBtn.setAttribute(
		"aria-label",
		isPassword ? "Hide password" : "Show password"
	);
});

loginForm.addEventListener("submit", async (event) => {
	event.preventDefault();
	hideError();

	const username = usernameInput.value.trim();
	const password = passwordInput.value;

	if (!username) {
		showError("Please enter your username.");
		usernameInput.focus();
		return;
	}
	if (!password) {
		showError("Please enter your password.");
		passwordInput.focus();
		return;
	}

	setLoading(true);
	const result = await auth.login(username, password);
	setLoading(false);

	if (!result.ok) {
		showError(result.message);
		return;
	}

	window.location.href = "/chat.html";
});
