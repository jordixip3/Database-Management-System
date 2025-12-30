// Authentication handling

document.addEventListener('DOMContentLoaded', function () {
    const loginForm = document.getElementById('loginForm');
    const errorMessage = document.getElementById('errorMessage');

    if (loginForm) {
        loginForm.addEventListener('submit', async function (e) {
            e.preventDefault();

            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;

            // Hide previous error
            errorMessage.style.display = 'none';

            // Disable submit button
            const submitBtn = loginForm.querySelector('button[type="submit"]');
            submitBtn.disabled = true;
            submitBtn.textContent = 'Signing in...';

            try {
                const response = await api.login(username, password);

                if (response.success) {
                    // Store user info
                    sessionStorage.setItem('user', JSON.stringify(response.user));

                    // Redirect to dashboard
                    window.location.href = 'dashboard.html';
                } else {
                    showError(response.message || 'Login failed');
                }
            } catch (error) {
                showError('An error occurred during login. Please try again.');
            } finally {
                submitBtn.disabled = false;
                submitBtn.textContent = 'Sign In';
            }
        });
    }

    function showError(message) {
        errorMessage.textContent = message;
        errorMessage.style.display = 'block';
    }
});

// Check authentication status
async function checkAuth() {
    try {
        const response = await api.getSession();

        if (!response.authenticated) {
            window.location.href = 'login.html';
            return null;
        }

        return response;
    } catch (error) {
        window.location.href = 'login.html';
        return null;
    }
}

// Logout functionality
async function logout() {
    try {
        await api.logout();
        sessionStorage.clear();
        window.location.href = 'login.html';
    } catch (error) {
        console.error('Logout error:', error);
        // Force logout even if API call fails
        sessionStorage.clear();
        window.location.href = 'login.html';
    }
}

// Setup logout button
document.addEventListener('DOMContentLoaded', function () {
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', function (e) {
            e.preventDefault();
            logout();
        });
    }
});
