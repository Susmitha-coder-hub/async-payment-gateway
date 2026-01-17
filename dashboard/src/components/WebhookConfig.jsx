import React, { useState, useEffect } from 'react';
import axios from 'axios';
import WebhookLogs from './WebhookLogs';

const WebhookConfig = () => {
    const [merchant, setMerchant] = useState(null);
    const [webhookUrl, setWebhookUrl] = useState('');
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState('');

    const headers = {
        'X-Api-Key': 'key_test_abc123',
        'X-Api-Secret': 'secret_test_xyz789'
    };

    useEffect(() => {
        fetchMerchant();
    }, []);

    const fetchMerchant = async () => {
        try {
            const res = await axios.get('http://localhost:8000/api/v1/merchant/me', { headers });
            setMerchant(res.data);
            setWebhookUrl(res.data.webhookUrl || '');
            setLoading(false);
        } catch (err) {
            console.error('Failed to fetch merchant', err);
        }
    };

    const saveConfig = async (e) => {
        e.preventDefault();
        try {
            await axios.post('http://localhost:8000/api/v1/merchant/webhook-config', { url: webhookUrl }, { headers });
            setMessage('Configuration saved successfully');
            fetchMerchant();
        } catch (err) {
            setMessage('Failed to save configuration');
        }
    };

    const regenerateSecret = async () => {
        try {
            await axios.post('http://localhost:8000/api/v1/merchant/regenerate-secret', {}, { headers });
            fetchMerchant();
        } catch (err) {
            console.error('Failed to regenerate secret', err);
        }
    };

    if (loading) return <div>Loading...</div>;

    return (
        <div data-test-id="webhook-config">
            <h2>Webhook Configuration</h2>

            <form data-test-id="webhook-config-form" onSubmit={saveConfig}>
                <div className="form-group">
                    <label>Webhook URL</label>
                    <input
                        data-test-id="webhook-url-input"
                        type="url"
                        value={webhookUrl}
                        onChange={(e) => setWebhookUrl(e.target.value)}
                        placeholder="https://yoursite.com/webhook"
                        required
                    />
                </div>

                <div className="secret-section">
                    <label>Webhook Secret</label>
                    <div className="secret-box">
                        <span data-test-id="webhook-secret">{merchant.webhookSecret || 'Not generated'}</span>
                        <button
                            type="button"
                            data-test-id="regenerate-secret-button"
                            onClick={regenerateSecret}
                        >
                            Regenerate
                        </button>
                    </div>
                </div>

                <div className="action-buttons">
                    <button data-test-id="save-webhook-button" type="submit" className="primary-button">
                        Save Configuration
                    </button>
                    <button data-test-id="test-webhook-button" type="button" className="secondary-button">
                        Send Test Webhook
                    </button>
                </div>
            </form>

            {message && <p className="status-message">{message}</p>}

            <h3>Webhook Logs</h3>
            <WebhookLogs />
        </div>
    );
};

export default WebhookConfig;
