function incrementQuantity(plantId) {
    const input = document.querySelector(`.quantity-input[data-plant-id='${plantId}']`);
    const currentValue = parseInt(input.value);
    input.value = currentValue + 1;
}

function decrementQuantity(plantId) {
    const input = document.querySelector(`.quantity-input[data-plant-id='${plantId}']`);
    const currentValue = parseInt(input.value);
    if (currentValue > 1) {
        input.value = currentValue - 1;
    }
}

// A single event listener for all update buttons.
document.addEventListener('click', function(e) {
    // Check if the clicked element is an update button
    if (e.target.classList.contains("update-btn")) {
        const plantId = e.target.dataset.plantId;

        // Find the quantity display element using its data-plant-id
        const quantitySpan = document.querySelector(`.quantity-input[data-plant-id='${plantId}']`);

        if (quantitySpan) {
            // Get the current quantity from the span's text content.
            // parseInt() converts the string to a number.

            //bullshit quantitySpan is an input and it doesn't have textcontent, it has value
            const newQuantity = parseInt(quantitySpan.value);
            console.log(newQuantity);
            // const newQuantity = currentQuantity + 1;

            // Now, you can call your update function with the correct values.
            updateQuantity(plantId, newQuantity);
        }
    }
});

function updateQuantity(plantId, newQuantity) {
    if (newQuantity < 1) {
        removeFromCart(plantId);
        return;
    } 

    fetch('/cart/update', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: `plantId=${plantId}&quantity=${newQuantity}`
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // Reload the page to update the cart display
            //this is not good or is very necessary as we are not calculating the number in js
            // window.location.reload();
            const itemCount = document.querySelector(`.summary-row #item-count`);
            itemCount.textContent = data.cartItemCount;
            const subTotal = document.querySelector(`.summary-row #sub-total`);
            subTotal.textContent = 'Rs ' + data.cartTotal;
            const total = document.querySelector(`.summary-total #total`);
            const finalTotal = data.cartTotal + 50;
            total.textContent = 'Rs ' + finalTotal;
            
        } else {
            showNotification('Error updating quantity', 'error');
        }
    })
    .catch(error => {
        console.error('Update quantity error:', error);
        showNotification('Error updating quantity', 'error');
    });
}

function removeFromCart(plantId) {
    if (confirm('Are you sure you want to remove this item from your cart?')) {
        fetch(`/cart/remove/${plantId}`, {
            method: 'POST'
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                showNotification(data.message, 'success');
                // Reload the page to update the cart display
                //We do not have to reload
                // setTimeout(() => {
                    window.location.reload();
                // }, 1000);

                //I don't know for some reason it is not working
                // const removeCart = document.querySelector(`.cart-item #cart-item-${plantId}`);
                // if(removeCart) {
                //     removeCart.remove();
                // }

            } else {
                showNotification('Error removing item', 'error');
            }
        })
        .catch(error => {
            console.error('Remove item error:', error);
            showNotification('Error removing item', 'error');
        });
    }
}

function clearCart() {
    if (confirm('Are you sure you want to clear your entire cart?')) {
        fetch('/cart/clear', {
            method: 'POST'
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                showNotification(data.message, 'success');
                setTimeout(() => {
                    window.location.reload();
                }, 1000);
            } else {
                showNotification('Error clearing cart', 'error');
            }
        })
        .catch(error => {
            console.error('Clear cart error:', error);
            showNotification('Error clearing cart', 'error');
        });
    }
}

function proceedToCheckout() {
    // You can implement checkout functionality here
    // showNotification('Checkout functionality coming soon!', 'warning');
    window.location.href = '/checkout';
}

function showNotification(message, type = 'info') {
    // Create notification element
    const notification = document.createElement('div');
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        padding: 15px 20px;
        border-radius: 4px;
        color: white;
        font-weight: bold;
        z-index: 1000;
        background-color: ${type === 'error' ? '#dc3545' : type === 'warning' ? '#ffc107' : '#28a745'};
        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
    `;
    notification.textContent = message;
    
    document.body.appendChild(notification);
    
    // Auto remove after 3 seconds
    setTimeout(() => {
        notification.remove();
    }, 3000);
}