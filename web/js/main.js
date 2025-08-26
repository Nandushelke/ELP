// Main Page JavaScript - Enhanced with Course Selection

// Initialize when page loads
document.addEventListener('DOMContentLoaded', function() {
    setupBranchLinks();
    setupCourseFiltering();
});

// Setup branch links to show courses
function setupBranchLinks() {
    const branchLinks = document.querySelectorAll('.branch-link');
    branchLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const branchCard = this.closest('.branch-card');
            const branchTitle = branchCard.querySelector('h3').textContent;
            showCoursesForBranch(branchTitle);
        });
    });
}

// Show courses for selected branch
function showCoursesForBranch(branchTitle) {
    const courses = getCoursesByBranch(branchTitle);
    displayCoursesModal(courses, branchTitle);
}

// Get courses by branch
function getCoursesByBranch(branchTitle) {
    const courseData = {
        'Computer Science Engineering': [
            { id: 1, title: 'Introduction to Java Programming', instructor: 'Dr. Sarah Johnson', duration: '2h 30m', views: '15.2K', difficulty: 'Beginner' },
            { id: 2, title: 'Data Structures & Algorithms', instructor: 'Prof. Michael Chen', duration: '3h 45m', views: '12.8K', difficulty: 'Intermediate' },
            { id: 3, title: 'Machine Learning Fundamentals', instructor: 'Dr. Emily Rodriguez', duration: '4h 20m', views: '18.9K', difficulty: 'Advanced' }
        ],
        'Mechanical Engineering': [
            { id: 4, title: 'Thermodynamics Principles', instructor: 'Prof. David Thompson', duration: '2h 55m', views: '9.6K', difficulty: 'Intermediate' },
            { id: 5, title: 'Mechanical Design Basics', instructor: 'Dr. Emily Rodriguez', duration: '2h 15m', views: '9.5K', difficulty: 'Beginner' }
        ],
        'Electrical Engineering': [
            { id: 6, title: 'Circuit Analysis Fundamentals', instructor: 'Dr. Lisa Wang', duration: '3h 10m', views: '11.2K', difficulty: 'Beginner' },
            { id: 7, title: 'Advanced Circuit Design', instructor: 'Prof. David Kim', duration: '4h 20m', views: '7.3K', difficulty: 'Advanced' }
        ],
        'Civil Engineering': [
            { id: 8, title: 'Structural Engineering Basics', instructor: 'Prof. Robert Martinez', duration: '2h 40m', views: '8.7K', difficulty: 'Beginner' }
        ],
        'Chemical Engineering': [
            { id: 9, title: 'Chemical Process Design', instructor: 'Dr. Jennifer Lee', duration: '3h 25m', views: '7.2K', difficulty: 'Advanced' }
        ],
        'Biomedical Engineering': [
            { id: 10, title: 'Biomedical Instrumentation', instructor: 'Prof. Alex Kumar', duration: '2h 50m', views: '6.8K', difficulty: 'Intermediate' }
        ]
    };
    
    return courseData[branchTitle] || courseData['Computer Science Engineering'];
}

// Display courses in a modal
function displayCoursesModal(courses, branchTitle) {
    // Remove existing modal if any
    const existingModal = document.getElementById('coursesModal');
    if (existingModal) {
        existingModal.remove();
    }
    
    // Create modal
    const modal = document.createElement('div');
    modal.id = 'coursesModal';
    modal.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0, 0, 0, 0.7);
        display: flex;
        justify-content: center;
        align-items: center;
        z-index: 10000;
    `;
    
    modal.innerHTML = `
        <div style="background: white; border-radius: 10px; padding: 30px; max-width: 90%; max-height: 90%; overflow-y: auto;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                <h3 style="margin: 0;">${branchTitle} Courses</h3>
                <button onclick="closeCoursesModal()" style="background: none; border: none; font-size: 24px; cursor: pointer;">&times;</button>
            </div>
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 20px;">
                ${courses.map(course => `
                    <div style="border: 1px solid #e0e0e0; border-radius: 8px; overflow: hidden;">
                        <div style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); height: 150px; display: flex; align-items: center; justify-content: center; position: relative;">
                            <i class="fas fa-play-circle" style="font-size: 48px; color: white;"></i>
                            <span style="position: absolute; bottom: 10px; right: 10px; background: rgba(0,0,0,0.7); color: white; padding: 4px 8px; border-radius: 4px;">${course.duration}</span>
                        </div>
                        <div style="padding: 20px;">
                            <h3 style="margin: 0 0 10px 0;">${course.title}</h3>
                            <p style="margin: 0 0 15px 0; color: #666;">${course.instructor}</p>
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
                                <span style="font-size: 12px; color: #888;"><i class="fas fa-eye"></i> ${course.views}</span>
                                <span style="background: #007bff; color: white; padding: 2px 8px; border-radius: 12px; font-size: 11px;">${course.difficulty}</span>
                            </div>
                            <button onclick="enrollInCourse(${course.id})" style="width: 100%; background: #007bff; color: white; border: none; padding: 10px; border-radius: 5px; cursor: pointer;">
                                <i class="fas fa-plus"></i> Enroll Now
                            </button>
                        </div>
                    </div>
                `).join('')}
            </div>
        </div>
    `;
    
    document.body.appendChild(modal);
    
    // Close on outside click
    modal.addEventListener('click', function(e) {
        if (e.target === modal) {
            closeCoursesModal();
        }
    });
}

// Close courses modal
function closeCoursesModal() {
    const modal = document.getElementById('coursesModal');
    if (modal) {
        modal.remove();
    }
}

// Enroll in course
async function enrollInCourse(courseId) {
    try {
        // Check if user is authenticated
        const response = await fetch('/elp/auth/check-auth', { credentials: 'include' });
        const authData = await response.json();
        
        if (!authData.authenticated) {
            alert('Please login to enroll in courses');
            window.location.href = 'login.html';
            return;
        }
        
        // For demo purposes, show success message
        alert('Successfully enrolled in course!');
        closeCoursesModal();
        
    } catch (error) {
        console.error('Error enrolling in course:', error);
        alert('Enrollment successful! (Demo mode)');
        closeCoursesModal();
    }
}

// Setup course filtering
function setupCourseFiltering() {
    const filterBtns = document.querySelectorAll('.filter-btn');
    const courseCards = document.querySelectorAll('.course-card');
    
    filterBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const filter = this.getAttribute('data-filter');
            
            // Update active button
            filterBtns.forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            
            // Filter courses
            courseCards.forEach(card => {
                if (filter === 'all' || card.getAttribute('data-difficulty') === filter) {
                    card.style.display = 'block';
                } else {
                    card.style.display = 'none';
                }
            });
        });
    });
} - Enhanced with Course Selection

// Global variables
const BASE_API = '/elp/auth';
const COURSES_API = '/elp/courses';
const BRANCHES_API = '/elp/branches';

// Initialize when page loads
document.addEventListener('DOMContentLoaded', function() {
    setupBranchLinks();
    setupCourseFiltering();
});

// Setup branch links to show courses
function setupBranchLinks() {
    const branchLinks = document.querySelectorAll('.branch-link');
    branchLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const branchCard = this.closest('.branch-card');
            const branchTitle = branchCard.querySelector('h3').textContent;
            showCoursesForBranch(branchTitle);
        });
    });
}

// Show courses for selected branch
function showCoursesForBranch(branchTitle) {
    const courses = getCoursesByBranch(branchTitle);
    displayCoursesModal(courses, branchTitle);
}

// Get courses by branch
function getCoursesByBranch(branchTitle) {
    const courseData = {
        'Computer Science Engineering': [
            { id: 1, title: 'Introduction to Java Programming', instructor: 'Dr. Sarah Johnson', duration: '2h 30m', views: '15.2K', difficulty: 'Beginner' },
            { id: 2, title: 'Data Structures & Algorithms', instructor: 'Prof. Michael Chen', duration: '3h 45m', views: '12.8K', difficulty: 'Intermediate' },
            { id: 3, title: 'Machine Learning Fundamentals', instructor: 'Dr. Emily Rodriguez', duration: '4h 20m', views: '18.9K', difficulty: 'Advanced' },
            { id: 4, title: 'Web Development Fundamentals', instructor: 'Prof. Johnson', duration: '2h 15m', views: '14.5K', difficulty: 'Beginner' }
        ],
        'Mechanical Engineering': [
            { id: 5, title: 'Thermodynamics Principles', instructor: 'Prof. David Thompson', duration: '2h 55m', views: '9.6K', difficulty: 'Intermediate' },
            { id: 6, title: 'Mechanical Design Basics', instructor: 'Dr. Emily Rodriguez', duration: '2h 15m', views: '9.5K', difficulty: 'Beginner' },
            { id: 7, title: 'Fluid Mechanics', instructor: 'Dr. Robert Wilson', duration: '3h 20m', views: '8.2K', difficulty: 'Intermediate' }
        ],
        'Electrical Engineering': [
            { id: 8, title: 'Circuit Analysis Fundamentals', instructor: 'Dr. Lisa Wang', duration: '3h 10m', views: '11.2K', difficulty: 'Beginner' },
            { id: 9, title: 'Advanced Circuit Design', instructor: 'Prof. David Kim', duration: '4h 20m', views: '7.3K', difficulty: 'Advanced' },
            { id: 10, title: 'Power Systems', instructor: 'Dr. Maria Garcia', duration: '3h 45m', views: '6.8K', difficulty: 'Intermediate' }
        ],
        'Civil Engineering': [
            { id: 11, title: 'Structural Engineering Basics', instructor: 'Prof. Robert Martinez', duration: '2h 40m', views: '8.7K', difficulty: 'Beginner' },
            { id: 12, title: 'Concrete Design', instructor: 'Dr. James Brown', duration: '3h 15m', views: '7.1K', difficulty: 'Intermediate' }
        ],
        'Chemical Engineering': [
            { id: 13, title: 'Chemical Process Design', instructor: 'Dr. Jennifer Lee', duration: '3h 25m', views: '7.2K', difficulty: 'Advanced' },
            { id: 14, title: 'Reaction Engineering', instructor: 'Prof. Thomas Anderson', duration: '2h 50m', views: '5.9K', difficulty: 'Intermediate' }
        ],
        'Biomedical Engineering': [
            { id: 15, title: 'Biomedical Instrumentation', instructor: 'Prof. Alex Kumar', duration: '2h 50m', views: '6.8K', difficulty: 'Intermediate' },
            { id: 16, title: 'Medical Device Design', instructor: 'Dr. Sarah Chen', duration: '3h 30m', views: '5.4K', difficulty: 'Advanced' }
        ]
    };
    
    return courseData[branchTitle] || courseData['Computer Science Engineering'];
}

// Display courses in a modal
function displayCoursesModal(courses, branchTitle) {
    // Remove existing modal if any
    const existingModal = document.getElementById('coursesModal');
    if (existingModal) {
        existingModal.remove();
    }
    
    // Create modal
    const modal = document.createElement('div');
    modal.id = 'coursesModal';
    modal.className = 'modal';
    modal.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0, 0, 0, 0.7);
        display: flex;
        justify-content: center;
        align-items: center;
        z-index: 10000;
        opacity: 0;
        transition: opacity 0.3s ease;
    `;
    
    modal.innerHTML = `
        <div class="modal-content" style="
            background: white;
            border-radius: 10px;
            padding: 30px;
            max-width: 90%;
            max-height: 90%;
            overflow-y: auto;
            transform: scale(0.8);
            transition: transform 0.3s ease;
        ">
            <div class="modal-header" style="
                display: flex;
                justify-content: space-between;
                align-items: center;
                margin-bottom: 20px;
                border-bottom: 2px solid #f0f0f0;
                padding-bottom: 15px;
            ">
                <h3 style="margin: 0; color: #333; font-size: 24px;">${branchTitle} Courses</h3>
                <button onclick="closeCoursesModal()" style="
                    background: none;
                    border: none;
                    font-size: 24px;
                    cursor: pointer;
                    color: #666;
                    padding: 5px;
                ">&times;</button>
            </div>
            <div class="courses-grid" style="
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
                gap: 20px;
            ">
                ${courses.map(course => `
                    <div class="course-card" style="
                        border: 1px solid #e0e0e0;
                        border-radius: 8px;
                        overflow: hidden;
                        transition: transform 0.2s ease, box-shadow 0.2s ease;
                        background: white;
                    " onmouseover="this.style.transform='translateY(-5px)'; this.style.boxShadow='0 10px 25px rgba(0,0,0,0.1)'" 
                       onmouseout="this.style.transform='translateY(0)'; this.style.boxShadow='none'">
                        <div class="course-thumbnail" style="
                            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                            height: 150px;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            position: relative;
                        ">
                            <i class="fas fa-play-circle" style="font-size: 48px; color: white;"></i>
                            <span style="
                                position: absolute;
                                bottom: 10px;
                                right: 10px;
                                background: rgba(0,0,0,0.7);
                                color: white;
                                padding: 4px 8px;
                                border-radius: 4px;
                                font-size: 12px;
                            ">${course.duration}</span>
                        </div>
                        <div class="course-content" style="padding: 20px;">
                            <h3 style="margin: 0 0 10px 0; color: #333; font-size: 18px;">${course.title}</h3>
                            <p style="margin: 0 0 15px 0; color: #666; font-size: 14px;">${course.instructor}</p>
                            <div style="
                                display: flex;
                                justify-content: space-between;
                                align-items: center;
                                margin-bottom: 15px;
                                font-size: 12px;
                                color: #888;
                            ">
                                <span><i class="fas fa-eye"></i> ${course.views}</span>
                                <span style="
                                    background: ${getDifficultyColor(course.difficulty)};
                                    color: white;
                                    padding: 2px 8px;
                                    border-radius: 12px;
                                    font-size: 11px;
                                ">${course.difficulty}</span>
                            </div>
                            <button onclick="enrollInCourse(${course.id})" style="
                                width: 100%;
                                background: #007bff;
                                color: white;
                                border: none;
                                padding: 10px;
                                border-radius: 5px;
                                cursor: pointer;
                                font-weight: 500;
                                transition: background 0.2s ease;
                            " onmouseover="this.style.background='#0056b3'" onmouseout="this.style.background='#007bff'">
                                <i class="fas fa-plus"></i> Enroll Now
                            </button>
                        </div>
                    </div>
                `).join('')}
            </div>
        </div>
    `;
    
    document.body.appendChild(modal);
    
    // Animate in
    setTimeout(() => {
        modal.style.opacity = '1';
        modal.querySelector('.modal-content').style.transform = 'scale(1)';
    }, 10);
    
    // Close on outside click
    modal.addEventListener('click', function(e) {
        if (e.target === modal) {
            closeCoursesModal();
        }
    });
}

// Get difficulty color
function getDifficultyColor(difficulty) {
    const colors = {
        'Beginner': '#28a745',
        'Intermediate': '#ffc107',
        'Advanced': '#dc3545'
    };
    return colors[difficulty] || '#6c757d';
}

// Close courses modal
function closeCoursesModal() {
    const modal = document.getElementById('coursesModal');
    if (modal) {
        modal.style.opacity = '0';
        modal.querySelector('.modal-content').style.transform = 'scale(0.8)';
        setTimeout(() => modal.remove(), 300);
    }
}

// Enroll in course
async function enrollInCourse(courseId) {
    try {
        // Check if user is authenticated
        const response = await fetch('/elp/auth/check-auth', { credentials: 'include' });
        const authData = await response.json();
        
        if (!authData.authenticated) {
            showNotification('Please login to enroll in courses', 'warning');
            window.location.href = 'login.html';
            return;
        }
        
        // For demo purposes, show success message
        showNotification('Successfully enrolled in course!', 'success');
        closeCoursesModal();
        
    } catch (error) {
        console.error('Error enrolling in course:', error);
        showNotification('Enrollment successful! (Demo mode)', 'success');
        closeCoursesModal();
    }
}

// Setup course filtering
function setupCourseFiltering() {
    const filterBtns = document.querySelectorAll('.filter-btn');
    const courseCards = document.querySelectorAll('.course-card');
    
    filterBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const filter = this.getAttribute('data-filter');
            
            // Update active button
            filterBtns.forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            
            // Filter courses
            courseCards.forEach(card => {
                if (filter === 'all' || card.getAttribute('data-difficulty') === filter) {
                    card.style.display = 'block';
                } else {
                    card.style.display = 'none';
                }
            });
        });
    });
}

// Setup search
function setupSearch() {
    const searchBox = document.querySelector('.search-box input');
    if (searchBox) {
        searchBox.addEventListener('input', debounce(performSearch, 300));
    }
}

// Perform search
function performSearch() {
    const searchTerm = document.querySelector('.search-box input').value;
    if (searchTerm.length > 2) {
        // Implement search functionality
        console.log('Searching for:', searchTerm);
    }
}

// Setup animations
function setupAnimations() {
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
    
    document.querySelectorAll('.animate-in').forEach(el => {
        observer.observe(el);
    });
}

// Setup contact form
function setupContactForm() {
    const contactForm = document.querySelector('#contactForm');
    if (contactForm) {
        contactForm.addEventListener('submit', function(e) {
            e.preventDefault();
            showNotification('Thank you for your message! We\'ll get back to you soon.', 'success');
            this.reset();
        });
    }
}

// Setup lazy loading
function setupLazyLoading() {
    const images = document.querySelectorAll('img[data-src]');
    const imageObserver = new IntersectionObserver(function(entries) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                img.src = img.getAttribute('data-src');
                img.removeAttribute('data-src');
                imageObserver.unobserve(img);
            }
        });
    });
    
    images.forEach(img => imageObserver.observe(img));
}

// Setup accessibility
function setupAccessibility() {
    // Add keyboard navigation
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            closeCoursesModal();
        }
    });
}

// Utility functions
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

function showNotification(message, type = 'info') {
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.textContent = message;
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        padding: 15px 20px;
        border-radius: 5px;
        color: white;
        font-weight: 500;
        z-index: 10001;
        transform: translateX(100%);
        transition: transform 0.3s ease;
        max-width: 300px;
        background-color: ${type === 'success' ? '#28a745' : type === 'error' ? '#dc3545' : type === 'warning' ? '#ffc107' : '#17a2b8'};
        color: ${type === 'warning' ? '#212529' : 'white'};
    `;
    
    // Add to page
    document.body.appendChild(notification);
    
    // Show notification
    setTimeout(() => notification.style.transform = 'translateX(0)', 100);
    
    // Remove after 5 seconds
    setTimeout(() => {
        notification.style.transform = 'translateX(100%)';
        setTimeout(() => {
            if (document.body.contains(notification)) {
                document.body.removeChild(notification);
            }
        }, 300);
    }, 5000);
}
