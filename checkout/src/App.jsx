import React, { useState, useEffect } from 'react';
import axios from 'axios';

const App = () => {
    const [method, setMethod] = useState('upi');
    const [vpa, setVpa] = useState('');
    const [card, setCard] = useState({ number: '', expiry: '', cvv: '' });
    const [status, setStatus] = useState('idle'); // idle, processing, success, failed
    const [paymentId, setPaymentId] = useState(null);
    const [error, setError] = useState(null);

    const queryParams = new URLSearchParams(window.location.search);
    const orderId = queryParams.get('order_id');
    const apiKey = queryParams.get('key');

    const sendMessageToParent = (type, data) => {
        if (window.parent) {
            window.parent.postMessage({ type, data }, '*');
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setStatus('processing');
        setError(null);

        try {
            const payload = {
                order_id: orderId,
                method: method,
                amount: 50000, // In a real app, fetch this based on orderId
                currency: 'INR'
            };

            if (method === 'upi') {
                payload.vpa = vpa;
            } else {
                payload.card_number = card.number;
                payload.expiry_month = parseInt(card.expiry.split('/')[0]);
                payload.expiry_year = parseInt(card.expiry.split('/')[1]);
                payload.cvv = card.cvv;
            }

            const response = await axios.post('http://localhost:8000/api/v1/payments', payload, {
                headers: {
                    'X-Api-Key': apiKey,
                    'X-Api-Secret': 'secret_test_xyz789', // In real SDK, merchant would provide this or we use a public key
                    'Content-Type': 'application/json'
                }
            });

            setPaymentId(response.data.id);
        } catch (err) {
            setStatus('failed');
            setError(err.response?.data?.error?.description || 'Payment creation failed');
        }
    };

    useEffect(() => {
        let interval;
        if (paymentId && status === 'processing') {
            interval = setInterval(async () => {
                try {
                    const res = await axios.get(`http://localhost:8000/api/public/v1/payments/${paymentId}/status`);
                    if (res.data.status === 'success') {
                        setStatus('success');
                        clearInterval(interval);
                        sendMessageToParent('payment_success', { paymentId: paymentId });
                    } else if (res.data.status === 'failed') {
                        setStatus('failed');
                        setError(res.data.error_description);
                        clearInterval(interval);
                        sendMessageToParent('payment_failed', { error: res.data.error_description });
                    }
                } catch (err) {
                    console.error('Polling failed', err);
                }
            }, 2000);
        }
        return () => clearInterval(interval);
    }, [paymentId, status]);

    if (status === 'success') {
        return (
            <div className="status-container" data-test-id="payment-success">
                <h2>Payment Successful!</h2>
                <p>Transaction ID: {paymentId}</p>
                <button onClick={() => window.location.reload()}>Back to Store</button>
            </div>
        );
    }

    if (status === 'failed') {
        return (
            <div className="status-container" data-test-id="payment-failure">
                <h2 style={{ color: '#ff4d4f' }}>Payment Failed</h2>
                <p>{error || 'Something went wrong during the transaction.'}</p>
                <button
                    onClick={() => {
                        setStatus('idle');
                        setPaymentId(null);
                        setError(null);
                    }}
                    className="pay-button"
                >
                    Try Another Method
                </button>
            </div>
        );
    }

    return (
        <div className="checkout-container">
            <h2>Complete Payment</h2>
            {status === 'processing' ? (
                <div data-test-id="processing-state">
                    <p>Processing your payment...</p>
                </div>
            ) : (
                <form onSubmit={handleSubmit}>
                    <div className="method-selector">
                        <button
                            type="button"
                            className={method === 'upi' ? 'active' : ''}
                            onClick={() => setMethod('upi')}
                        >UPI</button>
                        <button
                            type="button"
                            className={method === 'card' ? 'active' : ''}
                            onClick={() => setMethod('card')}
                        >Card</button>
                    </div>

                    {method === 'upi' ? (
                        <div className="form-group">
                            <label>UPI ID (VPA)</label>
                            <input
                                type="text"
                                value={vpa}
                                onChange={(e) => setVpa(e.target.value)}
                                placeholder="user@bank"
                                required
                                data-test-id="upi-vpa-input"
                            />
                        </div>
                    ) : (
                        <div className="form-group">
                            <label>Card Details</label>
                            <input
                                type="text"
                                value={card.number}
                                onChange={(e) => setCard({ ...card, number: e.target.value })}
                                placeholder="Card Number"
                                required
                                data-test-id="card-number-input"
                            />
                            <div style={{ display: 'flex', gap: '10px' }}>
                                <input
                                    type="text"
                                    value={card.expiry}
                                    onChange={(e) => setCard({ ...card, expiry: e.target.value })}
                                    placeholder="MM/YY"
                                    required
                                    data-test-id="card-expiry-input"
                                />
                                <input
                                    type="text"
                                    value={card.cvv}
                                    onChange={(e) => setCard({ ...card, cvv: e.target.value })}
                                    placeholder="CVV"
                                    required
                                    data-test-id="card-cvv-input"
                                />
                            </div>
                        </div>
                    )}

                    {error && <p className="error-text">{error}</p>}

                    <button type="submit" className="pay-button" data-test-id="submit-payment-button">
                        Pay Now
                    </button>
                </form>
            )}
        </div>
    );
};

export default App;
