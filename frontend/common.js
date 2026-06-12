const Luxmart = (() => {
    const state = {
        token: localStorage.getItem("authToken") || "",
        user: null,
        products: [],
        cart: [],
        wishlist: [],
        orders: [],
        masterData: null
    };

    const PASSWORD_RULES = {
        length: (p) => p.length >= 8,
        letter: (p) => /[A-Za-z]/.test(p),
        number: (p) => /\d/.test(p),
        symbol: (p) => /[^A-Za-z0-9]/.test(p)
    };

    const page = () => document.body.dataset.page || "home";
    const $ = (id) => document.getElementById(id);

    function authHeaders(extra = {}) {
        return state.token ? { ...extra, Authorization: `Bearer ${state.token}` } : extra;
    }

    async function api(path, options = {}) {
        const headers = options.body instanceof FormData
            ? authHeaders(options.headers || {})
            : authHeaders({ "Content-Type": "application/json", ...(options.headers || {}) });

        const response = await fetch(path, { ...options, headers });
        const text = await response.text();
        let data = text;
        try {
            data = text ? JSON.parse(text) : null;
        } catch {
            data = text;
        }

        if (!response.ok) {
            const message = typeof data === "string"
                ? data
                : typeof data === "object" && data !== null
                    ? Object.values(data).flat().join(", ")
                    : "Request failed";
            throw new Error(message);
        }
        return data;
    }

    function showMessage(text, type = "success") {
        const el = $("message");
        if (!el) return;
        el.textContent = text;
        el.classList.toggle("error", type === "error");
        el.classList.remove("hidden");
        clearTimeout(showMessage.timer);
        showMessage.timer = setTimeout(() => el.classList.add("hidden"), 3500);
    }

    function formatMoney(value) {
        return Number(value || 0).toLocaleString(undefined, { style: "currency", currency: "USD" });
    }

    function formatDate(value) {
        return value ? new Date(value).toLocaleString() : "—";
    }

    function escapeHtml(value) {
        return String(value ?? "").replace(/[&<>"']/g, (char) => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        }[char]));
    }

    function isAdmin() {
        return state.user?.role === "ADMIN" || state.user?.role === "DEVELOPER";
    }

    function isMaster() {
        return state.user?.role === "MASTER";
    }

    async function loadProfile() {
        if (!state.token) return;
        try {
            state.user = await api("/users/me");
        } catch {
            localStorage.removeItem("authToken");
            state.token = "";
            state.user = null;
        }
    }

    function renderHeader() {
        const header = $("siteHeader");
        if (!header) return;

        const current = page();
        const signedIn = Boolean(state.token && state.user);

        const links = [
            { href: "/index.html", label: "Home", id: "home" },
            { href: "/cart.html", label: "Cart", id: "cart", auth: true },
            { href: "/wishlist.html", label: "Wishlist", id: "wishlist", auth: true },
            { href: "/orders.html", label: "Orders", id: "orders", auth: true },
            { href: "/admin.html", label: "Admin", id: "admin", role: "ADMIN" },
            { href: "/master.html", label: "Master", id: "master", role: "MASTER" }
        ];

        const navLinks = links
            .filter((link) => {
                if (link.role === "ADMIN") return isAdmin();
                if (link.role === "MASTER") return isMaster();
                return true;
            })
            .map((link) => {
                const active = link.id === current ? " active" : "";
                const locked = link.auth && !signedIn ? " locked" : "";
                return `<a href="${link.href}" class="nav-link${active}${locked}">${link.label}</a>`;
            })
            .join("");

        const authBlock = signedIn
            ? `<span class="user-chip">${state.user.email} <small>${state.user.role}</small></span>
               <button type="button" class="btn btn-secondary btn-small" id="logoutBtn">Logout</button>`
            : `<a href="/auth.html" class="btn btn-primary btn-small">Sign In</a>`;

        header.innerHTML = `
            <a href="/index.html" class="logo"><span class="brand-mark">LM</span> LuxeMart</a>
            <nav class="main-nav">${navLinks}</nav>
            <div class="header-auth">${authBlock}</div>
        `;

        $("logoutBtn")?.addEventListener("click", logout);
    }

    function requireAuth() {
        if (state.token) return true;
        const next = encodeURIComponent(window.location.pathname);
        window.location.href = `/auth.html?next=${next}`;
        return false;
    }

    function requireRole(role, redirect = "/index.html") {
        if (!requireAuth()) return false;
        if (state.user?.role === role || (role === "ADMIN" && isAdmin())) return true;
        showMessage("You do not have access to this page.", "error");
        window.location.href = redirect;
        return false;
    }

    function logout() {
        localStorage.removeItem("authToken");
        state.token = "";
        state.user = null;
        window.location.href = "/index.html";
    }

    async function loadProducts() {
        const searchInput = $("searchInput");
        const keyword = searchInput?.value.trim() || "";
        const path = keyword ? `/products/search?keyword=${encodeURIComponent(keyword)}` : "/products";
        state.products = await api(path);
        renderProducts();
    }

    function renderProducts() {
        const grid = $("productGrid");
        const template = $("productCardTemplate");
        if (!grid || !template) return;

        grid.innerHTML = "";
        if (!state.products.length) {
            grid.innerHTML = `<div class="empty-state">No products found.</div>`;
            return;
        }

        state.products.forEach((product, index) => {
            const node = template.content.cloneNode(true);
            const card = node.querySelector(".product-card");
            const image = node.querySelector(".product-image");
            const fallback = node.querySelector(".image-fallback");
            const qtyInput = node.querySelector(".qty-input");

            card.style.animationDelay = `${Math.min(index * 0.06, 0.5)}s`;
            image.alt = product.name || "Product";
            image.src = product.imageUrl || "/uploads/463e9180-b51f-4b24-bc1e-f4cab47b4238_Pic.jpg";
            image.addEventListener("error", () => {
                image.style.display = "none";
                fallback.style.display = "grid";
            });

            const shopLabel = product.shop?.name ? `${product.shop.name}` : (product.shopName || "Marketplace");
            node.querySelector(".shop-label").textContent = shopLabel;
            node.querySelector(".product-name").textContent = product.name;
            node.querySelector(".product-category").textContent = product.category || "General";
            node.querySelector(".product-description").textContent = product.description;
            node.querySelector(".price").textContent = formatMoney(product.price);
            node.querySelector(".stock-badge").textContent = `${product.stock} in stock`;
            node.querySelector(".stock-badge").classList.toggle("low", Number(product.stock) <= 5);
            qtyInput.max = product.stock;

            node.querySelector(".qty-minus").addEventListener("click", () => {
                qtyInput.value = Math.max(1, Number(qtyInput.value || 1) - 1);
            });
            node.querySelector(".qty-plus").addEventListener("click", () => {
                qtyInput.value = Math.min(Math.max(1, Number(product.stock || 1)), Number(qtyInput.value || 1) + 1);
            });

            node.querySelector(".add-cart").addEventListener("click", () => addToCart(product.id, qtyInput.value));
            node.querySelector(".add-wishlist").addEventListener("click", () => addToWishlist(product.id));
            node.querySelector(".edit-product")?.addEventListener("click", () => {
                sessionStorage.setItem("editProduct", JSON.stringify(product));
                window.location.href = "/admin.html";
            });
            node.querySelector(".delete-product")?.addEventListener("click", () => deleteProduct(product.id));

            document.querySelectorAll(".admin-action").forEach((el) => {
                el.classList.toggle("hidden", !isAdmin());
            });

            grid.appendChild(node);
        });
    }

    async function addToCart(productId, quantity) {
        if (!state.token) {
            window.location.href = "/auth.html?next=/cart.html";
            return;
        }
        try {
            await api("/cart/add", { method: "POST", body: JSON.stringify({ productId, quantity: Number(quantity) }) });
            showMessage("Added to cart.");
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function addToWishlist(productId) {
        if (!state.token) {
            window.location.href = "/auth.html?next=/wishlist.html";
            return;
        }
        try {
            await api("/wishlist", { method: "POST", body: JSON.stringify({ productId }) });
            showMessage("Added to wishlist.");
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function deleteProduct(id) {
        if (!confirm("Delete this product?")) return;
        try {
            await api(`/products/${id}`, { method: "DELETE" });
            showMessage("Product deleted.");
            await loadProducts();
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function loadCart() {
        state.cart = await api("/cart");
        const list = $("cartList");
        const totalEl = $("cartTotal");
        if (!list) return;

        list.innerHTML = "";
        if (!state.cart.length) {
            list.innerHTML = `<div class="empty-state">Your cart is empty. <a href="/index.html">Continue shopping</a></div>`;
            if (totalEl) totalEl.textContent = "";
            return;
        }

        let total = 0;
        state.cart.forEach((item) => {
            const lineTotal = Number(item.product?.price || 0) * Number(item.quantity || 0);
            total += lineTotal;
            const row = document.createElement("article");
            row.className = "list-item";
            row.innerHTML = `
                <div><strong>${escapeHtml(item.product?.name)}</strong><span>${item.quantity} x ${formatMoney(item.product?.price)}</span></div>
                <div class="button-row"><strong>${formatMoney(lineTotal)}</strong><button class="btn btn-danger" type="button">Remove</button></div>`;
            row.querySelector("button").addEventListener("click", async () => {
                await api(`/cart/${item.id}`, { method: "DELETE" });
                showMessage("Removed from cart.");
                loadCart();
            });
            list.appendChild(row);
        });
        if (totalEl) totalEl.textContent = `Total: ${formatMoney(total)}`;
    }

    async function checkout() {
        try {
            await api("/orders/checkout", { method: "POST" });
            showMessage("Order placed!");
            window.location.href = "/orders.html";
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function loadWishlist() {
        state.wishlist = await api("/wishlist");
        const list = $("wishlistList");
        if (!list) return;
        list.innerHTML = "";
        if (!state.wishlist.length) {
            list.innerHTML = `<div class="empty-state">Wishlist is empty.</div>`;
            return;
        }
        state.wishlist.forEach((item) => {
            const row = document.createElement("article");
            row.className = "list-item";
                row.innerHTML = `
                <div><strong>${escapeHtml(item.product?.name)}</strong><span>${formatMoney(item.product?.price)}</span></div>
                <div class="button-row">
                    <button class="btn btn-primary" type="button">Add to cart</button>
                    <button class="btn btn-danger" type="button">Remove</button>
                </div>`;
            const [addBtn, removeBtn] = row.querySelectorAll("button");
            addBtn.addEventListener("click", () => addToCart(item.product?.id, 1));
            removeBtn.addEventListener("click", async () => {
                await api(`/wishlist/${item.id}`, { method: "DELETE" });
                showMessage("Removed from wishlist.");
                loadWishlist();
            });
            list.appendChild(row);
        });
    }

    async function loadOrders() {
        state.orders = await api("/orders/my");
        const list = $("ordersList");
        if (!list) return;
        list.innerHTML = "";
        if (!state.orders.length) {
            list.innerHTML = `<div class="empty-state">No orders yet.</div>`;
            return;
        }
        state.orders.forEach((order) => {
            const card = document.createElement("article");
            card.className = "order-card";
            const items = order.items || [];
            card.innerHTML = `
                <div class="order-header">
                    <div><strong>Order #${order.id}</strong><span>${formatDate(order.orderDate)}</span></div>
                    <span class="status-pill">${escapeHtml(order.status)}</span>
                </div>
                <div class="order-items"></div>
                <div class="order-footer">
                    <div class="total-line">${formatMoney(order.totalPrice)}</div>
                    <button class="btn btn-danger btn-small" type="button">Delete order</button>
                </div>`;
            const itemsEl = card.querySelector(".order-items");
            items.forEach((item) => {
                const row = document.createElement("div");
                row.className = "order-item-row";
                row.innerHTML = `<span>${escapeHtml(item.productName)} x ${item.quantity}</span><strong>${formatMoney(Number(item.price) * Number(item.quantity))}</strong>`;
                itemsEl.appendChild(row);
            });
            card.querySelector("button").addEventListener("click", async () => {
                if (!confirm(`Delete order #${order.id}? Next order ID resets when all orders are deleted.`)) return;
                try {
                    await api(`/orders/${order.id}`, { method: "DELETE" });
                    showMessage("Order deleted.");
                    loadOrders();
                } catch (error) {
                    showMessage(error.message, "error");
                }
            });
            list.appendChild(card);
        });
    }

    function evaluatePassword(password) {
        const results = {};
        Object.entries(PASSWORD_RULES).forEach(([key, test]) => { results[key] = test(password); });
        return { results, valid: Object.values(results).every(Boolean) };
    }

    function updatePasswordUi() {
        const input = $("registerPassword");
        if (!input) return;
        const { results, valid } = evaluatePassword(input.value);
        $("passwordRules")?.querySelectorAll("li").forEach((item) => {
            const passed = results[item.dataset.rule];
            item.classList.toggle("valid", passed);
            item.classList.toggle("invalid", !passed);
        });
        if ($("registerSubmitBtn")) $("registerSubmitBtn").disabled = !valid;
    }

    function generateStrongPassword() {
        const lower = "abcdefghijkmnopqrstuvwxyz";
        const upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        const digits = "23456789";
        const symbols = "!@#$%&*?";
        const pick = (chars) => chars[Math.floor(Math.random() * chars.length)];
        const chars = [pick(lower), pick(upper), pick(digits), pick(symbols)];
        const all = lower + upper + digits + symbols;
        while (chars.length < 14) chars.push(pick(all));
        for (let i = chars.length - 1; i > 0; i--) {
            const j = Math.floor(Math.random() * (i + 1));
            [chars[i], chars[j]] = [chars[j], chars[i]];
        }
        return chars.join("");
    }

    async function login(event) {
        event.preventDefault();
        try {
            const response = await api("/auth/login", {
                method: "POST",
                body: JSON.stringify({
                    email: $("loginEmail").value.trim(),
                    password: $("loginPassword").value
                })
            });
            state.token = response.token;
            localStorage.setItem("authToken", state.token);
            state.user = { email: response.email, role: response.role };
            await loadProfile();
            const params = new URLSearchParams(window.location.search);
            let next = params.get("next") || "/index.html";
            if (isMaster()) next = "/master.html";
            else if (isAdmin() && next === "/index.html") next = "/admin.html";
            window.location.href = next;
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function register(event) {
        event.preventDefault();
        const password = $("registerPassword").value;
        const role = document.querySelector('input[name="registerRole"]:checked')?.value || "USER";

        if (!evaluatePassword(password).valid) {
            showMessage("Please meet all password requirements.", "error");
            return;
        }

        const payload = {
            email: $("registerEmail").value.trim(),
            password,
            role
        };

        if (role === "ADMIN") {
            payload.shopName = $("shopName")?.value.trim() || "";
            payload.shopCategory = $("shopCategory")?.value.trim() || "";
        }

        try {
            const response = await api("/auth/register", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            const extra = response.shopName ? ` Shop "${response.shopName}" created.` : "";
            showMessage(`Registered as ${response.role}.${extra} Please sign in.`);
            toggleAuthMode("login");
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    function updateShopFieldsVisibility() {
        const role = document.querySelector('input[name="registerRole"]:checked')?.value;
        const shopFields = $("shopFields");
        if (!shopFields) return;
        const isAdmin = role === "ADMIN";
        shopFields.classList.toggle("hidden", !isAdmin);
        $("shopName")?.toggleAttribute("required", isAdmin);
        $("shopCategory")?.toggleAttribute("required", isAdmin);
    }

    function toggleAuthMode(mode) {
        const isLogin = mode === "login";
        $("loginTab")?.classList.toggle("active", isLogin);
        $("registerTab")?.classList.toggle("active", !isLogin);
        $("loginForm")?.classList.toggle("hidden", !isLogin);
        $("registerForm")?.classList.toggle("hidden", isLogin);
        if (!isLogin) {
            updatePasswordUi();
            updateShopFieldsVisibility();
        }
    }

    async function loadShops() {
        const grid = $("shopGrid");
        if (!grid) return;

        try {
            const shops = await api("/shops");
            grid.innerHTML = "";
            if (!shops.length) {
                grid.innerHTML = `<div class="empty-state">No shops yet. Register as a store admin to open the first shop.</div>`;
                return;
            }
            shops.forEach((shop) => {
                const card = document.createElement("article");
                card.className = "shop-card card-hover";
                card.innerHTML = `
                    <div class="shop-logo">
                        <i class="fas fa-store"></i>
                    </div>
                    <h3 class="shop-name">${escapeHtml(shop.name)}</h3>
                    <p class="shop-category">${escapeHtml(shop.category)}</p>
                    <button class="btn btn-secondary btn-small" type="button">View Products</button>`;
                card.querySelector("button").addEventListener("click", async () => {
                    state.products = await api(`/products/shop/${shop.id}`);
                    renderProducts();
                    document.getElementById("products")?.scrollIntoView({ behavior: "smooth" });
                    showMessage(`Showing products from ${shop.name}.`);
                });
                grid.appendChild(card);
            });
        } catch (error) {
            grid.innerHTML = `<div class="empty-state">${escapeHtml(error.message)}</div>`;
        }
    }

    function initHome() {
        $("refreshBtn")?.addEventListener("click", () => {
            loadProducts();
            loadShops();
        });
        $("searchInput")?.addEventListener("input", () => {
            clearTimeout(initHome.searchTimer);
            initHome.searchTimer = setTimeout(loadProducts, 250);
        });
        loadShops().catch(() => {});
        loadProducts().catch((e) => showMessage(e.message, "error"));
        if (state.token && $("heroSection")) $("heroSection").classList.add("hidden");
    }

    function initAuth() {
        if (state.token) {
            const params = new URLSearchParams(window.location.search);
            window.location.href = params.get("next") || "/index.html";
            return;
        }
        $("loginTab")?.addEventListener("click", () => toggleAuthMode("login"));
        $("registerTab")?.addEventListener("click", () => toggleAuthMode("register"));
        $("loginForm")?.addEventListener("submit", login);
        $("registerForm")?.addEventListener("submit", register);
        $("registerPassword")?.addEventListener("input", updatePasswordUi);
        $("suggestPasswordBtn")?.addEventListener("click", () => {
            $("registerPassword").value = generateStrongPassword();
            $("registerPassword").type = "text";
            updatePasswordUi();
        });
        $("toggleRegisterPassword")?.addEventListener("click", () => {
            const input = $("registerPassword");
            input.type = input.type === "password" ? "text" : "password";
        });
        $("toggleLoginPassword")?.addEventListener("click", () => {
            const input = $("loginPassword");
            input.type = input.type === "password" ? "text" : "password";
        });
        document.querySelectorAll('input[name="registerRole"]').forEach((radio) => {
            radio.addEventListener("change", updateShopFieldsVisibility);
        });
        updatePasswordUi();
        updateShopFieldsVisibility();
    }

    function productPayloadFromForm() {
        return {
            name: $("productName").value.trim(),
            category: $("productCategory").value.trim(),
            description: $("productDescription").value.trim(),
            price: Number($("productPrice").value),
            stock: Number($("productStock").value),
            imageUrl: $("productImageUrl").value.trim()
        };
    }

    async function saveProduct(event) {
        event.preventDefault();
        const id = $("productId").value;
        const path = id ? `/products/${id}` : "/products";
        try {
            await api(path, { method: id ? "PUT" : "POST", body: JSON.stringify(productPayloadFromForm()) });
            showMessage(id ? "Product updated." : "Product added.");
            $("productForm").reset();
            $("productId").value = "";
            $("productFormTitle").textContent = "Add Product";
            sessionStorage.removeItem("editProduct");
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function uploadProduct(event) {
        event.preventDefault();
        const formData = new FormData();
        formData.append("name", $("uploadName").value.trim());
        formData.append("category", $("uploadCategory").value.trim());
        formData.append("description", $("uploadDescription").value.trim());
        formData.append("price", $("uploadPrice").value);
        formData.append("stock", $("uploadStock").value);
        formData.append("image", $("uploadImage").files[0]);
        try {
            await api("/products/upload", { method: "POST", body: formData });
            showMessage("Product uploaded.");
            $("uploadForm").reset();
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    function initCart() {
        if (!requireAuth()) return;
        $("checkoutBtn")?.addEventListener("click", checkout);
        loadCart().catch((e) => showMessage(e.message, "error"));
    }

    function initWishlist() {
        if (!requireAuth()) return;
        loadWishlist().catch((e) => showMessage(e.message, "error"));
    }

    function initOrders() {
        if (!requireAuth()) return;
        loadOrders().catch((e) => showMessage(e.message, "error"));
    }

    function initAdmin() {
        if (!requireAuth() || !isAdmin()) {
            if (state.token) window.location.href = "/index.html";
            return;
        }
        const edit = sessionStorage.getItem("editProduct");
        if (edit) {
            const product = JSON.parse(edit);
            $("productId").value = product.id;
            $("productName").value = product.name || "";
            $("productCategory").value = product.category || "";
            $("productDescription").value = product.description || "";
            $("productPrice").value = product.price || "";
            $("productStock").value = product.stock || "";
            $("productImageUrl").value = product.imageUrl || "";
            $("productFormTitle").textContent = "Edit Product";
        }
        $("productForm")?.addEventListener("submit", saveProduct);
        $("uploadForm")?.addEventListener("submit", uploadProduct);
        $("clearProductFormBtn")?.addEventListener("click", () => {
            $("productForm").reset();
            $("productId").value = "";
            sessionStorage.removeItem("editProduct");
        });
    }

    function initMaster() {
        if (!requireAuth() || !isMaster()) {
            if (state.token) window.location.href = "/index.html";
            return;
        }
        $("refreshMasterBtn")?.addEventListener("click", loadMasterData);
        loadMasterData().catch((e) => showMessage(e.message, "error"));
    }

    function initMasterAdmin() {
        if (!requireAuth() || !isMaster()) {
            if (state.token) window.location.href = "/index.html";
            return;
        }
        setupMasterTabs();
        loadMasterDashboard();
        setupMasterEventListeners();
    }

    function setupMasterTabs() {
        document.querySelectorAll(".nav-item[data-tab]").forEach(item => {
            item.addEventListener("click", (e) => {
                e.preventDefault();
                const tabName = item.dataset.tab;
                document.querySelectorAll(".tab-content").forEach(tab => tab.classList.remove("active"));
                document.querySelectorAll(".nav-item").forEach(n => n.classList.remove("active"));
                $(tabName)?.classList.add("active");
                item.classList.add("active");

                if (tabName === "users") loadMasterUsers();
                if (tabName === "shops") loadMasterShops();
                if (tabName === "statistics") loadMasterStatistics();
            });
        });
    }

    async function loadMasterDashboard() {
        try {
            const data = await api("/master-admin/dashboard");
            $("dashTotalUsers").textContent = data.totalUsers || "0";
            $("dashActiveShops").textContent = data.activeShops || "0";
            $("dashTotalProducts").textContent = data.totalProducts || "0";
            $("dashAdmins").textContent = data.admins || "0";
            $("dashDevelopers").textContent = data.developers || "0";
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function loadMasterUsers() {
        try {
            const users = await api("/master-admin/users");
            const tbody = $("usersTableBody");
            tbody.innerHTML = users.length ? "" : `<tr><td colspan="7" class="text-center">No users found</td></tr>`;

            users.forEach(user => {
                const row = document.createElement("tr");
                const email = document.createElement("td");
                email.innerHTML = `<strong>${escapeHtml(user.email)}</strong>`;
                const role = document.createElement("td");
                role.innerHTML = `<span class="badge badge-${escapeHtml(String(user.role || "").toLowerCase())}">${escapeHtml(user.role)}</span>`;
                const status = document.createElement("td");
                status.innerHTML = `<span class="badge badge-${escapeHtml(String(user.status || "").toLowerCase())}">${escapeHtml(user.status)}</span>`;
                const name = document.createElement("td");
                name.textContent = `${user.firstName || ""} ${user.lastName || ""}`.trim();
                const phone = document.createElement("td");
                phone.textContent = user.phone || "-";
                const createdAt = document.createElement("td");
                createdAt.textContent = formatDate(user.createdAt);
                const actions = document.createElement("td");
                const editButton = document.createElement("button");
                editButton.className = "icon-btn";
                editButton.type = "button";
                editButton.setAttribute("aria-label", `Edit ${user.email}`);
                editButton.innerHTML = `<i class="fas fa-edit"></i>`;
                editButton.addEventListener("click", () => Luxmart.editUser(user.id, user.email, user.role, user.status, user.firstName, user.lastName, user.phone));
                actions.appendChild(editButton);

                row.append(email, role, status, name, phone, createdAt, actions);
                tbody.appendChild(row);
            });
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function loadMasterShops() {
        try {
            const shops = await api("/master-admin/shops");
            const tbody = $("shopsTableBody");
            tbody.innerHTML = shops.length ? "" : `<tr><td colspan="6" class="text-center">No shops found</td></tr>`;

            shops.forEach(shop => {
                const row = document.createElement("tr");
                const name = document.createElement("td");
                name.innerHTML = `<strong>${escapeHtml(shop.name)}</strong>`;
                const category = document.createElement("td");
                category.textContent = shop.category;
                const owner = document.createElement("td");
                owner.textContent = shop.owner || "-";
                const status = document.createElement("td");
                status.innerHTML = `<span class="badge badge-${escapeHtml(String(shop.status || "").toLowerCase())}">${escapeHtml(shop.status)}</span>`;
                const createdAt = document.createElement("td");
                createdAt.textContent = formatDate(shop.createdAt);
                const actions = document.createElement("td");
                const editButton = document.createElement("button");
                editButton.className = "icon-btn";
                editButton.type = "button";
                editButton.setAttribute("aria-label", `Edit ${shop.name}`);
                editButton.innerHTML = `<i class="fas fa-edit"></i>`;
                editButton.addEventListener("click", () => Luxmart.editShop(shop.id, shop.name, shop.category, shop.status, shop.description, shop.owner));
                actions.appendChild(editButton);

                row.append(name, category, owner, status, createdAt, actions);
                tbody.appendChild(row);
            });
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    async function loadMasterStatistics() {
        try {
            const stats = await api("/master-admin/stats");
            $("statTotalUsers").textContent = stats.total_users || "0";
            $("statAdmins").textContent = stats.admins || "0";
            $("statDevelopers").textContent = stats.developers || "0";
            $("statRegularUsers").textContent = stats.regular_users || "0";
            $("statTotalShops").textContent = stats.total_shops || "0";
            $("statActiveShops").textContent = stats.active_shops || "0";
            $("statSuspendedShops").textContent = stats.suspended_shops || "0";
            $("statTotalProducts").textContent = stats.total_products || "0";
        } catch (error) {
            showMessage(error.message, "error");
        }
    }

    function setupMasterEventListeners() {
        // User edit form
        const userEditForm = $("userEditForm");
        if (userEditForm) {
            userEditForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                const userId = $("editUserId").value;
                const updates = {
                    role: $("editUserRole").value,
                    status: $("editUserStatus").value,
                    firstName: $("editUserFirstName").value,
                    lastName: $("editUserLastName").value,
                    phone: $("editUserPhone").value
                };
                try {
                    await api(`/master-admin/users/${userId}`, {
                        method: "PUT",
                        body: JSON.stringify(updates)
                    });
                    showMessage("User updated successfully");
                    $("userEditModal").classList.add("hidden");
                    loadMasterUsers();
                } catch (error) {
                    showMessage(error.message, "error");
                }
            });
        }

        // Shop edit form
        const shopEditForm = $("shopEditForm");
        if (shopEditForm) {
            shopEditForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                const shopId = $("editShopId").value;
                const updates = {
                    name: $("editShopName").value,
                    category: $("editShopCategory").value,
                    status: $("editShopStatus").value,
                    description: $("editShopDescription").value,
                    ownerEmail: $("editShopOwnerEmail").value
                };
                try {
                    await api(`/master-admin/shops/${shopId}`, {
                        method: "PUT",
                        body: JSON.stringify(updates)
                    });
                    showMessage("Shop updated successfully");
                    $("shopEditModal").classList.add("hidden");
                    loadMasterShops();
                } catch (error) {
                    showMessage(error.message, "error");
                }
            });
        }

        // Delete shop button
        const deleteShopBtn = $("deleteShopBtn");
        if (deleteShopBtn) {
            deleteShopBtn.addEventListener("click", async () => {
                if (!confirm("Are you sure you want to delete this shop and all its products?")) return;
                const shopId = $("editShopId").value;
                try {
                    await api(`/master-admin/shops/${shopId}`, { method: "DELETE" });
                    showMessage("Shop deleted successfully");
                    $("shopEditModal").classList.add("hidden");
                    loadMasterShops();
                } catch (error) {
                    showMessage(error.message, "error");
                }
            });
        }

        // Reset data button
        const resetDataBtn = $("resetDataBtn");
        if (resetDataBtn) {
            resetDataBtn.addEventListener("click", async () => {
                if (!confirm("WARNING: This will delete ALL products, users, and shops (except master admin). Continue?")) return;
                try {
                    await api("/master-admin/reset-data?confirm=true", { method: "POST" });
                    showMessage("All data has been reset!");
                    loadMasterDashboard();
                    if (Luxmart.state.user && Luxmart.state.user.role !== "MASTER") {
                        Luxmart.logout();
                    } else {
                        loadMasterUsers();
                        loadMasterShops();
                    }
                } catch (error) {
                    showMessage(error.message, "error");
                }
            });
        }

        // Create shop form
        const createShopForm = $("createShopForm");
        if (createShopForm) {
            createShopForm.addEventListener("submit", async (e) => {
                e.preventDefault();
                const payload = {
                    name: $("createShopName").value.trim(),
                    category: $("createShopCategory").value.trim(),
                    ownerEmail: $("createShopOwnerEmail").value.trim(),
                    description: $("createShopDescription").value.trim()
                };
                try {
                    await api("/master-admin/shops", {
                        method: "POST",
                        body: JSON.stringify(payload)
                    });
                    showMessage("Shop created successfully");
                    createShopForm.reset();
                    loadMasterShops();
                    loadMasterDashboard();
                } catch (error) {
                    showMessage(error.message, "error");
                }
            });
        }
    }

    // Expose shortcut functions for onclick handlers
    window.Luxmart = window.Luxmart || {};
    Luxmart.editUser = function(id, email, role, status, firstName, lastName, phone) {
        $("editUserId").value = id;
        $("editUserEmail").value = email;
        $("editUserRole").value = role;
        $("editUserStatus").value = status;
        $("editUserFirstName").value = firstName;
        $("editUserLastName").value = lastName;
        $("editUserPhone").value = phone;
        $("userEditModal").classList.remove("hidden");
    };

    Luxmart.editShop = function(id, name, category, status, description, ownerEmail) {
        $("editShopId").value = id;
        $("editShopName").value = name;
        $("editShopCategory").value = category;
        $("editShopStatus").value = status;
        $("editShopDescription").value = description;
        $("editShopOwnerEmail").value = ownerEmail || "";
        $("shopEditModal").classList.remove("hidden");
    };

    async function init() {
        await loadProfile();
        renderHeader();

        switch (page()) {
            case "home": initHome(); break;
            case "auth": initAuth(); break;
            case "cart": initCart(); break;
            case "wishlist": initWishlist(); break;
            case "orders": initOrders(); break;
            case "admin": initAdmin(); break;
            case "master": initMaster(); break;
            default: break;
        }
    }

    document.addEventListener("DOMContentLoaded", init);
    window.Luxmart = window.Luxmart || {};
    Object.assign(window.Luxmart, {
        state,
        isAdmin,
        isMaster,
        showMessage,
        formatMoney,
        formatDate,
        requireAuth,
        requireRole,
        initMasterAdmin,
        editUser: function() {},
        editShop: function() {}
    });
})();
