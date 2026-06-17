// let websocket = null;
// let isConnected = false;

// // Initialize WebSocket connection
// function connectWebSocket() {
//     const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
//     const host = window.location.host;
//     const wsUrl = `${protocol}//${host}/stock-updates`;
    
//     websocket = new WebSocket(wsUrl);
    
//     websocket.onopen = function(event) {
//         isConnected = true;
//         updateConnectionStatus('Connected to live updates', 'connected');
//         console.log('WebSocket connected');
//     };
    
//     // websocket.onmessage = function(event) {
//     //     const message = JSON.parse(event.data);
//     //     handleStockUpdate(message);
//     // };
    
//     websocket.onclose = function(event) {
//         isConnected = false;
//         updateConnectionStatus('Connection lost - Reconnecting...', 'disconnected');
//         console.log('WebSocket closed, attempting to reconnect...');
        
//         // Attempt to reconnect after 3 seconds
//         setTimeout(connectWebSocket, 3000);
//     };
    
//     websocket.onerror = function(event) {
//         console.error('WebSocket error:', event);
//     };
// }

// document.getElementById('simulatePurchaseBtn').addEventListener('click', () => {
//         simulatePurchase(cartItems);
// });

// function simulatePurchase(cartItems) {
//     if (!isConnected) {
//         alert('Not connected to live updates');
//         return;
//     }

//     fetch('/api/plants/simulatepurchase', {
//         method: 'POST',
//         headers: { 'Content-Type': 'application/json' },
//         body: JSON.stringify(cartItems)
//     })
//     .then(resp => resp.json())
//     .then(data => {
//         if (data.success) {
//             console.log('Purchase successful');
//         } else {
//             alert(data.message || 'Purchase failed');
//         }
//     })
//     .catch(err => {
//         console.error('Purchase error:', err);
//         alert('Purchase failed');
//     });
// }

// Load cart data when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadOrderSummary();
});

function loadOrderSummary() {
    fetch('/cart/summary')
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                displayOrderItems(data.cartItems);
                updateTotals(data.cartTotal, data.cartItemCount);
            } else {
                showNotification('Error loading cart data', 'error');
                setTimeout(() => {
                    window.location.href = '/cart';
                }, 2000);
            }
        })
        .catch(error => {
            console.error('Error loading cart:', error);
            showNotification('Error loading cart data', 'error');
        });
}

function displayOrderItems(cartItems) {
    const container = document.getElementById('orderItems');
    
    if (!cartItems || cartItems.length === 0) {
        container.innerHTML = '<p style="text-align: center; color: #666;">No items in cart</p>';
        return;
    }

    container.innerHTML = cartItems.map(item => `
        <div class="order-item">
            <div class="item-info">
                <div class="item-name">${item.plantName}</div>
                <div class="item-details">Qty: ${item.quantity} × Rs ${item.price}</div>
            </div>
            <div class="item-price">Rs ${item.subtotal}</div>
        </div>
    `).join('');
}

function updateTotals(cartTotal, itemCount) {
    const shipping = 50;
    const taxRate = 0.13;
    const tax = Math.round(cartTotal * taxRate);
    const finalTotal = cartTotal + shipping + tax;

    document.getElementById('subtotal').textContent = `Rs ${cartTotal}`;
    document.getElementById('tax').textContent = `Rs ${tax}`;
    document.getElementById('finalTotal').textContent = `Rs ${finalTotal}`;
}

// Handle form submission
document.getElementById('checkoutForm').addEventListener('submit', function(e) {
    e.preventDefault();
    
    if (!validateForm()) {
        return;
    }

    showLoading(true);
    
    const formData = new FormData(this);
    const orderData = Object.fromEntries(formData);
    
    // Add totals to order data
    const subtotal = parseInt(document.getElementById('subtotal').textContent.replace('Rs ', ''));
    const tax = parseInt(document.getElementById('tax').textContent.replace('Rs ', ''));
    const total = parseInt(document.getElementById('finalTotal').textContent.replace('Rs ', ''));
    
    orderData.subtotal = subtotal;
    orderData.tax = tax;
    orderData.shipping = 50;
    orderData.total = total;

    fetch('/checkout/place-order', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(orderData)
    })
    .then(response => response.json())
    .then(data => {
        showLoading(false);
        
        if (data.success) {
            showNotification('Order placed successfully!', 'success');
            setTimeout(() => {
                // check this out this might be wrong
                window.location.href = `checkout/order-confirmation/${data.orderId}`;
            }, 1500);
        } else {
            showNotification(data.message || 'Error placing order', 'error');
        }
    })
    .catch(error => {
        showLoading(false);
        console.error('Checkout error:', error);
        showNotification('Error placing order. Please try again.', 'error');
    });
});

function validateForm() {
    // const requiredFields = ['firstName', 'lastName', 'email', 'phone', 'address', 'city', 'postalCode', 'state'];
    const requiredFields = ['address', 'city', 'postalCode', 'state'];
    let isValid = true;

    requiredFields.forEach(fieldId => {
        const field = document.getElementById(fieldId);
        if (!field.value.trim()) {
            field.style.borderColor = '#e74c3c';
            isValid = false;
        } else {
            field.style.borderColor = '#e1e8ed';
        }
    });

    // Validate email format
    //We do not need to validate this
    // const email = document.getElementById('email').value;
    // const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    // if (!emailRegex.test(email)) {
    //     document.getElementById('email').style.borderColor = '#e74c3c';
    //     isValid = false;
    // }

    if (!isValid) {
        showNotification('Please fill in all required fields correctly', 'error');
    }

    return isValid;
}

function showLoading(show) {
    document.getElementById('loadingOverlay').style.display = show ? 'flex' : 'none';
}

function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        padding: 15px 20px;
        border-radius: 8px;
        color: white;
        font-weight: bold;
        z-index: 10000;
        background-color: ${type === 'error' ? '#e74c3c' : type === 'warning' ? '#f39c12' : '#27ae60'};
        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        transform: translateX(400px);
        transition: transform 0.3s ease;
    `;
    notification.textContent = message;
    
    document.body.appendChild(notification);
    
    // Animate in
    setTimeout(() => {
        notification.style.transform = 'translateX(0)';
    }, 100);
    
    // Auto remove after 4 seconds
    setTimeout(() => {
        notification.style.transform = 'translateX(400px)';
        setTimeout(() => {
            notification.remove();
        }, 300);
    }, 4000);
}

// Auto-format phone number
//We don't need to format the phone number
// document.getElementById('phone').addEventListener('input', function(e) {
//     let value = e.target.value.replace(/\D/g, '');
//     if (value.length > 10) {
//         value = value.substring(0, 10);
//     }
//     e.target.value = value;
// });

// Auto-format postal code
document.getElementById('postalCode').addEventListener('input', function(e) {
    let value = e.target.value.replace(/\D/g, '');
    if (value.length > 6) {
        value = value.substring(0, 6);
    }
    e.target.value = value;
});

// Initialize connection when page loads
// window.addEventListener('load', function() {
//     connectWebSocket();
// });