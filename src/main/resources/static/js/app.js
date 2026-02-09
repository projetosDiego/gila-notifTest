const API_BASE_URL = '/api';

document.getElementById('notificationForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const category = document.getElementById('category').value;
    const message = document.getElementById('message').value;
    const statusDiv = document.getElementById('statusMessage');

    statusDiv.textContent = 'Sending...';
    statusDiv.className = '';

    try {
        const response = await fetch(`${API_BASE_URL}/messages`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ category, message })
        });

        if (response.ok) {
            statusDiv.textContent = 'Notification sent successfully!';
            statusDiv.className = 'success';
            document.getElementById('message').value = ''; // Clear textarea
            fetchLogs(); // Refresh logs
        } else {
            const errorData = await response.json();
            let msg = 'Failed to send notification.';
            if (typeof errorData === 'object') {
                msg = JSON.stringify(errorData);
            } else {
                msg = errorData || msg;
            }
            statusDiv.textContent = msg;
            statusDiv.className = 'error';
        }
    } catch (error) {
        statusDiv.textContent = 'Error connecting to server.';
        statusDiv.className = 'error';
        console.error('Error:', error);
    }
});


document.getElementById('refreshLogs').addEventListener('click', function () {
    console.log('Refresh button clicked');
    fetchLogs();
});

async function fetchLogs() {
    console.log('Fetching logs...');
    try {
        const response = await fetch(`${API_BASE_URL}/logs`);
        console.log('Response status:', response.status);
        if (response.ok) {
            const logs = await response.json();
            console.log('Logs received:', logs);
            renderLogs(logs);
        } else {
            console.error('Failed to fetch logs');
            alert('Failed to fetch logs: ' + response.status);
        }
    } catch (error) {
        console.error('Error fetching logs:', error);
        alert('Error fetching logs: ' + error.message);
    }
}

function renderLogs(logs) {
    const tbody = document.querySelector('#logsTable tbody');
    tbody.innerHTML = '';

    logs.forEach(log => {
        const tr = document.createElement('tr');
        // Parse the ISO string returned by backend
        let dateStr = log.timestamp;
        let dateObj = new Date(dateStr);
        // Fallback or specific formatting if needed
        const date = isNaN(dateObj.getTime()) ? dateStr : dateObj.toLocaleString();
        const statusClass = log.success ? 'status-success' : 'status-failure';
        const statusText = log.success ? 'SUCCESS' : 'FAILURE';

        tr.innerHTML = `
            <td>${log.id}</td>
            <td>${date}</td>
            <td>${log.category}</td>
            <td>${log.userName} (${log.userEmail})</td>
            <td>${log.channelUsed}</td>
            <td class="${statusClass}">${statusText}</td>
            <td>${log.message}</td>
        `;
        tbody.appendChild(tr);
    });
}

// Initial load
fetchLogs();
