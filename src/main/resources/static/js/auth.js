// auth.js - Token management utilities

// Store token in localStorage
function setToken(token) {
	localStorage.setItem("token", token);
}

// Retrieve token from localStorage
function getToken() {
	return localStorage.getItem("token");
}

// Remove token (for logout)
function removeToken() {
	localStorage.removeItem("token");
}

// Check if user is authenticated
function isAuthenticated() {
	const token = getToken();
	return token !== null && token !== undefined;
}

const auth = {
	login: async (username, password) => {
		try {
			const response = await fetch("/api/auth/signin", {
				method: "POST",
				headers: {
					"Content-Type": "application/json",
				},
				body: JSON.stringify({ username, password }), // shorthand
			});

			const data = await response.json();
			console.log(data);

			if (!response.ok) {
				// Handle different error cases
				if (response.status === 401) {
					showError("Invalid credentials");
				} else if (response.status === 400) {
					showError("Invalid credentials");
				} else {
					showError("Invalid credentials");
				}
				return false;
			}

			const token = data.accessToken;

			setToken(token);
			localStorage.setItem("profile", token);
		} catch (error) {
			showError("Login failed. Please try again.");
			return false;
		}
		return true;
	},
	getProfile: async () => {
		try {
			const token = getToken();
			const response = await fetch("/api/users/me", {
				method: "GET",
				headers: {
					"Content-Type": "application/json",
					Authorization: "Bearer " + token,
				},
			});

			console.log("status:", response.status);
			const data = await response.json();
			if (!response.ok) {
				removeToken();
				return false;
			}

			console.log("data:", data);
			return data;
		} catch (error) {
			console.error("Error fetching profile:", error);
			return false;
		}
	},
};
