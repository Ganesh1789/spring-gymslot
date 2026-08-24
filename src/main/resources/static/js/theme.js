// Universal Global Theme Engine for GymSlot
(function() {
    // 1. Immediately apply saved theme on load to prevent flicker
    function getStoredTheme() {
        return localStorage.getItem('gymslot_theme') || 'light';
    }

    function applyTheme(theme) {
        document.documentElement.setAttribute('data-theme', theme);
        const stylesheet = document.getElementById('themeStylesheet');
        if (stylesheet) {
            stylesheet.setAttribute('href', '/css/' + (theme === 'dark' ? 'dark' : 'light') + '.css');
        }

        // Update all switches and labels on page
        document.querySelectorAll('.ios-switch').forEach(el => {
            if (theme === 'dark') {
                el.classList.add('active');
            } else {
                el.classList.remove('active');
            }
        });

        document.querySelectorAll('.theme-mode-label').forEach(el => {
            el.innerHTML = theme === 'dark' ? '🌙 Dark Mode' : '☀️ Light Mode';
        });
    }

    // Run immediately before body render
    const currentTheme = getStoredTheme();
    applyTheme(currentTheme);

    // Global toggle function accessible from any page / button
    window.toggleGlobalTheme = function() {
        const current = getStoredTheme();
        const nextTheme = current === 'dark' ? 'light' : 'dark';
        localStorage.setItem('gymslot_theme', nextTheme);
        applyTheme(nextTheme);

        // Synchronize with server in background if logged in
        try {
            const formData = new URLSearchParams();
            formData.append('theme', nextTheme);
            fetch('/slots/theme', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: formData
            }).catch(() => {});
        } catch (e) {}
    };

    // Ensure state is synced once DOM is fully parsed
    document.addEventListener('DOMContentLoaded', function() {
        applyTheme(getStoredTheme());
    });
})();
