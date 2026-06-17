// Cart functionality
function incrementQuantity(plantId, maxStock) {
    const input = document.getElementById(`quantity-${plantId}`);
    const currentValue = parseInt(input.value);
    if (currentValue < maxStock) {
        input.value = currentValue + 1;
    }
}

function decrementQuantity(plantId) {
    const input = document.getElementById(`quantity-${plantId}`);
    const currentValue = parseInt(input.value);
    if (currentValue > 1) {
        input.value = currentValue - 1;
    }
}

function addToCart(plantId) {
    const quantityInput = document.getElementById(`quantity-${plantId}`);
    const quantity = parseInt(quantityInput.value);

    if (quantity < 1) {
        showNotification('Please select a valid quantity', 'warning');
        return;
    }

    // Disable button temporarily
    const button = document.querySelector(`.add-to-cart-btn`);
    const originalText = button.textContent;
    button.disabled = true;
    button.textContent = 'Adding...';

    fetch('/cart/add', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: `plantId=${plantId}&quantity=${quantity}`
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showNotification(data.message, 'success');
            updateCartCounter(data.cartItemCount);
            // Reset quantity to 1
            quantityInput.value = 1;
        } else {
            showNotification(data.message, 'error');
        }
    })
    .catch(error => {
        console.error('Add to cart error:', error);
        showNotification('Error adding to cart', 'error');
    })
    .finally(() => {
        // Re-enable button
        button.disabled = false;
        button.textContent = originalText;
    });
}

function updateCartCounter(count) {
    const cartCount = document.getElementById('cartCount');
    if (cartCount) {
        cartCount.textContent = count || 0;
    }
}

function showNotification(message, type = 'info') {
    const notifications = document.getElementById('notifications');
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.textContent = message;
    
    notifications.appendChild(notification);
    
    // Auto remove after 3 seconds
    setTimeout(() => {
        notification.remove();
    }, 3000);
}