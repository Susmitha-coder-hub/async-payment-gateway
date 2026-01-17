import React from 'react';
import { Routes, Route, Link } from 'react-router-dom';
import WebhookConfig from './components/WebhookConfig';
import WebhookLogs from './components/WebhookLogs';
import ApiDocs from './components/ApiDocs';
import PaymentsList from './components/PaymentsList';

const App = () => {
    return (
        <div className="dashboard-layout">
            <nav className="sidebar">
                <h1>Gateway</h1>
                <ul>
                    <li><Link to="/payments">Payments</Link></li>
                    <li><Link to="/webhooks">Webhooks</Link></li>
                    <li><Link to="/docs">API Documentation</Link></li>
                </ul>
            </nav>
            <main className="content">
                <Routes>
                    <Route path="/" element={<PaymentsList />} />
                    <Route path="/payments" element={<PaymentsList />} />
                    <Route path="/webhooks" element={<WebhookConfig />} />
                    <Route path="/docs" element={<ApiDocs />} />
                </Routes>
            </main>
        </div>
    );
};

export default App;
