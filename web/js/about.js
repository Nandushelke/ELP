// About Page JavaScript

document.addEventListener('DOMContentLoaded', function() {
    // Check authentication status
    checkAuthStatus();
    
    // Initialize any additional functionality
    initAboutPage();
});

// Initialize About page functionality
function initAboutPage() {
    // Add any specific functionality for the about page here
    console.log('About page initialized');
}

async function checkAuthStatus() {
    try {
        const res = await fetch('/elp/auth/check-auth', { credentials: 'include' });
        const data = await res.json();
        if (data.authenticated) {
            currentUser = { id: data.userId };
            await loadUserData();
            showUserMenu(data.userId);
            startSessionMonitoring(data.remainingTime || 1800000);
        } else {
            showAuthLinks();
            if (data.message === 'Session expired') {
                showNotification('Your session has expired. Please login again.', 'warning');
                clearUserData();
            }
        }
    } catch (err) {
        console.error(err);
        showAuthLinks();
    }
}

// Show user menu
function showUserMenu(userId) {
    const authLinks = document.querySelector('.auth-links');
    const userMenu = document.querySelector('.user-menu');
    
    if (authLinks && userMenu) {
        authLinks.style.display = 'none';
        userMenu.style.display = 'block';
        
        // Load user data
        loadUserData();
    }
}

// Show auth links
function showAuthLinks() {
    const authLinks = document.querySelector('.auth-links');
    const userMenu = document.querySelector('.user-menu');
    
    if (authLinks && userMenu) {
        authLinks.style.display = 'flex';
        userMenu.style.display = 'none';
    }
}

async function loadUserData() {
    try {
        const res = await fetch('/elp/auth/profile', { credentials: 'include' });
        if (res.ok) currentUser = await res.json();
    } catch (err) {
        console.error(err);
    }
}

// Toggle user menu
function toggleUserMenu() {
    const userDropdown = document.getElementById('userDropdown');
    if (userDropdown) {
        userDropdown.style.display = userDropdown.style.display === 'block' ? 'none' : 'block';
    }
}

// Logout function
async function logout() {
    try {
        await fetch('/elp/auth/logout', { method: 'POST', credentials: 'include' });
        clearUserData();
        showAuthLinks();
        window.location.href = 'index.html';
    } catch (err) {
        console.error(err);
        clearUserData();
        showAuthLinks();
    }
}

// Add smooth scrolling for anchor links
document.addEventListener('DOMContentLoaded', function() {
    const anchorLinks = document.querySelectorAll('a[href^="#"]');
    
    anchorLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            
            const targetId = this.getAttribute('href');
            const targetElement = document.querySelector(targetId);
            
            if (targetElement) {
                targetElement.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });
});

// Add intersection observer for animations
if ('IntersectionObserver' in window) {
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };
    
    const observer = new IntersectionObserver(function(entries) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('animate-in');
            }
        });
    }, observerOptions);
    
    // Observe elements for animation
    const animateElements = document.querySelectorAll('.value-card, .team-member, .impact-stat');
    animateElements.forEach(el => observer.observe(el));
}

// Add CSS for animation classes
const style = document.createElement('style');
style.textContent = `
    .value-card,
    .team-member,
    .impact-stat {
        opacity: 0;
        transform: translateY(30px);
        transition: all 0.6s ease-out;
    }
    
    .value-card.animate-in,
    .team-member.animate-in,
    .impact-stat.animate-in {
        opacity: 1;
        transform: translateY(0);
    }
    
    .impact-stat.animate-in .stat-number {
        animation: countUp 1s ease-out 0.3s both;
    }
`;
document.head.appendChild(style);
