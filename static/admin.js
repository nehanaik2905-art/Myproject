// ================================
// ADMIN MODULE JS
// ================================

// Highlight active sidebar link
document.addEventListener("DOMContentLoaded", function () {
    const links = document.querySelectorAll(".sidebar a");
    const currentPath = window.location.pathname;

    links.forEach(link => {
        if (link.getAttribute("href") === currentPath) {
            link.style.backgroundColor = "#E3F2FD";
            link.style.color = "#1565C0";
        }
    });
});

// Generic confirmation helper
function confirmAction(message) {
    return confirm(message || "Are you sure?");
}
