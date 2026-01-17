export function createModal(url, onClose) {
    const modalId = 'payment-gateway-modal';
    if (document.getElementById(modalId)) return;

    const modal = document.createElement('div');
    modal.id = modalId;
    modal.setAttribute('data-test-id', 'payment-modal');
    modal.className = 'pg-modal-container';

    modal.innerHTML = `
    <div class="pg-modal-overlay">
      <div class="pg-modal-content">
        <button data-test-id="close-modal-button" class="pg-close-button">&times;</button>
        <iframe 
          data-test-id="payment-iframe"
          src="${url}"
          style="width: 100%; height: 100%; border: none;"
        ></iframe>
      </div>
    </div>
  `;

    document.body.appendChild(modal);

    const closeButton = modal.querySelector('[data-test-id="close-modal-button"]');
    closeButton.addEventListener('click', onClose);

    return modal;
}

export function closeModal() {
    const modal = document.getElementById('payment-gateway-modal');
    if (modal) {
        document.body.removeChild(modal);
    }
}
