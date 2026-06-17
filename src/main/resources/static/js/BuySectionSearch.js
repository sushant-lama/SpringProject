let currentSearchQuery = '';
let isSearchActive = false;

// Handle Enter key press in search input
function handleSearchKeyPress(event) {
    if (event.key === 'Enter') {
        performSearch();
    }
}

// Perform AJAX search
function performSearch() {
    const searchInput = document.getElementById('searchInput');
    const query = searchInput.value.trim();
    
    if (!query) {
        showNotification('Please enter a search term', 'warning');
        return;
    }

    currentSearchQuery = query;
    isSearchActive = true;
    
    // Show loading state
    showLoadingState();
    
    // Show clear button
    document.getElementById('clearBtn').style.display = 'inline-block';
    
    // Make AJAX request to your Spring backend
    fetch(`/api/plants/search?query=${encodeURIComponent(query)}`, {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        }
    })
    .then(response => {
        if (!response.ok) {
            // console.log("opps, error")
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        return response.json();
    })
    .then(data => {
        displaySearchResults(data, query);
    })
    .catch(error => {
        console.error('Search error:', error);
        showNotification('Search failed. Please try again.', 'error');
        hideLoadingState();
    });
}

// Clear search and restore original plant list
function clearSearch() {
    currentSearchQuery = '';
    isSearchActive = false;
    
    document.getElementById('searchInput').value = '';
    document.getElementById('clearBtn').style.display = 'none';
    document.getElementById('searchInfo').style.display = 'none';
    
    // Show loading state
    showLoadingState();
    
    // Fetch original plant list
    fetch(window.location.pathname, {
        method: 'GET',
        headers: {
            'Accept': 'application/json'
        }
    })
    .then(response => {
        if (!response.ok) {
            // If JSON endpoint doesn't exist, reload the page
            window.location.reload();
            return;
        }
        return response.json();
    })
    .then(data => {
        if (data) {
            displaySearchResults(data, null);
        } else {
            // Fallback: reload the page
            window.location.reload();
        }
    })
    .catch(error => {
        console.error('Clear search error:', error);
        // Fallback: reload the page
        window.location.reload();
    });
}

// Display search results
function displaySearchResults(plants, searchQuery) {
    const plantList = document.getElementById('plantList');
    const searchInfo = document.getElementById('searchInfo');
    
    if (!plants || plants.length === 0) {
        plantList.innerHTML = `
            <div class="no-results">
                <h3>No plants found</h3>
                <p>${searchQuery ? `No results for "${searchQuery}"` : 'No plants available'}</p>
            </div>
        `;
    } else {
        plantList.innerHTML = plants.map(plant => createPlantHTML(plant)).join('');
    }
    
    // Update search info
    if (searchQuery) {
        searchInfo.style.display = 'block';
        searchInfo.innerHTML = `Found ${plants.length} plant${plants.length !== 1 ? 's' : ''} for "${searchQuery}"`;
    } else {
        searchInfo.style.display = 'none';
    }
    
    hideLoadingState();
}

// Create HTML for a single plant
function createPlantHTML(plant) {
    const stockClass = plant.stock === 0 ? 'out-of-stock' : (plant.stock <= 5 ? 'low-stock' : 'in-stock');
    const buyButton = plant.stock > 0 ? 
        `<button onclick="simulatePurchase(${plant.id}, '${plant.name}')">Buy</button>` : 
        `<button disabled>Out of Stock</button>`;
    
    return `
        <div class="plant-item" data-plant-id="${plant.id}">
            <div>
                <h3>${escapeHtml(plant.name)}</h3>
                <p id="p-price">Rs ${plant.price}</p>
                <p id="p-desc">${escapeHtml(plant.description)}</p>
                <div id="p-image">
                    <img src="${plant.image}" alt="Plant Image" style="height: 100px; width:auto;"/>
                </div>
            </div>
            <div>
                <span id="stock-${plant.id}" class="stock-info ${stockClass}">
                    Stock: ${plant.stock}
                </span>
                ${buyButton}
                <a href="/customer/view/${plant.id}">
                    <button type="button">View</button>
                </a>
            </div>
        </div>
    `;
}

// Show loading state
function showLoadingState() {
    document.getElementById('plantList').innerHTML = `
        <div class="loading">
            <h3>🔍 Searching...</h3>
            <p>Please wait while we find your plants</p>
        </div>
    `;
}

function hideLoadingState() {

}

// Utility function to escape HTML
function escapeHtml(text) {
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, function(m) { return map[m]; });
}

// Show notifications
function showNotification(message, type = 'info') {
    const notifications = document.getElementById('notifications');
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.style.cssText = `
        padding: 10px 15px;
        margin: 5px 0;
        border-radius: 4px;
        color: white;
        background-color: ${type === 'error' ? '#f44336' : type === 'warning' ? '#ff9800' : '#4CAF50'};
        box-shadow: 0 2px 4px rgba(0,0,0,0.2);
    `;
    notification.textContent = message;
    
    notifications.appendChild(notification);
    
    // Auto remove after 3 seconds
    setTimeout(() => {
        notification.remove();
    }, 3000);
}