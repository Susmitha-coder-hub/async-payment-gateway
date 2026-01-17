const express = require('express');
const crypto = require('crypto');

const app = express();
app.use(express.json());

app.post('/webhook', (req, res) => {
    const signature = req.headers['x-webhook-signature'];
    const payload = JSON.stringify(req.body);

    // Verify signature
    const expectedSignature = crypto
        .createHmac('sha256', 'whsec_test_abc123')
        .update(payload)
        .digest('hex');

    if (signature !== expectedSignature) {
        console.log('❌ Invalid signature');
        return res.status(401).send('Invalid signature');
    }

    console.log('✅ Webhook verified:', req.body.event);
    console.log('Data:', JSON.stringify(req.body.data, null, 2));

    res.status(200).send('OK');
});

const PORT = 4000;
app.listen(PORT, () => {
    console.log(`Test merchant webhook running on port ${PORT}`);
});
