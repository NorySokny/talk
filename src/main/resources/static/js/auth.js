// auth.js - Token management utilities

// Store token in localStorage
function setToken(token) {
    localStorage.setItem('jwtToken', token);
}

// Retrieve token from localStorage
function getToken() {
    return localStorage.getItem('jwtToken');
}

// Remove token (for logout)
function removeToken() {
    localStorage.removeItem('jwtToken');
}

// Check if user is authenticated
function isAuthenticated() {
    const token = getToken();
    return token !== null && token !== undefined;
}