// ============================================
// iStore Frontend - Backend API Integration
// இந்த code-ஐ உன் HTML-ல script tag-ல போடு
// (existing script-ஐ replace பண்ணு)
// ============================================

const API_BASE = 'http://localhost:8080/api';

// Token management
function getToken() {
    return localStorage.getItem('iStoreToken');
}

function setToken(token) {
    localStorage.setItem('iStoreToken', token);
}

function clearToken() {
    localStorage.removeItem('iStoreToken');
    localStorage.removeItem('iStoreLoggedIn');
    localStorage.removeItem('iStoreEmail');
    localStorage.removeItem('iStoreName');
    localStorage.removeItem('iStorePhone');
}

// API helper function
async function apiCall(endpoint, method = 'GET', body = null) {
    const headers = { 'Content-Type': 'application/json' };
    
    const token = getToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    
    const options = { method, headers };
    if (body) options.body = JSON.stringify(body);
    
    const response = await fetch(`${API_BASE}${endpoint}`, options);
    return await response.json();
}

// ====== SIGNUP - Backend API ======
async function handleSignupClick() {
    const name = document.getElementById('signupName')?.value.trim();
    const email = document.getElementById('signupEmail')?.value.trim();
    const phone = document.getElementById('signupPhone')?.value.trim();
    const pw = document.getElementById('signupPassword')?.value;
    const cpw = document.getElementById('signupConfirmPassword')?.value;
    
    if (!name || !email || !phone || !pw || !cpw) {
        showErrorModal('Missing Fields', 'Please fill all fields.');
        return;
    }
    
    if (pw !== cpw) {
        showErrorModal('Password Mismatch', 'Passwords do not match.');
        return;
    }
    
    try {
        showToast('Creating account...', 'Please wait', '⏳');
        
        const result = await apiCall('/auth/signup', 'POST', {
            name, email, phone, password: pw
        });
        
        if (result.success) {
            // Token save பண்ண
            setToken(result.token);
            localStorage.setItem('iStoreLoggedIn', 'true');
            localStorage.setItem('iStoreEmail', result.email);
            localStorage.setItem('iStoreName', result.name);
            localStorage.setItem('iStorePhone', result.phone);
            
            isLoggedIn = true;
            userEmail = result.email;
            userName = result.name;
            userPhone = result.phone;
            
            setLoggedInUI(result.email, result.name);
            hideAuthModal();
            showToast('Account Created! 🎉', 'Welcome to iStore, ' + result.name + '!', '✅');
        } else {
            showErrorModal('Signup Failed', result.message);
        }
    } catch (error) {
        showErrorModal('Connection Error', 'Cannot connect to server. Is backend running?');
        console.error('Signup error:', error);
    }
}

// ====== LOGIN - Backend API ======
async function handleLoginClick() {
    const email = document.getElementById('loginEmail')?.value.trim();
    const pw = document.getElementById('loginPassword')?.value;
    
    if (!email || !pw) {
        showErrorModal('Missing Fields', 'Please fill email and password.');
        return;
    }
    
    try {
        showToast('Signing in...', 'Please wait', '⏳');
        
        const result = await apiCall('/auth/login', 'POST', {
            email, password: pw
        });
        
        if (result.success) {
            setToken(result.token);
            localStorage.setItem('iStoreLoggedIn', 'true');
            localStorage.setItem('iStoreEmail', result.email);
            localStorage.setItem('iStoreName', result.name);
            localStorage.setItem('iStorePhone', result.phone);
            
            isLoggedIn = true;
            userEmail = result.email;
            userName = result.name;
            userPhone = result.phone;
            
            setLoggedInUI(result.email, result.name);
            hideAuthModal();
            showToast('Welcome back! 👋', 'Signed in as ' + result.name, '✅');
        } else {
            // Shake animation
            const box = document.getElementById('authModalBox');
            if (box) {
                box.style.animation = 'none';
                void box.offsetWidth;
                box.style.animation = 'modalShake 0.4s ease';
            }
            showErrorModal('Login Failed', result.message);
        }
    } catch (error) {
        showErrorModal('Connection Error', 'Cannot connect to server. Is backend running on port 8080?');
        console.error('Login error:', error);
    }
}

// ====== PLACE ORDER - Backend API ======
async function handleOrder(e) {
    e.preventDefault();
    
    if (!isLoggedIn) {
        showAuthModal();
        showErrorModal('Login Required', 'Please sign in to place an order.');
        return;
    }
    
    const btn = e.target.querySelector('.submit-btn');
    const orig = btn.innerHTML;
    btn.innerHTML = 'Processing...';
    btn.disabled = true;
    
    const customerName = document.getElementById('customerName')?.value.trim();
    const customerEmail = document.getElementById('customerEmail')?.value.trim();
    const customerPhone = document.getElementById('customerPhone')?.value.trim();
    const model = document.getElementById('modelSelect')?.value;
    const shippingAddress = document.getElementById('shippingAddress')?.value.trim();
    const checked = document.querySelector('input[name="payment"]:checked');
    const payMethod = checked ? checked.value : 'cod';
    const payText = { cod: 'Cash on Delivery', card: 'Credit/Debit Card', upi: 'UPI' }[payMethod];
    
    if (!customerName || !customerEmail || !customerPhone || !model || !shippingAddress) {
        showErrorModal('Missing Fields', 'Please fill all required fields.');
        btn.innerHTML = orig;
        btn.disabled = false;
        return;
    }
    
    try {
        const result = await apiCall('/orders/place', 'POST', {
            customerName, customerEmail, customerPhone,
            model, paymentMethod: payText, shippingAddress
        });
        
        if (result.success) {
            showModal('Order Confirmed! 🎉', 
                `Order ID: ${result.orderId}\n` +
                `Product: ${result.model}\n` +
                `Total: ${result.amount}\n` +
                `Payment: ${result.paymentMethod}\n` +
                `Est. Delivery: ${result.estimatedDelivery}\n\n` +
                `Confirmation sent to ${customerEmail}\n\nThank you for shopping with iStore!`
            );
            
            e.target.reset();
            updateAmount();
            if (isLoggedIn) {
                document.getElementById('customerEmail').value = userEmail;
                document.getElementById('customerName').value = userName;
            }
        } else {
            showErrorModal('Order Failed', result.message);
        }
    } catch (error) {
        showErrorModal('Connection Error', 'Cannot connect to server.');
        console.error('Order error:', error);
    }
    
    btn.innerHTML = orig;
    btn.disabled = false;
}

// ====== ORDER HISTORY - Backend API ======
async function showOrderHistory() {
    if (!isLoggedIn) {
        showAuthModal();
        return;
    }
    
    const pd = document.getElementById('profileDropdown');
    if (pd) pd.style.display = 'none';
    hideProfile();
    
    const c = document.getElementById('orderHistoryContent');
    if (!c) return;
    
    c.innerHTML = '<div style="text-align:center;padding:2rem;">Loading orders...</div>';
    
    const m = document.getElementById('orderHistoryModal');
    if (m) m.style.display = 'flex';
    
    try {
        const result = await apiCall('/orders/history');
        
        if (result.success) {
            const orders = result.orders;
            
            if (!orders || orders.length === 0) {
                c.innerHTML = `
                    <div style="text-align:center;padding:2rem;color:#6b7280;font-family:'DM Sans',sans-serif;">
                        <div style="font-size:2.5rem;margin-bottom:0.8rem;">📦</div>
                        <div style="font-size:0.95rem;font-weight:600;margin-bottom:0.5rem;">No orders yet!</div>
                        <a href="#order" onclick="hideOrderHistory()" style="color:#2563eb;font-weight:600;">
                            Place your first order
                        </a>
                    </div>`;
            } else {
                const statusColors = {
                    PROCESSING: '#f59e0b', DELIVERED: '#16a34a',
                    SHIPPED: '#2563eb', CANCELLED: '#dc2626'
                };
                
                c.innerHTML = `
                    <div style="overflow-x:auto;">
                    <table style="width:100%;border-collapse:collapse;font-family:'DM Sans',sans-serif;font-size:0.85rem;min-width:500px;">
                        <thead><tr style="background:#f5f5f7;">
                            ${['Order ID','Date','Model','Amount','Payment','Status']
                                .map(h => `<th style="padding:0.7rem 0.8rem;text-align:left;font-size:0.72rem;font-weight:700;color:#6b7280;text-transform:uppercase;">${h}</th>`)
                                .join('')}
                        </tr></thead>
                        <tbody>
                            ${orders.map(o => {
                                const sc = statusColors[o.status] || '#f59e0b';
                                return `<tr style="border-bottom:1px solid #e5e7eb;">
                                    <td style="padding:0.75rem 0.8rem;font-weight:700;color:#2563eb;">${o.orderId}</td>
                                    <td style="padding:0.75rem 0.8rem;color:#6b7280;">${o.orderDate}</td>
                                    <td style="padding:0.75rem 0.8rem;font-weight:600;">${o.model}</td>
                                    <td style="padding:0.75rem 0.8rem;font-weight:700;">${o.amount}</td>
                                    <td style="padding:0.75rem 0.8rem;color:#6b7280;">${o.paymentMethod}</td>
                                    <td style="padding:0.75rem 0.8rem;">
                                        <span style="padding:0.2rem 0.7rem;border-radius:100px;font-size:0.72rem;font-weight:600;background:${sc}33;color:${sc};">
                                            ${o.status}
                                        </span>
                                    </td>
                                </tr>`;
                            }).join('')}
                        </tbody>
                    </table>
                    </div>`;
            }
        }
    } catch (error) {
        c.innerHTML = '<div style="text-align:center;padding:2rem;color:#dc2626;">Failed to load orders.</div>';
        console.error('Order history error:', error);
    }
}

// ====== CHECK LOGIN (Token verify) ======
async function checkLoginStatus() {
    const token = getToken();
    const savedEmail = localStorage.getItem('iStoreEmail');
    const savedName = localStorage.getItem('iStoreName');
    const savedPhone = localStorage.getItem('iStorePhone');
    
    if (!token || !savedEmail) {
        updateOrderLoginPrompt();
        updateMobileProfile();
        return;
    }
    
    try {
        // Token still valid-ஆ verify பண்ண
        const result = await apiCall('/auth/verify');
        
        if (result.valid) {
            isLoggedIn = true;
            userEmail = savedEmail;
            userName = savedName || savedEmail.split('@')[0];
            userPhone = savedPhone || '';
            setLoggedInUI(savedEmail, userName);
        } else {
            // Token expired - clear பண்ண
            clearToken();
            updateOrderLoginPrompt();
            updateMobileProfile();
        }
    } catch (error) {
        // Server not running - use saved data
        if (localStorage.getItem('iStoreLoggedIn') === 'true' && savedEmail) {
            isLoggedIn = true;
            userEmail = savedEmail;
            userName = savedName || '';
            userPhone = savedPhone || '';
            setLoggedInUI(savedEmail, userName);
        }
    }
}

// ====== LOGOUT ======
function logout() {
    clearToken();
    isLoggedIn = false;
    userEmail = '';
    userName = '';
    userPhone = '';
    
    const ai = document.getElementById('accountIcon');
    const pb = document.getElementById('profileBadge');
    const pd = document.getElementById('profileDropdown');
    
    if (ai) ai.style.display = 'flex';
    if (pb) pb.style.display = 'none';
    if (pd) pd.style.display = 'none';
    
    hideProfile();
    updateOrderLoginPrompt();
    updateMobileProfile();
    showToast('Signed out', 'See you again soon! 👋', '👋');
}
