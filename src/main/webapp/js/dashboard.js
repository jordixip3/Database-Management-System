// Dashboard functionality with Chart.js

let transactionTrendChart, revenueDistributionChart, salesByCategoryChart, buyVsSellChart;
let currentPeriod = 'week';

document.addEventListener('DOMContentLoaded', async function () {
    // Check authentication
    const session = await checkAuth();
    if (!session) return;

    // Display user info
    const userInfo = document.getElementById('userInfo');
    if (userInfo) {
        userInfo.textContent = `${session.username} (${session.role})`;
    }

    // Setup event listeners
    setupEventListeners();

    // Load dashboard data
    await loadDashboardData();
});

function setupEventListeners() {
    const timePeriodSelect = document.getElementById('timePeriod');
    const refreshBtn = document.getElementById('refreshBtn');

    if (timePeriodSelect) {
        timePeriodSelect.addEventListener('change', async function () {
            currentPeriod = this.value;
            await loadDashboardData();
        });
    }

    if (refreshBtn) {
        refreshBtn.addEventListener('click', async function () {
            this.disabled = true;
            this.textContent = 'Refreshing...';
            await loadDashboardData();
            this.disabled = false;
            this.textContent = 'Refresh';
        });
    }
}

async function loadDashboardData() {
    try {
        // Get date range based on selected period
        const { startDate, endDate } = getDateRange(currentPeriod);

        // Fetch transactions
        let transactions;
        if (currentPeriod === 'all') {
            transactions = await api.getTransactions();
        } else {
            transactions = await api.getTransactionsByDateRange(startDate, endDate);
        }

        // Update statistics
        updateStatistics(transactions);

        // Update charts
        updateCharts(transactions);

        // Update recent transactions table
        updateTransactionsTable(transactions.slice(0, 10));

    } catch (error) {
        console.error('Error loading dashboard data:', error);
    }
}

function getDateRange(period) {
    const endDate = new Date();
    let startDate = new Date();

    switch (period) {
        case 'day':
            startDate.setHours(0, 0, 0, 0);
            break;
        case 'week':
            startDate.setDate(endDate.getDate() - 7);
            break;
        case 'month':
            startDate.setMonth(endDate.getMonth() - 1);
            break;
        case 'all':
            startDate = new Date('2020-01-01');
            break;
    }

    return { startDate, endDate };
}

function updateStatistics(transactions) {
    // Calculate total revenue
    const totalRevenue = transactions
        .filter(t => t.transactionType === 'SELL' && t.status === 'COMPLETED')
        .reduce((sum, t) => sum + t.totalAmount, 0);

    document.getElementById('totalRevenue').textContent = `$${totalRevenue.toLocaleString('en-US', { minimumFractionDigits: 2 })}`;

    // Count total transactions
    document.getElementById('totalTransactions').textContent = transactions.length;

    // These would be fetched from separate endpoints in a real app
    document.getElementById('totalProducts').textContent = '42';
    document.getElementById('totalProviders').textContent = '15';
}

function updateCharts(transactions) {
    updateTransactionTrendChart(transactions);
    updateRevenueDistributionChart(transactions);
    updateSalesByCategoryChart(transactions);
    updateBuyVsSellChart(transactions);
}

function updateTransactionTrendChart(transactions) {
    const ctx = document.getElementById('transactionTrendChart');
    if (!ctx) return;

    // Group transactions by date
    const dateGroups = {};
    transactions.forEach(t => {
        const date = new Date(t.transactionDate).toLocaleDateString();
        dateGroups[date] = (dateGroups[date] || 0) + t.totalAmount;
    });

    const labels = Object.keys(dateGroups).slice(-14); // Last 14 days
    const data = labels.map(label => dateGroups[label] || 0);

    if (transactionTrendChart) {
        transactionTrendChart.destroy();
    }

    transactionTrendChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Transaction Volume',
                data: data,
                borderColor: '#6366f1',
                backgroundColor: 'rgba(99, 102, 241, 0.1)',
                tension: 0.4,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    labels: { color: '#cbd5e1' }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { color: '#94a3b8' },
                    grid: { color: 'rgba(148, 163, 184, 0.1)' }
                },
                x: {
                    ticks: { color: '#94a3b8' },
                    grid: { color: 'rgba(148, 163, 184, 0.1)' }
                }
            }
        }
    });
}

function updateRevenueDistributionChart(transactions) {
    const ctx = document.getElementById('revenueDistributionChart');
    if (!ctx) return;

    const sellTransactions = transactions.filter(t => t.transactionType === 'SELL');
    const buyTransactions = transactions.filter(t => t.transactionType === 'BUY');

    const sellRevenue = sellTransactions.reduce((sum, t) => sum + t.totalAmount, 0);
    const buyExpense = buyTransactions.reduce((sum, t) => sum + t.totalAmount, 0);

    if (revenueDistributionChart) {
        revenueDistributionChart.destroy();
    }

    revenueDistributionChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Sales Revenue', 'Purchase Expenses'],
            datasets: [{
                data: [sellRevenue, buyExpense],
                backgroundColor: ['#10b981', '#ef4444'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: { color: '#cbd5e1', padding: 20 }
                }
            }
        }
    });
}

function updateSalesByCategoryChart(transactions) {
    const ctx = document.getElementById('salesByCategoryChart');
    if (!ctx) return;

    // Mock data - in real app, would aggregate by product category
    const categories = ['Electronics', 'Office Supplies', 'Furniture', 'Software'];
    const salesData = [45000, 32000, 28000, 19000];

    if (salesByCategoryChart) {
        salesByCategoryChart.destroy();
    }

    salesByCategoryChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: categories,
            datasets: [{
                label: 'Sales by Category',
                data: salesData,
                backgroundColor: [
                    'rgba(99, 102, 241, 0.8)',
                    'rgba(139, 92, 246, 0.8)',
                    'rgba(59, 130, 246, 0.8)',
                    'rgba(16, 185, 129, 0.8)'
                ],
                borderRadius: 8
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    display: false
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { color: '#94a3b8' },
                    grid: { color: 'rgba(148, 163, 184, 0.1)' }
                },
                x: {
                    ticks: { color: '#94a3b8' },
                    grid: { display: false }
                }
            }
        }
    });
}

function updateBuyVsSellChart(transactions) {
    const ctx = document.getElementById('buyVsSellChart');
    if (!ctx) return;

    const buyCount = transactions.filter(t => t.transactionType === 'BUY').length;
    const sellCount = transactions.filter(t => t.transactionType === 'SELL').length;

    if (buyVsSellChart) {
        buyVsSellChart.destroy();
    }

    buyVsSellChart = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: ['Buy Orders', 'Sell Orders'],
            datasets: [{
                data: [buyCount, sellCount],
                backgroundColor: ['#f59e0b', '#8b5cf6'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: { color: '#cbd5e1', padding: 20 }
                }
            }
        }
    });
}

function updateTransactionsTable(transactions) {
    const tbody = document.getElementById('transactionsBody');
    if (!tbody) return;

    if (transactions.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="loading">No transactions found</td></tr>';
        return;
    }

    tbody.innerHTML = transactions.map(t => `
        <tr>
            <td>${new Date(t.transactionDate).toLocaleString()}</td>
            <td><span class="badge badge-${t.transactionType.toLowerCase()}">${t.transactionType}</span></td>
            <td>${t.productName || 'N/A'}</td>
            <td>${t.quantity}</td>
            <td>$${t.totalAmount.toLocaleString('en-US', { minimumFractionDigits: 2 })}</td>
            <td><span class="badge badge-${t.status.toLowerCase()}">${t.status}</span></td>
        </tr>
    `).join('');
}
