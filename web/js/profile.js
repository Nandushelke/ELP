// Profile Page JavaScript

// Global variables
let profileData = null;
const BASE_API = '/elp/auth'; // Fixed context path

// Initialize profile page
document.addEventListener('DOMContentLoaded', function() {
    setupProfilePage();
    setupFormHandlers();
});

// Setup profile page
async function setupProfilePage() {
    try {
        const response = await fetch(`${BASE_API}/check-auth`, { credentials: 'include' });
        const authData = await response.json();
        
        if (!authData.authenticated) {
            window.location.href = 'login.html';
            return;
        }
        
        await loadProfileData();
        
    } catch (error) {
        console.error('Error setting up profile page:', error);
        showNotification('Error loading profile data', 'error');
    }
}

// Load profile data
async function loadProfileData() {
    try {
        const response = await fetch(`${BASE_API}/profile`, { credentials: 'include' });
        
        if (response.ok) {
            profileData = await response.json();
            populateProfileData();
            loadEnrolledCourses();
        } else {
            throw new Error('Failed to load profile');
        }
    } catch (error) {
        console.error('Error loading profile data:', error);
        showNotification('Error loading profile data', 'error');
    }
}

// Populate profile data in the UI
function populateProfileData() {
    if (!profileData) return;
    
    // Profile header
    const profilePicture = document.getElementById('profilePicture');
    const userFullName = document.getElementById('userFullName');
    const userEmail = document.getElementById('userEmail');
    const userBranch = document.getElementById('userBranch');
    
    if (profilePicture) {
        profilePicture.src = profileData.profilePicture || 
            `https://via.placeholder.com/150x150/007bff/ffffff?text=${profileData.firstName ? profileData.firstName.charAt(0).toUpperCase() : 'U'}`;
        profilePicture.alt = `${profileData.firstName} ${profileData.lastName}`;
    }
    
    if (userFullName) userFullName.textContent = `${profileData.firstName} ${profileData.lastName}`;
    if (userEmail) userEmail.textContent = profileData.email;
    if (userBranch) userBranch.textContent = profileData.branch || 'Not specified';
    
    // Personal information
    const fields = ['firstName','lastName','mobileNumber','email','address','branch','bio'];
    fields.forEach(f => {
        const el = document.getElementById(f);
        if (el) el.textContent = profileData[f] || '-';
    });
    
    // Populate edit form fields
    populateEditForm();
    
    updateUserMenu();
}

// Populate edit form with current data
function populateEditForm() {
    if (!profileData) return;
    
    const editFields = {
        'editFirstName': profileData.firstName,
        'editLastName': profileData.lastName,
        'editMobileNumber': profileData.mobileNumber,
        'editEmail': profileData.email,
        'editAddress': profileData.address,
        'editBranch': profileData.branch,
        'editBio': profileData.bio
    };
    
    Object.keys(editFields).forEach(fieldId => {
        const field = document.getElementById(fieldId);
        if (field) {
            field.value = editFields[fieldId] || '';
        }
    });
}

// Load enrolled courses
async function loadEnrolledCourses() {
    try {
        // Replace with API call when ready
        // const response = await fetch('/elp/courses/enrolled', { credentials: 'include' });
        // const courses = await response.json();
        
        const sampleCourses = [
            { id: 1, title: 'Introduction to Java Programming', instructor: 'Dr. Smith', thumbnail: 'https://via.placeholder.com/300x180/007bff/ffffff?text=Java', progress: 75, duration: '8 hours' },
            { id: 2, title: 'Web Development Fundamentals', instructor: 'Prof. Johnson', thumbnail: 'https://via.placeholder.com/300x180/28a745/ffffff?text=Web', progress: 45, duration: '12 hours' },
            { id: 3, title: 'Database Design Principles', instructor: 'Dr. Williams', thumbnail: 'https://via.placeholder.com/300x180/dc3545/ffffff?text=DB', progress: 90, duration: '10 hours' }
        ];
        
        displayEnrolledCourses(sampleCourses);
    } catch (error) {
        console.error('Error loading enrolled courses:', error);
    }
}

// Display enrolled courses
function displayEnrolledCourses(courses) {
    const coursesGrid = document.getElementById('enrolledCourses');
    if (!coursesGrid) return;
    coursesGrid.innerHTML = '';
    courses.forEach(course => coursesGrid.appendChild(createCourseCard(course)));
}

// Create course card
function createCourseCard(course) {
    const card = document.createElement('div');
    card.className = 'course-card';
    card.innerHTML = `
        <img src="${course.thumbnail}" alt="${course.title}" class="course-thumbnail">
        <div class="course-content">
            <h3 class="course-title">${course.title}</h3>
            <p class="course-instructor">Instructor: ${course.instructor}</p>
            <div class="course-progress">
                <div class="progress-bar">
                    <div class="progress-fill" style="width: ${course.progress}%"></div>
                </div>
                <div class="progress-text">
                    <span>${course.progress}% Complete</span>
                    <span>${course.duration}</span>
                </div>
            </div>
            <div class="course-actions">
                <button class="btn btn-primary" onclick="continueCourse(${course.id})">
                    <i class="fas fa-play"></i> Continue
                </button>
                <button class="btn btn-outline" onclick="viewCourseDetails(${course.id})">
                    <i class="fas fa-info-circle"></i> Details
                </button>
            </div>
        </div>
    `;
    return card;
}

// Setup form handlers
function setupFormHandlers() {
    const editProfileForm = document.getElementById('editProfileForm');
    const changePasswordForm = document.getElementById('changePasswordForm');
    
    if (editProfileForm) editProfileForm.addEventListener('submit', handleEditProfile);
    if (changePasswordForm) changePasswordForm.addEventListener('submit', handleChangePassword);
}

// Handle edit profile
async function handleEditProfile(event) {
    event.preventDefault();
    const form = event.target;
    const submitBtn = form.querySelector('button[type="submit"]');
    const formData = new FormData(form);
    
    const updatedProfile = Object.fromEntries(formData.entries());
    
    try {
        setButtonLoading(submitBtn, true);
        const response = await fetch(`${BASE_API}/profile`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(updatedProfile),
            credentials: 'include'
        });
        
        if (response.ok) {
            showNotification('Profile updated successfully!', 'success');
            Object.assign(profileData, updatedProfile);
            populateProfileData();
            closeModal('editProfileModal');
        } else {
            const data = await response.text();
            showNotification(`Failed to update profile: ${data}`, 'error');
        }
    } catch (error) {
        console.error('Error updating profile:', error);
        showNotification(`An error occurred while updating profile: ${error.message}`, 'error');
    } finally {
        setButtonLoading(submitBtn, false);
    }
}

// Handle change password
async function handleChangePassword(event) {
    event.preventDefault();
    const form = event.target;
    const submitBtn = form.querySelector('button[type="submit"]');
    const formData = new FormData(form);
    
    const { currentPassword, newPassword, confirmNewPassword } = Object.fromEntries(formData.entries());
    
    if (newPassword !== confirmNewPassword) {
        showNotification('New passwords do not match!', 'error');
        return;
    }
    if (calculatePasswordStrength(newPassword) === 'weak') {
        showNotification('New password is too weak.', 'error');
        return;
    }
    
    try {
        setButtonLoading(submitBtn, true);
        const response = await fetch(`${BASE_API}/change-password`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ currentPassword, newPassword }),
            credentials: 'include'
        });
        
        if (response.ok) {
            showNotification('Password changed successfully!', 'success');
            closeModal('changePasswordModal');
            form.reset();
        } else {
            const data = await response.text();
            showNotification(`Failed to change password: ${data}`, 'error');
        }
    } catch (error) {
        console.error('Error changing password:', error);
        showNotification(`An error occurred while changing password: ${error.message}`, 'error');
    } finally {
        setButtonLoading(submitBtn, false);
    }
}

// Photo upload functionality
function editProfilePicture() {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'image/*';
    input.onchange = handleProfilePictureUpload;
    input.click();
}

async function handleProfilePictureUpload(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
        showNotification('File size must be less than 5MB', 'error');
        return;
    }
    
    // Validate file type
    if (!file.type.startsWith('image/')) {
        showNotification('Please select an image file', 'error');
        return;
    }
    
    try {
        const formData = new FormData();
        formData.append('profilePicture', file);
        
        const response = await fetch(`${BASE_API}/upload-profile-picture`, {
            method: 'POST',
            body: formData,
            credentials: 'include'
        });
        
        if (response.ok) {
            const result = await response.json();
            showNotification('Profile picture updated successfully!', 'success');
            
            // Update the profile picture in the UI
            const profilePicture = document.getElementById('profilePicture');
            if (profilePicture) {
                profilePicture.src = result.profilePictureUrl + '?t=' + Date.now(); // Cache bust
            }
        } else {
            const error = await response.text();
            showNotification(`Failed to upload profile picture: ${error}`, 'error');
        }
    } catch (error) {
        console.error('Error uploading profile picture:', error);
        showNotification(`Error uploading profile picture: ${error.message}`, 'error');
    }
}

// Modal functions
function editProfile() {
    populateEditForm();
    openModal('editProfileModal');
}

function changePassword() {
    openModal('changePasswordModal');
}

function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'flex';
        modal.classList.add('show');
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'none';
        modal.classList.remove('show');
    }
}

// Course functions
function continueCourse(courseId) {
    showNotification(`Continuing course ${courseId}...`, 'info');
    // Add course continuation logic here
}

function viewCourseDetails(courseId) {
    showNotification(`Viewing details for course ${courseId}...`, 'info');
    // Add course details logic here
}

// Utility functions
function setButtonLoading(button, loading) {
    if (loading) {
        if (!button.getAttribute('data-original-text')) {
            button.setAttribute('data-original-text', button.innerHTML);
        }
        button.disabled = true;
        button.classList.add('loading');
        button.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Processing...';
    } else {
        button.disabled = false;
        button.classList.remove('loading');
        button.innerHTML = button.getAttribute('data-original-text');
    }
}

function calculatePasswordStrength(password) {
    let strength = 0;
    if (password.length >= 8) strength++;
    if (/[a-z]/.test(password)) strength++;
    if (/[A-Z]/.test(password)) strength++;
    if (/[0-9]/.test(password)) strength++;
    if (/[^a-zA-Z0-9]/.test(password)) strength++;
    
    if (strength <= 2) return 'weak';
    if (strength <= 3) return 'medium';
    return 'strong';
}

function showNotification(message, type = 'info') {
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.textContent = message;
    
    // Add to page
    document.body.appendChild(notification);
    
    // Show notification
    setTimeout(() => notification.classList.add('show'), 100);
    
    // Remove after 5 seconds
    setTimeout(() => {
        notification.classList.remove('show');
        setTimeout(() => document.body.removeChild(notification), 300);
    }, 5000);
}

function updateUserMenu() {
    if (!profileData) return;
    const userDisplayName = document.getElementById('userDisplayName');
    if (userDisplayName) {
        userDisplayName.textContent = profileData.firstName || 'User';
    }
}
