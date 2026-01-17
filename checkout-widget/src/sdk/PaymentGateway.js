import './styles.css';
import { createModal, closeModal } from './modal';

class PaymentGateway {
    constructor(options) {
        this.key = options.key;
        this.orderId = options.orderId;
        this.onSuccess = options.onSuccess || (() => { });
        this.onFailure = options.onFailure || (() => { });
        this.onClose = options.onClose || (() => { });

        if (!this.key || !this.orderId) {
            throw new Error('API Key and Order ID are required');
        }

        this.handleMessage = this.handleMessage.bind(this);
    }

    open() {
        const checkoutUrl = `http://localhost:3001/checkout?order_id=${this.orderId}&key=${this.key}&embedded=true`;
        createModal(checkoutUrl, () => {
            this.close();
        });

        window.addEventListener('message', this.handleMessage);
    }

    close() {
        closeModal();
        window.removeEventListener('message', this.handleMessage);
        this.onClose();
    }

    handleMessage(event) {
        const { type, data } = event.data;
        if (type === 'payment_success') {
            this.onSuccess(data);
            this.close();
        } else if (type === 'payment_failed') {
            this.onFailure(data);
        } else if (type === 'close_modal') {
            this.close();
        }
    }
}

export default PaymentGateway;
