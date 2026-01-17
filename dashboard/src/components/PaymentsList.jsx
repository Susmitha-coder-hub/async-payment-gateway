import React, { useState, useEffect } from 'react';
import axios from 'axios';

const PaymentsList = () => {
    const [payments, setPayments] = useState([]);
    const [loading, setLoading] = useState(true);

    const headers = {
        'X-Api-Key': 'key_test_abc123',
        'X-Api-Secret': 'secret_test_xyz789'
    };

    useEffect(() => {
        fetchPayments();
        const interval = setInterval(fetchPayments, 5000);
        return () => clearInterval(interval);
    }, []);

    const fetchPayments = async () => {
        try {
            const res = await axios.get('http://localhost:8000/api/v1/payments', { headers });
            setPayments(res.data);
            setLoading(false);
        } catch (err) {
            console.error('Failed to fetch payments', err);
        }
    };

    const getStatusClass = (status) => {
        switch (status) {
            case 'success': return 'status-success';
            case 'failed': return 'status-failed';
            default: return 'status-pending';
        }
    };

    if (loading) return <div>Loading payments...</div>;

    return (
        <div data-test-id="payments-list">
            <h2>Payment Records</h2>
            <div className="table-container">
                <table className="data-table">
                    <thead>
                        <tr>
                            <th>Payment ID</th>
                            <th>Order ID</th>
                            <th>Amount</th>
                            <th>Method</th>
                            <th>Status</th>
                            <th>Captured</th>
                            <th>Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        {payments.length === 0 ? (
                            <tr>
                                <td colSpan="7" style={{ textAlign: 'center' }}>No payments found</td>
                            </tr>
                        ) : (
                            payments.map(payment => (
                                <tr key={payment.id} data-test-id={`payment-row-${payment.id}`}>
                                    <td>{payment.id}</td>
                                    <td>{payment.orderId}</td>
                                    <td>{payment.currency} {payment.amount / 100}</td>
                                    <td>{payment.method.toUpperCase()}</td>
                                    <td>
                                        <span className={`status-badge ${getStatusClass(payment.status)}`}>
                                            {payment.status}
                                        </span>
                                    </td>
                                    <td>{payment.captured ? '✅' : '❌'}</td>
                                    <td>{new Date(payment.createdAt).toLocaleString()}</td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default PaymentsList;
