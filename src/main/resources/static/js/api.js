// api.js - API call utilities

function makeAuthenticatedRequest(url, options = {}) {
    const token = getToken();
    
    if (!token) {
        // Redirect to login if no token
        window.location.href = '/login.html';
        return Promise.reject('No authentication token');
    }
    
    // Set up default headers
    const defaultHeaders = {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
    };
    
    // Merge headers
    options.headers = {...defaultHeaders, ...options.headers};
    
    // Make the request
    return fetch(url, options)
        .then(response => {
            if (response.status === 401) {
                // Token is invalid, redirect to login
                removeToken();
                window.location.href = '/login.html';
            }
            return response;
        });
}