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

// The API returns errors either as a JSON object with a `message` field
// (ErrorResponse) or as a raw text string (validation errors), so read the
// body once as text and try to parse it as JSON before falling back.
async function extractErrorMessage(response, fallback) {
	try {
		const text = await response.text();
		if (!text) {
			return fallback;
		}
		try {
			const parsed = JSON.parse(text);
			return parsed.message || fallback;
		} catch (_) {
			return text;
		}
	} catch (error) {
		return fallback;
	}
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
	// Returns { ok: true } on success, or { ok: false, message } on failure.
	login: async (username, password) => {
		try {
			const response = await fetch("/api/auth/signin", {
				method: "POST",
				headers: {
					"Content-Type": "application/json",
				},
				body: JSON.stringify({ username, password }),
			});

			if (!response.ok) {
				const message = await extractErrorMessage(
					response,
					"Invalid username or password."
				);
				return { ok: false, message };
			}

			const body = await response.json();
			setToken(body.data.accessToken);
			setRefreshToken(body.data.refreshToken);
			return { ok: true };
		} catch (error) {
			console.error("Error during login:", error);
			return { ok: false, message: "Login failed. Please try again." };
		}
	},
	// Returns { ok: true } on success, or { ok: false, message } on failure.
	register: async (signUpRequest) => {
		try {
			const response = await fetch("/api/auth/signup", {
				method: "POST",
				headers: {
					"Content-Type": "application/json",
				},
				body: JSON.stringify(signUpRequest),
			});

			if (!response.ok) {
				const message = await extractErrorMessage(
					response,
					"Could not create your account."
				);
				return { ok: false, message };
			}

			return { ok: true };
		} catch (error) {
			console.error("Error during registration:", error);
			return {
				ok: false,
				message: "Registration failed. Please try again.",
			};
		}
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
