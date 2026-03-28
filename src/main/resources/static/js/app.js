document.addEventListener('DOMContentLoaded', () => {

    // Auto-focus search input
    const input = document.querySelector('input[name="city"]');
    if (input) input.focus();

    // Animate stat boxes on load
    document.querySelectorAll('.stat-box').forEach((el, i) => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        setTimeout(() => {
            el.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
            el.style.opacity = '1';
            el.style.transform = 'translateY(0)';
        }, i * 100);
    });

    // Animate forecast cards on load
    document.querySelectorAll('.forecast-card').forEach((el, i) => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(15px)';
        setTimeout(() => {
            el.style.transition = 'opacity 0.3s ease, transform 0.3s ease';
            el.style.opacity = '1';
            el.style.transform = 'translateY(0)';
        }, 300 + i * 80);
    });

});
