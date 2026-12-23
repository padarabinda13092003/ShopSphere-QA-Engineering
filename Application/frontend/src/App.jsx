import { useEffect, useMemo, useState } from "react";
import {
  BrowserRouter,
  Routes,
  Route,
  useNavigate,
} from "react-router-dom";
import axios from "axios";
import {
  ShoppingCart,
  Search,
  X,
  Plus,
  Minus,
  Trash2,
  ArrowRight,
  Package,
  ShieldCheck,
  Truck,
  Headphones,
  Star,
  UserCircle,
  LogOut,
} from "lucide-react";

import "./App.css";
import Checkout from "./pages/Checkout";
import Login from "./pages/Login";
import Register from "./pages/Register";
import UserDashboard from "./pages/UserDashboard";

const API_URL = "http://localhost:5000/api/products";
const CART_API_URL = "http://localhost:5000/api/cart";

function App() {
  return (
    <BrowserRouter>
      <AppRoutes />
    </BrowserRouter>
  );
}

function AppRoutes() {
  const [cart, setCart] = useState([]);
  const navigate = useNavigate();

  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("shopsphereUser")) || null;
    } catch {
      return null;
    }
  });

  useEffect(() => {
    const syncUser = () => {
      try {
        const savedUser = localStorage.getItem("shopsphereUser");
        setUser(savedUser ? JSON.parse(savedUser) : null);
      } catch {
        setUser(null);
      }
    };

    window.addEventListener("shopsphere-auth-change", syncUser);

    return () => {
      window.removeEventListener("shopsphere-auth-change", syncUser);
    };
  }, []);

  const cartCount = cart.reduce(
    (total, item) => total + item.quantity,
    0
  );

  const cartTotal = cart.reduce(
    (total, item) => total + Number(item.price) * item.quantity,
    0
  );

  const addToCart = (product) => {
    setCart((previousCart) => {
      const existing = previousCart.find(
        (item) => item.id === product.id
      );

      if (existing) {
        return previousCart.map((item) =>
          item.id === product.id
            ? { ...item, quantity: item.quantity + 1 }
            : item
        );
      }

      return [...previousCart, { ...product, quantity: 1 }];
    });
  };

  const updateCartQuantity = (productId, change) => {
    setCart((previousCart) =>
      previousCart
        .map((item) =>
          item.id === productId
            ? { ...item, quantity: item.quantity + change }
            : item
        )
        .filter((item) => item.quantity > 0)
    );
  };

  const removeFromCart = (productId) => {
    setCart((previousCart) =>
      previousCart.filter((item) => item.id !== productId)
    );
  };

  const handleLogout = () => {
    localStorage.removeItem("shopsphereToken");
    localStorage.removeItem("shopsphereUser");

    window.dispatchEvent(
      new Event("shopsphere-auth-change")
    );

    alert("You have been logged out successfully.");
    navigate("/");
  };

  const handlePlaceOrder = (formData) => {
    if (cart.length === 0) {
      alert("Your cart is empty.");
      return;
    }

    const order = {
      customer: formData,
      items: cart,
      totalAmount: cartTotal,
      createdAt: new Date().toISOString(),
    };

    console.log("Order details:", order);

    alert(
      "Order placed successfully! Thank you for shopping with ShopSphere."
    );

    setCart([]);
    navigate("/");
  };

  return (
    <Routes>
      <Route
        path="/"
        element={
          <Storefront
            cart={cart}
            cartCount={cartCount}
            cartTotal={cartTotal}
            addToCart={addToCart}
            updateCartQuantity={updateCartQuantity}
            removeFromCart={removeFromCart}
            user={user}
            onLogout={handleLogout}
          />
        }
      />

      <Route
        path="/login"
        element={<Login />}
      />

      <Route
        path="/register"
        element={<Register />}
      />

      <Route
        path="/dashboard"
        element={<UserDashboard />}
      />

      <Route
        path="/checkout"
        element={
          <Checkout
            cart={cart}
            cartTotal={cartTotal}
            onPlaceOrder={handlePlaceOrder}
          />
        }
      />

      <Route
        path="*"
        element={
          <div className="not-found">
            <h2>404 - Page Not Found</h2>
            <button onClick={() => navigate("/")}>
              Back to Shop
            </button>
          </div>
        }
      />
    </Routes>
  );
}

function Storefront({
  cart,
  cartCount,
  cartTotal,
  addToCart,
  updateCartQuantity,
  removeFromCart,
  user,
  onLogout,
}) {
  const navigate = useNavigate();

  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("All");
  const [sort, setSort] = useState("featured");
  const [isCartOpen, setIsCartOpen] = useState(false);

  const categories = [
    "All",
    "Electronics",
    "Fashion",
    "Accessories",
    "Home & Living",
    "Sports",
  ];

  useEffect(() => {
    const fetchProducts = async () => {
      try {
        setLoading(true);
        setError("");

        const response = await axios.get(API_URL);

        const productData = Array.isArray(response.data)
          ? response.data
          : response.data.products || [];

        const formattedProducts = productData.map((product) => ({
          ...product,
          id: product._id || product.id,
          oldPrice: product.originalPrice || product.oldPrice,
        }));

        setProducts(formattedProducts);
      } catch (err) {
        console.error("Product loading error:", err);

        setError(
          "Unable to load products. Please check your backend server."
        );
      } finally {
        setLoading(false);
      }
    };

    fetchProducts();
  }, []);

  const filteredProducts = useMemo(() => {
    let result = [...products];

    if (category !== "All") {
      result = result.filter(
        (product) =>
          product.category?.toLowerCase() === category.toLowerCase()
      );
    }

    if (search.trim()) {
      const keyword = search.toLowerCase();

      result = result.filter(
        (product) =>
          product.name?.toLowerCase().includes(keyword) ||
          product.brand?.toLowerCase().includes(keyword) ||
          product.category?.toLowerCase().includes(keyword)
      );
    }

    if (sort === "low") {
      result.sort(
        (a, b) => Number(a.price) - Number(b.price)
      );
    } else if (sort === "high") {
      result.sort(
        (a, b) => Number(b.price) - Number(a.price)
      );
    }

    return result;
  }, [products, category, search, sort]);

  return (
    <div className="app-container">

      <header className="navbar">

        <div
          className="logo"
          onClick={() => navigate("/")}
          style={{ cursor: "pointer" }}
        >
          Shop<span>Sphere</span>
        </div>

        <div className="search-container">
          <Search size={18} />

          <input
            type="text"
            placeholder="Search products..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
        </div>

        <div className="navbar-actions">

          {user ? (
            <>
              <span className="navbar-user">
                <UserCircle size={19} />
                {user.name || "My Account"}
              </span>

              <button
                className="auth-nav-button"
                onClick={() => navigate("/dashboard")}
              >
                <UserCircle size={19} />
                My Dashboard
              </button>

              <button
                className="auth-nav-button"
                onClick={onLogout}
                title="Logout"
              >
                <LogOut size={18} />
                Logout
              </button>
            </>
          ) : (
            <button
              className="auth-nav-button"
              onClick={() => navigate("/login")}
            >
              <UserCircle size={19} />
              Login
            </button>
          )}

          <button
            className="cart-button"
            aria-label="Shopping cart"
            onClick={() => setIsCartOpen(true)}
          >
            <ShoppingCart size={22} />
            <span className="cart-count">{cartCount}</span>
          </button>

        </div>
      </header>

      <main>

        <section className="hero-section">

          <div className="hero-content">

            <p className="hero-tag">
              WELCOME TO SHOPSPHERE
            </p>

            <h1>
              Discover Your
              <br />
              Perfect Shopping Experience
            </h1>

            <p>
              Explore thoughtfully selected products, exceptional
              quality and everyday essentials at prices you'll love.
            </p>

            <button
              className="hero-button"
              onClick={() =>
                document
                  .getElementById("products")
                  ?.scrollIntoView({ behavior: "smooth" })
              }
            >
              Explore Products
              <ArrowRight size={18} />
            </button>

            <div className="hero-note">
              <span>✓</span>
              Quality products. Better shopping.
            </div>

          </div>

          <div className="hero-visual">

            <img
              src="https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=1200&auto=format&fit=crop&q=85"
              alt="Premium shopping collection"
            />

            <div className="hero-floating-card">
              <span>THE SHOPSPHERE COLLECTION</span>
              <strong>Discover something special.</strong>
            </div>

          </div>

        </section>

        <section className="benefits-section">

          <div className="benefit-item">
            <Truck size={25} />
            <div>
              <h4>Free Delivery</h4>
              <p>On selected orders</p>
            </div>
          </div>

          <div className="benefit-item">
            <ShieldCheck size={25} />
            <div>
              <h4>Secure Shopping</h4>
              <p>Safe shopping experience</p>
            </div>
          </div>

          <div className="benefit-item">
            <Package size={25} />
            <div>
              <h4>Easy Returns</h4>
              <p>Simple return process</p>
            </div>
          </div>

          <div className="benefit-item">
            <Headphones size={25} />
            <div>
              <h4>Customer Support</h4>
              <p>We're here to help</p>
            </div>
          </div>

        </section>

        <section className="products-section" id="products">

          <div className="section-heading">

            <div>
              <p className="section-subtitle">
                OUR COLLECTION
              </p>

              <h2>Explore Products</h2>
            </div>

            <select
              aria-label="Sort products"
              value={sort}
              onChange={(event) => setSort(event.target.value)}
            >
              <option value="featured">Featured</option>
              <option value="low">Price: Low to High</option>
              <option value="high">Price: High to Low</option>
            </select>

          </div>

          <div className="category-list">

            {categories.map((item) => (
              <button
                key={item}
                className={`category-chip ${
                  category === item ? "active" : ""
                }`}
                onClick={() => setCategory(item)}
              >
                {item}
              </button>
            ))}

          </div>

          {loading && (
            <div className="loading-message">
              Loading products...
            </div>
          )}

          {!loading && error && (
            <div className="error-message">
              {error}
            </div>
          )}

          {!loading &&
            !error &&
            filteredProducts.length === 0 && (
              <div className="empty-products">
                <h3>No products found</h3>
                <p>Try changing your search or category.</p>
              </div>
            )}

          {!loading &&
            !error &&
            filteredProducts.length > 0 && (

              <div className="products-grid">

                {filteredProducts.map((product) => (

                  <div className="product-card" key={product.id}>

                    <div className="product-image">

                      <img
                        src={
                          product.image ||
                          "https://placehold.co/400x400?text=ShopSphere"
                        }
                        alt={product.name}
                      />

                    </div>

                    <div className="product-details">

                      <p className="product-category">
                        {product.category || "General"}
                      </p>

                      <h3>{product.name}</h3>

                      {product.rating && (
                        <div className="product-rating">
                          <Star size={14} fill="currentColor" />
                          <span>{product.rating}</span>
                        </div>
                      )}

                      <div className="product-price">

                        <strong>
                          ₹
                          {Number(product.price).toLocaleString("en-IN")}
                        </strong>

                        {product.oldPrice && (
                          <del>
                            ₹
                            {Number(product.oldPrice).toLocaleString("en-IN")}
                          </del>
                        )}

                      </div>

                      <button
                        className="quick-add"
                        onClick={() => addToCart(product)}
                        disabled={Number(product.stock) <= 0}
                      >
                        {Number(product.stock) <= 0
                          ? "Out of Stock"
                          : "Add to Cart"}
                      </button>

                    </div>

                  </div>

                ))}

              </div>

            )}

        </section>

        <section className="newsletter-section">

          <h2>Shopping made simple.</h2>

          <p>
            Find your favourites and enjoy shopping with ShopSphere.
          </p>

        </section>

      </main>

      <footer className="footer">

        <h3>ShopSphere</h3>

        <p>Your destination for smarter shopping.</p>

        <p>
          © {new Date().getFullYear()} ShopSphere. All rights reserved.
        </p>

      </footer>

      {isCartOpen && (

        <div
          className="cart-overlay"
          onClick={() => setIsCartOpen(false)}
        >

          <div
            className="cart-drawer"
            onClick={(event) => event.stopPropagation()}
          >

            <div className="cart-drawer-header">

              <h2>Your Shopping Cart ({cartCount})</h2>

              <button
                className="cart-close"
                onClick={() => setIsCartOpen(false)}
                aria-label="Close cart"
              >
                <X size={22} />
              </button>

            </div>

            <div className="cart-items">

              {cart.length === 0 ? (

                <div className="empty-cart">

                  <ShoppingCart size={45} />

                  <h3>Your cart is empty</h3>

                  <p>Add some products to get started.</p>

                </div>

              ) : (

                cart.map((item) => (

                  <div className="cart-item" key={item.id}>

                    <img
                      src={
                        item.image ||
                        "https://placehold.co/100x100?text=Product"
                      }
                      alt={item.name}
                    />

                    <div className="cart-item-info">

                      <h4>{item.name}</h4>

                      <p>
                        ₹
                        {Number(item.price).toLocaleString("en-IN")}
                      </p>

                      <div className="cart-quantity">

                        <button
                          onClick={() =>
                            updateCartQuantity(item.id, -1)
                          }
                          aria-label="Decrease quantity"
                        >
                          <Minus size={14} />
                        </button>

                        <span>{item.quantity}</span>

                        <button
                          onClick={() =>
                            updateCartQuantity(item.id, 1)
                          }
                          aria-label="Increase quantity"
                        >
                          <Plus size={14} />
                        </button>

                      </div>

                    </div>

                    <button
                      className="cart-remove"
                      onClick={() => removeFromCart(item.id)}
                      aria-label={`Remove ${item.name}`}
                    >
                      <Trash2 size={18} />
                    </button>

                  </div>

                ))

              )}

            </div>

            {cart.length > 0 && (

              <div className="cart-drawer-footer">

                <div className="cart-total">

                  <span>Total</span>

                  <strong>
                    ₹{cartTotal.toLocaleString("en-IN")}
                  </strong>

                </div>

                <button
                  className="checkout-button"
                  onClick={() => {
                    setIsCartOpen(false);
                    navigate("/checkout");
                  }}
                >
                  Proceed to Checkout
                  <ArrowRight size={18} />
                </button>

              </div>

            )}

          </div>

        </div>

      )}

    </div>
  );
}

export default App;