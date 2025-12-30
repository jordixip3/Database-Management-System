// API Client for Database Management System

const API_BASE_URL = '/database-management-app/api';

class APIClient {
    constructor() {
        this.baseURL = API_BASE_URL;
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseURL}${endpoint}`;
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            credentials: 'same-origin',
            ...options
        };

        try {
            const response = await fetch(url, config);

            if (!response.ok && response.status === 401) {
                window.location.href = 'login.html';
                throw new Error('Unauthorized');
            }

            const data = await response.json();
            return data;
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    // Authentication
    async login(username, password) {
        return this.request('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });
    }

    async logout() {
        return this.request('/auth/logout', {
            method: 'POST'
        });
    }

    async getSession() {
        return this.request('/auth/session');
    }

    // Transactions
    async getTransactions() {
        return this.request('/transactions');
    }

    async getTransactionsByDateRange(startDate, endDate) {
        const start = startDate.toISOString();
        const end = endDate.toISOString();
        return this.request(`/transactions/range?start=${start}&end=${end}`);
    }

    async createTransaction(transaction) {
        return this.request('/transactions', {
            method: 'POST',
            body: JSON.stringify(transaction)
        });
    }

    async updateTransaction(id, transaction) {
        return this.request(`/transactions/${id}`, {
            method: 'PUT',
            body: JSON.stringify(transaction)
        });
    }

    async deleteTransaction(id) {
        return this.request(`/transactions/${id}`, {
            method: 'DELETE'
        });
    }
}

// Export singleton instance
const api = new APIClient();
