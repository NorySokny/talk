// auth.js - Token management utilities

// Store access token in localStorage
function setToken(token) {
	localStorage.setItem("accessToken", token);
}

// Retrieve access token from localStorage
function getToken() {
	return localStorage.getItem("accessToken");
}

// Remove access token (for logout)
function removeToken() {
	localStorage.removeItem("accessToken");
}

function setRefreshToken(token) {
	localStorage.setItem("refreshToken", token);
}

function getRefreshToken() {
	return localStorage.getItem("refreshToken");
}

function removeRefreshToken() {
	localStorage.removeItem("refreshToken");
}

// Check if user is authenticated
function isAuthenticated() {
	const token = getToken();
	return token !== null && token !== undefined;
}

// Exchange the stored refresh token for a new access/refresh token pair.
// Returns true on success, false (and clears storage) on failure.
async function refreshAccessToken() {
	const refreshToken = getRefreshToken();
	if (!refreshToken) {
		return false;
	}

	try {
		const response = await fetch("/api/auth/refresh", {
			method: "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify({ refreshToken }),
		});

		if (!response.ok) {
			removeToken();
			removeRefreshToken();
			return false;
		}

		const body = await response.json();
		setToken(body.data.accessToken);
		setRefreshToken(body.data.refreshToken);
		return true;
	} catch (error) {
		console.error("Error refreshing token:", error);
		removeToken();
		removeRefreshToken();
		return false;
	}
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

			const body = await response.json();

			if (!response.ok) {
				showError("Invalid credentials");
				return false;
			}

			setToken(body.data.accessToken);
			setRefreshToken(body.data.refreshToken);
		} catch (error) {
			showError("Login failed. Please try again.");
			return false;
		}
		return true;
	},
	logout: async () => {
		const refreshToken = getRefreshToken();
		try {
			if (refreshToken) {
				await fetch("/api/auth/logout", {
					method: "POST",
					headers: { "Content-Type": "application/json" },
					body: JSON.stringify({ refreshToken }),
				});
			}
		} catch (error) {
			console.error("Error during logout:", error);
		} finally {
			removeToken();
			removeRefreshToken();
		}
	},
	getProfile: async () => {
		const fetchMe = async () => {
			return fetch("/api/users/me", {
				method: "GET",
				headers: {
					"Content-Type": "application/json",
					Authorization: "Bearer " + getToken(),
				},
			});
		};

		try {
			let response = await fetchMe();

			if (response.status === 401) {
				const refreshed = await refreshAccessToken();
				if (!refreshed) {
					return false;
				}
				response = await fetchMe();
			}

			if (!response.ok) {
				removeToken();
				removeRefreshToken();
				return false;
			}
			const body = await response.json();
			return body.data;
		} catch (error) {
			console.error("Error fetching profile:", error);
			return false;
		}
	},
};
