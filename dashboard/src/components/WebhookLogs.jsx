import React, { useState, useEffect } from 'react';
import axios from 'axios';

const WebhookLogs = () => {
    const [logs, setLogs] = useState([]);
    const [loading, setLoading] = useState(true);

    const headers = {
        'X-Api-Key': 'key_test_abc123',
        'X-Api-Secret': 'secret_test_xyz789'
    };

    useEffect(() => {
        fetchLogs();
        const interval = setInterval(fetchLogs, 5000); // Auto refresh
        return () => clearInterval(interval);
    }, []);

    const fetchLogs = async () => {
        try {
            const res = await axios.get('http://localhost:8000/api/v1/webhooks?limit=10&offset=0', { headers });
            setLogs(res.data.data);
            setLoading(false);
        } catch (err) {
            console.error('Failed to fetch logs', err);
        }
    };

    const retryWebhook = async (id) => {
        try {
            await axios.post(`http://localhost:8000/api/v1/webhooks/${id}/retry`, {}, { headers });
            fetchLogs();
        } catch (err) {
            console.error('Retry failed', err);
        }
    };

    if (loading) return <div>Loading logs...</div>;

    return (
        <table data-test-id="webhook-logs-table" className="logs-table">
            <thead>
                <tr>
                    <th>Event</th>
                    <th>Status</th>
                    <th>Attempts</th>
                    <th>Last Attempt</th>
                    <th>Response Code</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                {logs.map((log) => (
                    <tr key={log.id} data-test-id="webhook-log-item" data-webhook-id={log.id}>
                        <td data-test-id="webhook-event">{log.event}</td>
                        <td data-test-id="webhook-status" className={`status-${log.status}`}>
                            {log.status}
                        </td>
                        <td data-test-id="webhook-attempts">{log.attempts}</td>
                        <td data-test-id="webhook-last-attempt">
                            {log.lastAttemptAt ? new Date(log.lastAttemptAt).toLocaleString() : '-'}
                        </td>
                        <td data-test-id="webhook-response-code">{log.responseCode || '-'}</td>
                        <td>
                            <button
                                data-test-id="retry-webhook-button"
                                data-webhook-id={log.id}
                                onClick={() => retryWebhook(log.id)}
                                disabled={log.status === 'success'}
                            >
                                Retry
                            </button>
                        </td>
                    </tr>
                ))}
                {logs.length === 0 && (
                    <tr>
                        <td colSpan="6" style={{ textAlign: 'center' }}>No webhook logs found</td>
                    </tr>
                )}
            </tbody>
        </table>
    );
};

export default WebhookLogs;
