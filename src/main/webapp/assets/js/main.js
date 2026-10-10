/**
 * Smart Hostel Complaint Management System
 * Client-Side Application Scripts
 */

document.addEventListener('DOMContentLoaded', function () {
    // Demo Credentials Quick Filler
    const fillStudentBtn = document.getElementById('btn-fill-student');
    const fillAdminBtn = document.getElementById('btn-fill-admin');
    const emailInput = document.getElementById('email');
    const passwordInput = document.getElementById('password');
    const studentRadio = document.getElementById('role-student');
    const adminRadio = document.getElementById('role-admin');

    if (fillStudentBtn && emailInput && passwordInput) {
        fillStudentBtn.addEventListener('click', function () {
            emailInput.value = 'tharun@student.edu';
            passwordInput.value = 'student123';
            if (studentRadio) studentRadio.checked = true;
        });
    }

    if (fillAdminBtn && emailInput && passwordInput) {
        fillAdminBtn.addEventListener('click', function () {
            emailInput.value = 'admin@hostel.edu';
            passwordInput.value = 'admin123';
            if (adminRadio) adminRadio.checked = true;
        });
    }

    // Real-time Text Preprocessing Preview / Description length counter
    const descTextarea = document.getElementById('description');
    const charCounter = document.getElementById('char-count');
    if (descTextarea && charCounter) {
        descTextarea.addEventListener('input', function () {
            charCounter.textContent = descTextarea.value.length;
        });
    }
});
