// auth.js

let currentUser = null;
const BASE_API = '/elp/auth';

// -------------------- DOM READY --------------------
document.addEventListener('DOMContentLoaded', () => {
    checkAuthStatus();
    setupFormValidation();
    setupPasswordStrength();
});

// -------------------- AUTH STATUS --------------------
async function checkAuthStatus() {
    try {
        const res = await fetch(`${BASE_API}/check-auth`, { credentials: 'include' });
        const data = await res.json();
        if (data.authenticated) {
            currentUser = { id: data.userId };
            await loadUserProfile();
            updateUIForAuthenticatedUser();
            startSessionMonitoring(data.remainingTime || 1800000);
        } else {
            updateUIForUnauthenticatedUser();
            if (data.message === 'Session expired') {
                showNotification('Your session has expired. Please login again.', 'warning');
                clearUserData();
            }
        }
    } catch (err) {
        console.error(err);
        updateUIForUnauthenticatedUser();
    }
}

async function loadUserProfile() {
    try {
        const res = await fetch(`${BASE_API}/profile`, { credentials: 'include' });
        if (res.ok) currentUser = await res.json();
    } catch (err) {
        console.error(err);
    }
}

// -------------------- UI --------------------
function updateUIForAuthenticatedUser() {
    document.querySelectorAll('.auth-links').forEach(el => el.style.display = 'none');
    const menu = document.getElementById('userMenu');
    if (menu) {
        menu.style.display = 'block';
        updateUserMenu();
    }
    if (window.location.pathname.includes('profile.html')) populateProfileData();
}

function updateUIForUnauthenticatedUser() {
    document.querySelectorAll('.auth-links').forEach(el => el.style.display = 'block');
    const menu = document.getElementById('userMenu');
    if (menu) menu.style.display = 'none';
    if (window.location.pathname.includes('profile.html')) window.location.href = 'login.html';
}

function updateUserMenu() {
    if (!currentUser) return;
    const el = document.getElementById('userDisplayName');
    if (el) el.textContent = currentUser.displayName || currentUser.firstName || 'User';
}

// -------------------- FORMS --------------------
function setupFormValidation() {
    const login = document.getElementById('loginForm');
    const signup = document.getElementById('signupForm');
    const forgot = document.getElementById('forgotPasswordForm');
    const reset = document.getElementById('resetPasswordForm');

    if (login) login.addEventListener('submit', handleLogin);
    if (signup) signup.addEventListener('submit', handleSignup);
    if (forgot) forgot.addEventListener('submit', handleForgotPassword);
    if (reset) reset.addEventListener('submit', handleResetPassword);
}

function setupPasswordStrength() {
    document.querySelectorAll('input[type="password"]').forEach(input => {
        input.addEventListener('input', () => {
            const ind = input.parentNode.querySelector('.password-strength');
            if (ind) ind.className = 'password-strength ' + calculatePasswordStrength(input.value);
        });
    });
}

function calculatePasswordStrength(p) {
    let s = 0;
    if (p.length >= 8) s++;
    if (/[a-z]/.test(p)) s++;
    if (/[A-Z]/.test(p)) s++;
    if (/[0-9]/.test(p)) s++;
    if (/[^a-zA-Z0-9]/.test(p)) s++;
    if (s <= 1) return 'weak';
    if (s <= 3) return 'medium';
    if (s <= 4) return 'strong';
    return 'very-strong';
}

// -------------------- LOGIN / SIGNUP --------------------
async function handleLogin(e) {
    e.preventDefault();
    const form = e.target;
    const btn = form.querySelector('button[type="submit"]');
    const data = {
        identifier: form.identifier.value,
        password: form.password.value
    };
    
    console.log('🔍 LOGIN DEBUG - Sending data:', data);
    setButtonLoading(btn, true);
    
    try {
        const res = await fetch(`${BASE_API}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data),
            credentials: 'include'
        });
        
        console.log('🔍 LOGIN DEBUG - Response status:', res.status);
        console.log('🔍 LOGIN DEBUG - Response headers:', Object.fromEntries(res.headers.entries()));
        
        const result = await res.text();
        console.log('🔍 LOGIN DEBUG - Raw response:', result);
        
        if (res.ok) {
            try {
                const userData = JSON.parse(result);
                showNotification('Login successful!', 'success');
                currentUser = userData;
                setTimeout(() => window.location.href = 'profile.html', 1000);
            } catch (parseError) {
                console.error('🔍 LOGIN DEBUG - JSON parse error:', parseError);
                showNotification('Login successful but response format error: ' + result, 'warning');
            }
        } else {
            // Show the actual error from server
            console.error('🔍 LOGIN DEBUG - Server error:', res.status, result);
            showNotification(`Login failed (${res.status}): ${result}`, 'error');
        }
    } catch (err) {
        // Show the actual network/JavaScript error
        console.error('🔍 LOGIN DEBUG - Network/JS error:', err);
        showNotification(`Network error: ${err.message}`, 'error');
    } finally { 
        setButtonLoading(btn, false); 
    }
}

async function handleSignup(e) {
    e.preventDefault();
    const form = e.target;
    const btn = form.querySelector('button[type="submit"]');
    if (form.password.value !== form.confirmPassword.value) {
        showNotification('Passwords do not match!', 'error');
        return;
    }
    const data = {
        firstName: form.firstName.value,
        lastName: form.lastName.value,
        email: form.email.value,
        mobileNumber: form.mobileNumber.value,
        password: form.password.value,
        address: form.address.value,
        branch: form.branch.value,
        securityQuestion: form.securityQuestion.value,
        securityAnswer: form.securityAnswer.value,
        userType: 'student'
    };
    
    console.log('🔍 SIGNUP DEBUG - Sending data:', data);
    setButtonLoading(btn, true);
    
    try {
        const res = await fetch(`${BASE_API}/signup`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data),
            credentials: 'include'
        });
        
        console.log('🔍 SIGNUP DEBUG - Response status:', res.status);
        const result = await res.text();
        console.log('🔍 SIGNUP DEBUG - Raw response:', result);
        
        if (res.ok) {
            showNotification('Account created! Login now.', 'success');
            setTimeout(() => window.location.href = 'login.html', 1500);
        } else {
            // Show the actual error from server
            console.error('🔍 SIGNUP DEBUG - Server error:', res.status, result);
            showNotification(`Signup failed (${res.status}): ${result}`, 'error');
        }
    } catch (err) {
        // Show the actual network/JavaScript error
        console.error('🔍 SIGNUP DEBUG - Network/JS error:', err);
        showNotification(`Network error: ${err.message}`, 'error');
    } finally { 
        setButtonLoading(btn, false); 
    }
}

// -------------------- PASSWORD RESET --------------------
async function handleForgotPassword(e) {
    e.preventDefault();
    const form = e.target;
    const btn = form.querySelector('button[type="submit"]');
    const email = form.email.value;
    setButtonLoading(btn, true);
    try {
        const res = await fetch(`${BASE_API}/forgot-password`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email }),
            credentials: 'include'
        });
        const result = await res.json();
        if (res.ok) showSecurityQuestionForm(result.securityQuestion);
        else showNotification(result.message || 'Failed', 'error');
    } catch (err) { console.error(err); showNotification('Error', 'error'); }
    finally { setButtonLoading(btn, false); }
}

async function handleResetPassword(e) {
    e.preventDefault();
    const form = e.target;
    const btn = form.querySelector('button[type="submit"]');
    const data = {
        email: form.email.value,
        securityAnswer: form.securityAnswer.value,
        newPassword: form.newPassword.value
    };
    setButtonLoading(btn, true);
    try {
        const res = await fetch(`${BASE_API}/reset-password`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data),
            credentials: 'include'
        });
        const result = await res.json();
        if (res.ok) {
            showNotification('Password reset! Login now.', 'success');
            setTimeout(() => window.location.href = 'login.html', 1500);
        } else showNotification(result.message || 'Failed', 'error');
    } catch (err) { console.error(err); showNotification('Error', 'error'); }
    finally { setButtonLoading(btn, false); }
}

// -------------------- SESSION --------------------
function startSessionMonitoring(timeout) {
    setInterval(refreshSession, Math.min(timeout / 2, 300000));
}
async function refreshSession() {
    try {
        const res = await fetch(`${BASE_API}/refresh-session`, { credentials: 'include' });
        if (!res.ok) logout();
    } catch (err) { console.error(err); }
}
async function logout() {
    try { await fetch(`${BASE_API}/logout`, { method: 'POST', credentials: 'include' }); }
    catch (err) { console.error(err); }
    clearUserData();
    window.location.href = 'login.html';
}
function clearUserData() { currentUser = null; localStorage.clear(); sessionStorage.clear(); }

// -------------------- UTILITIES --------------------
function showNotification(msg, type = 'info') {
    const n = document.createElement('div');
    n.className = `notification ${type}`;
    n.textContent = msg;
    document.body.appendChild(n);
    setTimeout(() => n.classList.add('show'), 100);
    setTimeout(() => { n.classList.remove('show'); setTimeout(() => n.remove(), 300); }, 5000);
}
function setButtonLoading(btn, loading) {
    if (!btn) return;
    if (loading) {
        if (!btn.dataset.originalText) btn.dataset.originalText = btn.innerHTML;
        btn.disabled = true;
        btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Processing...';
    } else {
        btn.disabled = false;
        btn.innerHTML = btn.dataset.originalText || 'Submit';
    }
}

// -------------------- PASSWORD TOGGLE --------------------
function togglePassword(event) {
    const input = document.getElementById('password');
    const btn = event.currentTarget;
    input.type = input.type === 'password' ? 'text' : 'password';
    btn.innerHTML = input.type === 'password' ? '<i class="fas fa-eye"></i>' : '<i class="fas fa-eye-slash"></i>';
}
function toggleConfirmPassword(event) {
    const input = document.getElementById('confirmPassword');
    const btn = event.currentTarget;
    input.type = input.type === 'password' ? 'text' : 'password';
    btn.innerHTML = input.type === 'password' ? '<i class="fas fa-eye"></i>' : '<i class="fas fa-eye-slash"></i>';
}

// -------------------- HELPERS --------------------
function showSecurityQuestionForm(q) { console.log('Show security question:', q); }
function populateProfileData() { console.log('Populate profile data'); }
