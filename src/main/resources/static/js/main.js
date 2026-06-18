document.addEventListener("DOMContentLoaded", function () {
    console.log("AI Study Assistant loaded");

    // Confirm before dangerous actions
    const dangerForms = document.querySelectorAll("form[data-confirm]");

    dangerForms.forEach(function (form) {
        form.addEventListener("submit", function (event) {
            const message = form.getAttribute("data-confirm") || "Are you sure?";

            if (!confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // Loading state for submit buttons
    const forms = document.querySelectorAll("form");

    forms.forEach(function (form) {
        form.addEventListener("submit", function () {
            const button = form.querySelector("button[type='submit']");

            if (button) {
                button.disabled = true;
                button.dataset.originalText = button.innerText;
                button.innerText = "Processing...";
            }
        });
    });

    // Auto-hide alerts after 4 seconds
    const alerts = document.querySelectorAll(".alert");

    alerts.forEach(function (alert) {
        setTimeout(function () {
            alert.style.opacity = "0";
            alert.style.transition = "opacity 0.4s ease";

            setTimeout(function () {
                alert.remove();
            }, 400);
        }, 4000);
    });
    // Flashcard flip on click
    const flashcard = document.getElementById("flashcardFlip");

    if (flashcard) {
        flashcard.addEventListener("click", function () {
            flashcard.classList.toggle("flipped");
        });
    }
});