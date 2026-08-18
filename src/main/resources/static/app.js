const API_BASE_URL = '/api';

const bookGrid = document.getElementById('bookGrid');
const loadingSpinner = document.getElementById('loadingSpinner');
const loginBtn = document.getElementById('loginBtn');
const logoutBtn = document.getElementById('logoutBtn');
const cartBtn = document.getElementById('cartBtn');
const myOrdersLink = document.getElementById('myOrdersLink');
const loginForm = document.getElementById('loginForm');
const loginError = document.getElementById('loginError');

document.addEventListener('DOMContentLoaded', () => {
    checkAuthState();
    loadBooks();
});

function checkAuthState() {
    const token = localStorage.getItem('jwt_token');
    const role = localStorage.getItem('user_role');
    
    if (token) {
        loginBtn.style.display = 'none';
        logoutBtn.style.display = 'block';
        cartBtn.style.display = 'block';
        myOrdersLink.style.display = 'block';
        // Display admin add button only if authorized
        if (document.getElementById('adminMenu')) {
            document.getElementById('adminMenu').style.display = (role === 'ADMIN') ? 'block' : 'none';
        }
    } else {
        loginBtn.style.display = 'block';
        logoutBtn.style.display = 'none';
        cartBtn.style.display = 'none';
        myOrdersLink.style.display = 'none';
        if (document.getElementById('adminMenu')) {
            document.getElementById('adminMenu').style.display = 'none';
        }
    }
}

// Authentication Logic
loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        if (response.ok) {
            const data = await response.json();
            localStorage.setItem('jwt_token', data.token);
            localStorage.setItem('user_role', data.role);
            
            const modal = bootstrap.Modal.getInstance(document.getElementById('loginModal'));
            modal.hide();
            checkAuthState();
            loginForm.reset();
            loginError.innerText = '';
        } else {
            loginError.innerText = 'Invalid credentials. Please try again.';
        }
    } catch (error) {
        loginError.innerText = 'Server connection error.';
    }
});

function logout() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_role');
    checkAuthState();
}

// Fetch Books & Handle Search Query
async function loadBooks(searchQuery = '') {
    try {
        const url = searchQuery ? `${API_BASE_URL}/books?search=${encodeURIComponent(searchQuery)}` : `${API_BASE_URL}/books`;
        const response = await fetch(url);
        const data = await response.json();
        
        loadingSpinner.style.display = 'none';
        bookGrid.innerHTML = ''; 
        
        const books = data.content || data; 

        if (books.length === 0) {
            bookGrid.innerHTML = '<div class="col-12 text-center text-muted py-5"><p>No volumes found matching your request.</p></div>';
            return;
        }

        books.forEach(book => {
            const placeholderImg = book.imageUrl || 'https://via.placeholder.com/300x450/222222/d4af37?text=No+Cover';
            
            const card = `
                <div class="col-md-4 col-lg-3">
                    <div class="card book-card h-100">
                        <img src="${placeholderImg}" class="card-img-top book-cover mb-3" alt="${book.title}">
                        <div class="card-body p-0 text-center flex-grow-1 d-flex flex-column">
                            <h5 class="card-title mb-1">${book.title}</h5>
                            <p class="card-text text-muted fst-italic small mb-3">${book.author}</p>
                            <div class="mt-auto">
                                <p class="text-gold fs-5 mb-2">₹${book.price}</p>
                                <button class="btn btn-outline-light btn-sm w-100 rounded-0 text-uppercase tracking-wide" onclick="viewBook(${book.id})">Examine Volume</button>
                            </div>
                        </div>
                    </div>
                </div>
            `;
            bookGrid.innerHTML += card;
        });
    } catch (error) {
        loadingSpinner.style.display = 'none';
        bookGrid.innerHTML = '<p class="text-danger text-center">Failed to load catalogue from archives.</p>';
    }
}

// Live Search Listener
document.getElementById('searchInput').addEventListener('input', (e) => {
    loadBooks(e.target.value);
});

// Admin Add Book Logic
document.getElementById('addBookForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const token = localStorage.getItem('jwt_token');
    const errorDiv = document.getElementById('addBookError');
    
    const newBook = {
        title: document.getElementById('bookTitle').value,
        author: document.getElementById('bookAuthor').value,
        price: parseFloat(document.getElementById('bookPrice').value),
        stock: parseInt(document.getElementById('bookStock').value),
        imageUrl: document.getElementById('bookImage').value,
        categoryId: parseInt(document.getElementById('bookCategory').value)
    };

    try {
        const response = await fetch(`${API_BASE_URL}/books`, {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(newBook)
        });

        if (response.ok) {
            const modal = bootstrap.Modal.getInstance(document.getElementById('addBookModal'));
            modal.hide();
            document.getElementById('addBookForm').reset();
            errorDiv.innerText = '';
            loadBooks();
        } else {
            const errData = await response.json();
            errorDiv.innerText = errData.message || 'Operation failed. Verify Category ID exists.';
        }
    } catch (error) {
        errorDiv.innerText = 'Server error during submission.';
    }
});

function viewBook(id) {
    alert('Inspecting volume reference ID: ' + id);
}