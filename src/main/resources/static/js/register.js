"use strict";

document.querySelector("#year").textContent = new Date().getFullYear();

// Already signed in — nothing to register for.
if (isAuthenticated()) {
	window.location.replace("/chat.html");
}

const registerForm = document.querySelector("#registerForm");
const registerButton = document.querySelector("#registerButton");
const alertBox = document.querySelector("#alert");
const successAlert = document.querySelector("#successAlert");

const fields = {
	firstName: document.querySelector("#firstName"),
	lastName: document.querySelector("#lastName"),
	username: document.querySelector("#username"),
	email: document.querySelector("#email"),
	phone: document.querySelector("#phone"),
	password: document.querySelector("#password"),
	confirmPassword: document.querySelector("#confirmPassword"),
};

function showError(message) {
	successAlert.classList.add("hidden");
	alertBox.textContent = message;
	alertBox.classList.remove("hidden");
}

function showSuccess(message) {
	alertBox.classList.add("hidden");
	successAlert.textContent = message;
	successAlert.classList.remove("hidden");
}

function hideAlerts() {
	alertBox.classList.add("hidden");
	successAlert.classList.add("hidden");
}

function setLoading(isLoading) {
	registerButton.disabled = isLoading;
	registerButton
		.querySelector(".btn-label")
		.classList.toggle("hidden", isLoading);
	registerButton.querySelector(".spinner").classList.toggle("hidden", !isLoading);
}

document.querySelectorAll(".toggle-password").forEach((btn) => {
	btn.addEventListener("click", () => {
		const input = btn.closest(".input-wrap").querySelector("input");
		const isPassword = input.type === "password";
		input.type = isPassword ? "text" : "password";
		btn.setAttribute("aria-label", isPassword ? "Hide password" : "Show password");
	});
});

function validate() {
	if (!fields.firstName.value.trim()) {
		return "Please enter your first name.";
	}
	if (fields.username.value.trim().length < 3) {
		return "Username must be at least 3 characters.";
	}
	if (!fields.email.value.trim()) {
		return "Please enter your email.";
	}
	if (fields.password.value.length < 8) {
		return "Password must be at least 8 characters.";
	}
	if (fields.password.value !== fields.confirmPassword.value) {
		return "Passwords do not match.";
	}
	return null;
}

registerForm.addEventListener("submit", async (event) => {
	event.preventDefault();
	hideAlerts();

	const validationError = validate();
	if (validationError) {
		showError(validationError);
		return;
	}

	const signUpRequest = {
		firstName: fields.firstName.value.trim(),
		lastName: fields.lastName.value.trim() || null,
		username: fields.username.value.trim(),
		email: fields.email.value.trim(),
		phone: fields.phone.value.trim() || null,
		password: fields.password.value,
	};

	setLoading(true);
	const result = await auth.register(signUpRequest);
	setLoading(false);

	if (!result.ok) {
		showError(result.message);
		return;
	}

	showSuccess("Account created! Redirecting you to sign in...");
	registerForm.reset();
	setTimeout(() => {
		window.location.href = "/index.html";
	}, 1500);
});
