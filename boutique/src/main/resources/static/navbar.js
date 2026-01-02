// navbar.js
function getCurrentUser() {
    try {
        return JSON.parse(localStorage.getItem("currentUser")) ||
               JSON.parse(sessionStorage.getItem("currentUser"));
    } catch (e) {
        return null;
    }
}

// Build navbar and show username when logged in
document.addEventListener("DOMContentLoaded", () => {
    const menu = document.querySelector(".desktop-menu");
    if (!menu) return;

    const currentUser = getCurrentUser();
    const isIndex = window.location.pathname.endsWith("index.html") || window.location.pathname === "/";

    if (currentUser) {
        menu.innerHTML = `
            <a href="/index.html">Home</a>
            <div class="dropdown">
                <a href="#">Categories ▾</a>
                <div class="dropdown-menu">
                    <a href="/kids.html">Kids</a>
                    <a href="/kurtis.html">Kurtis</a>
                    <a href="/sarees.html">Sarees</a>
                </div>
            </div>
            <a href="/about.html">About</a>
            <div class="dropdown">
                <a href="#">${currentUser.username}</a>
                <div class="dropdown-menu">
                    <a href="profile.html">Profile</a>
                    <a href="tracker.html">My Orders</a>
                    <a href="#" onclick="logout()">Logout</a>
                </div>
            </div>
            <a href="/cart.html">
                <div class="cart-icon-container">
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24"
                         viewBox="0 0 24 24" fill="none" stroke="currentColor"
                         stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="9" cy="21" r="1"></circle>
                        <circle cx="20" cy="21" r="1"></circle>
                        <path d="M1 1h4l2.68 12.89a2 2 0 0 0 2 1.11h11.42a2 2 0 0 0 2-1.11L23 6H6"></path>
                    </svg>
                    ${isIndex ? "" : '<span id="cart-count" class="cart-count">0</span>'}
                </div>
            </a>
        `;
    } else {
        menu.innerHTML = `
            <a href="/index.html">Home</a>
            <div class="dropdown">
                <a href="#">Categories ▾</a>
                <div class="dropdown-menu">
                    <a href="/kids.html">Kids</a>
                    <a href="/kurtis.html">Kurtis</a>
                    <a href="/sarees.html">Sarees</a>
                </div>
            </div>
            <a href="/about.html">About</a>
            <a href="/login.html">Login</a>
            <a href="/signup.html">Sign Up</a>
        `;
    }

    // ----- Add dropdown hover behavior AFTER menu is rendered -----
    const dropdowns = document.querySelectorAll(".dropdown");
    dropdowns.forEach(dd => {
        const menu = dd.querySelector(".dropdown-menu");
        let timeout;

        dd.addEventListener("mouseenter", () => {
            clearTimeout(timeout);
            menu.classList.add("show");
        });

        dd.addEventListener("mouseleave", () => {
            timeout = setTimeout(() => menu.classList.remove("show"), 1000);
        });

        menu.addEventListener("mouseenter", () => {
            clearTimeout(timeout);
            menu.classList.add("show");
        });

        menu.addEventListener("mouseleave", () => {
            timeout = setTimeout(() => menu.classList.remove("show"), 1000);
        });
    });

    if (!isIndex) updateCartCount();
});




function logout() {
    localStorage.removeItem("currentUser");
    sessionStorage.removeItem("currentUser");
    window.location.href = "index.html";
}

async function updateCartCount() {
    const currentUser = JSON.parse(localStorage.getItem("currentUser"));
    if (!currentUser || !currentUser.id) return;

    try {
        const res = await fetch(`http://localhost:8080/api/cart/${currentUser.id}`);
        if (!res.ok) throw new Error("Failed to fetch cart count");

        const cartItems = await res.json();
        const totalCount = cartItems.reduce((sum, item) => sum + item.quantity, 0);

        const cartCountEl = document.getElementById("cart-count");
        if (cartCountEl) cartCountEl.textContent = totalCount;

    } catch (err) {
        console.error("Error updating cart count:", err);
    }
}


window.addEventListener("storage", (e) => {
    if (!e.key) return;
    if (e.key === "currentUser" || e.key.startsWith("cart_")) {
        const menu = document.querySelector(".desktop-menu");
        if (menu) {
            menu.innerHTML = "";
            setTimeout(() => {
                document.dispatchEvent(new Event("DOMContentLoaded"));
            }, 10);
        }
    }
});



