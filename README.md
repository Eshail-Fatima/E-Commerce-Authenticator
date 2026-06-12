# LuxeMart E-Commerce Platform

A comprehensive multi-role e-commerce system with Master Admin control, shop management, and complete role-based access control. Built with Spring Boot (Java 17) and modern frontend technologies.

## 🎯 Key Features

### ✅ Multi-Role System
- **Master Admin** - System administrator with complete control
- **Shop Admin** - Store owners who manage their own shops and products
- **Developer** - System developers for platform maintenance
- **Customer** - Regular shoppers

### ✅ Master Admin Dashboard
- Dashboard with system statistics
- User management (view, edit roles, modify status)
- Shop management (approve, suspend, delete shops)
- System-wide analytics and statistics
- Data reset functionality (clear products/shops while preserving master)

### ✅ Modern UI/UX
- Font Awesome icons throughout (no emojis)
- Responsive layout
- Smooth animations and transitions
- Comprehensive admin panels with tables
- Modal dialogs for editing

### ✅ Shop Management
- Create shops during admin registration
- View, edit, and manage shops
- Shop status tracking (ACTIVE, INACTIVE, SUSPENDED)
- Shop categories and descriptions
- Product management per shop

### ✅ Product Management
- Upload products with images
- Edit/delete products (shop admins only)
- Product categories and inventory tracking
- Stock level indicators
- Product reviews and ratings

## 📁 Project Structure

```
ecommerce-auth/
├── backend/                    # Spring Boot API (Java 17, Maven)
│   ├── pom.xml
│   ├── src/main/java/com/example/ecommerceauth/
│   │   ├── controller/         # REST endpoints
│   │   │   ├── AuthController.java
│   │   │   ├── ProductController.java
│   │   │   ├── ShopController.java
│   │   │   ├── UserController.java
│   │   │   ├── CartController.java
│   │   │   ├── OrderController.java
│   │   │   └── MasterAdminController.java (NEW)
│   │   ├── entity/             # Database models
│   │   │   ├── User.java (enhanced)
│   │   │   ├── Shop.java (enhanced)
│   │   │   ├── Product.java
│   │   │   ├── Order.java
│   │   │   └── ...
│   │   ├── repository/         # Data access
│   │   └── service/            # Business logic
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── static/             # Web files
│   └── uploads/                # Product images
└── frontend/                   # Modern HTML/CSS/JS (mirrored to static/)
    ├── index.html (redesigned)
    ├── admin.html (enhanced)
    ├── master.html (NEW - Master Admin Dashboard)
   ├── auth.html (role selection removed; self-registration is USER only)
   ├── cart.html
    ├── wishlist.html
    ├── orders.html
    ├── common.js (enhanced with Master Admin logic)
    └── styles.css (extensive Master Admin styles)
```

## 🚀 Getting Started

### Prerequisites
- Java 17+
- MySQL 8.0+
- Maven 3.6+
- Modern web browser

### Installation & Setup

1. **Clone/Extract Project**
   ```bash
   cd ecommerce-auth
   ```

2. **Create MySQL Database**
   ```sql
   CREATE DATABASE ecommerce_auth;
   ```

3. **Configure Backend** (`backend/src/main/resources/application.properties` or environment variables)
   ```properties
   # Optional: defaults are local MySQL root/baqi1001. Override for your environment.
   DB_URL=jdbc:mysql://localhost:3306/ecommerce_auth
   DB_USERNAME=root
   DB_PASSWORD=baqi1001
   JWT_SECRET=generate-a-long-random-secret-with-at-least-32-characters
   # Optional for local dev only; replace in production.
   # JWT_SECRET=dev-local-secret-change-me-12345678901234567890
   MASTER_EMAIL=master@store.com
   MASTER_PASSWORD=generate-a-strong-unique-password
   DATA_RESET_ENABLED=false
   ```

4. **Build & Run Backend**
   ```bash
   cd backend
   ./mvnw clean install
   ./mvnw spring-boot:run
   ```

5. **Access Application**
   - Open http://localhost:8080/
   - Master Admin email defaults to `master@store.com`; set `MASTER_PASSWORD` to a strong unique password before first run.

## 👥 User Roles & Permissions

### Master Admin (`/master.html`)
- ✅ View all users and shops
- ✅ Edit user roles (USER, ADMIN, DEVELOPER)
- ✅ Manage user status (ACTIVE, INACTIVE, SUSPENDED)
- ✅ Manage shop status and information
- ✅ Delete shops and associated products
- ✅ View system statistics and analytics
- ✅ Reset all products/shops (keep master admin)

### Shop Admin (`/admin.html`)
- ✅ Add/Edit/Delete own products
- ✅ Manage inventory and pricing
- ✅ Upload product images
- ✅ View shop statistics (via master)

### Developer
- ✅ System access for maintenance
- ✅ Can be assigned by Master Admin

### Customer (User)
- ✅ Browse all shops and products
- ✅ Add items to cart
- ✅ Create wishlist
- ✅ Place orders
- ✅ View order history

## 🔐 Authentication & Security

- JWT-based authentication
- Role-based access control (RBAC)
- Password validation with strength requirements
  - Minimum 8 characters
  - At least one letter
  - At least one number
  - At least one symbol
- Secure password encoding (BCrypt)
- Protected endpoints with `@PreAuthorize`

## 📊 API Endpoints

### Authentication
- `POST /auth/register` - Register new user
- `POST /auth/login` - User login
- `GET /auth/profile` - Get profile info

### Master Admin
- `GET /master-admin/dashboard` - Dashboard stats
- `GET /master-admin/users` - List all users
- `PUT /master-admin/users/{id}` - Update user
- `GET /master-admin/shops` - List all shops
- `PUT /master-admin/shops/{id}` - Update shop
- `DELETE /master-admin/shops/{id}` - Delete shop
- `POST /master-admin/reset-data` - Reset products/shops
- `GET /master-admin/stats` - System statistics

### Products
- `GET /products` - List all products
- `POST /products` - Create product (admin)
- `PUT /products/{id}` - Update product (admin)
- `DELETE /products/{id}` - Delete product (admin)
- `GET /products/search?keyword=...` - Search products

### Shops
- `GET /shops` - List all shops
- `GET /shops/{id}` - Get shop details

### Users
- `GET /users/me` - Current user profile
- `GET /users/all` - All users (master only)

### Cart & Orders
- `POST /cart/add` - Add to cart
- `GET /cart` - View cart
- `DELETE /cart/{id}` - Remove from cart
- `POST /orders/checkout` - Place order
- `GET /orders/my` - User's orders

## 🎨 UI/UX Improvements

### Design Enhancements
- ✨ Modern gradient backgrounds
- ✨ Professional color scheme (gold accents)
- ✨ Smooth hover effects and transitions
- ✨ Icons instead of emojis (Font Awesome 6.4.0)
- ✨ Responsive grid layouts
- ✨ Beautiful stat cards with icons
- ✨ Professional admin tables

### New Components
- 📊 Master Admin Dashboard with statistics
- 🛠️ User/Shop management tables
- 📋 Modal dialogs for editing
- 🎯 Role-based UI visibility
- 📱 Mobile-responsive design

## 📝 Admin Features

### Master Admin Dashboard
```
Dashboard Tab:
- Total Users count
- Active Shops count
- Total Products count
- Admins count
- Developers count

User Management Tab:
- Search users
- Edit user roles and status
- View user details
- Change email, name, phone

Shop Management Tab:
- Search shops
- Edit shop information
- Change shop status
- Delete shops

Statistics Tab:
- User distribution breakdown
- Shop analytics
- Product statistics
```

## 💾 Data Management

### Reset Data
Master Admin can reset all products and shops while preserving:
- Master admin account
- All users (roles unchanged)
- System configuration

Access from Master Admin Dashboard:
```
Master Control → Reset Data
```

## 🔄 Database Schema (Enhanced)

### Users Table
```sql
- id (PK)
- email (UNIQUE)
- password (hashed)
- role (USER, ADMIN, DEVELOPER, MASTER)
- status (ACTIVE, INACTIVE, SUSPENDED)
- firstName
- lastName
- phone
- createdAt
```

### Shops Table
```sql
- id (PK)
- name (UNIQUE)
- category
- owner_id (FK → Users)
- status (ACTIVE, INACTIVE, SUSPENDED)
- description
- logo
- createdAt
```

### Products Table
```sql
- id (PK)
- name
- description
- category
- price
- stock
- imageUrl
- shop_id (FK → Shops)
```

## 🚦 Configuration

### Application Properties
| Property | Default | Description |
|----------|---------|-------------|
| `app.data.reset-on-startup` | `false` | Reset data on startup |
| `app.master.email` | `master@store.com` | Master admin email |
| `app.master.password` | `Master@12345!` | Master admin password |
| `spring.datasource.url` | `localhost:3306/ecommerce_auth` | Database URL |

### File Upload Settings
- Max file size: 10MB
- Supported formats: Images (jpg, png, gif, etc.)
- Upload directory: `backend/uploads/`

## 🎯 Usage Examples

### Register Shop Admin
1. Click "Sign In" → "Register"
2. Select "Store Admin" role
3. Enter shop name and product category
4. Create account
5. Shop automatically created

### Add Product (as Shop Admin)
1. Login as Shop Admin
2. Go to Admin panel
3. Fill product details
4. Upload image or provide URL
5. Click Save

### Manage Users (as Master Admin)
1. Login as Master Admin
2. Go to users@localhost:8080/master.html
3. Search or browse users
4. Click edit icon
5. Change role, status, or details
6. Save changes

### Reset All Data (as Master Admin)
1. Go to Master Admin Dashboard
2. Click "Reset Data" in sidebar
3. Confirm warning
4. All products/shops deleted (users preserved)

## 📱 Responsive Design

- ✅ Desktop (1200px+)
- ✅ Tablet (768px - 1199px)
- ✅ Mobile (< 768px)

## 🔒 Security Notes

- All passwords are hashed with BCrypt
- JWT tokens expire based on configuration
- Master admin role cannot be changed
- Shop deletion cascades product deletion
- User status controls access

## 🛠️ Development Notes

### File Changes
- **Frontend**: Updated all HTML files with Font Awesome icons
- **CSS**: Added 400+ lines for Master Admin dashboard styling
- **JavaScript**: Added Master Admin management functions
- **Backend**: Added MasterAdminController with 6 new endpoints
- **Entities**: Enhanced User and Shop with status fields

### Build & Deploy
```bash
# Full build
cd backend && ./mvnw clean package

# Run with custom master credentials
java -Dapp.master.email=admin@company.com \
     -Dapp.master.password=SecurePass123! \
     -jar target/ecommerce-auth-0.0.1-SNAPSHOT.jar
```

## 📚 Additional Resources

- Spring Boot Docs: https://spring.io/projects/spring-boot
- Font Awesome: https://fontawesome.com/icons
- MySQL: https://www.mysql.com/
- JWT Auth: https://jwt.io/

## 📄 License

This project is for educational purposes.

---

**Last Updated**: June 11, 2026
**Version**: 2.0 (Master Admin & Complete Redesign)

