import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowLeft, ShoppingBag, ShieldCheck } from "lucide-react";
import "./Checkout.css";

function Checkout({ cart, cartTotal, onPlaceOrder }) {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    fullName: "",
    email: "",
    phone: "",
    address: "",
    city: "",
    state: "",
    pincode: "",
    paymentMethod: "COD",
  });

  const [error, setError] = useState("");

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    setError("");

    if (cart.length === 0) {
      setError("Your cart is empty.");
      return;
    }

    if (!/^[6-9]\d{9}$/.test(formData.phone)) {
      setError("Enter a valid 10-digit Indian mobile number.");
      return;
    }

    if (!/^\d{6}$/.test(formData.pincode)) {
      setError("Enter a valid 6-digit PIN code.");
      return;
    }

    onPlaceOrder(formData);
  };

  if (cart.length === 0) {
    return (
      <div className="checkout-empty">
        <ShoppingBag size={45} />
        <h2>Your cart is empty</h2>
        <button onClick={() => navigate("/")}>
          Continue Shopping
        </button>
      </div>
    );
  }

  return (
    <div className="checkout-page">
      <header className="checkout-header">
        <h2>SHOP<span>SPHERE.</span></h2>
        <span><ShieldCheck size={17} /> Secure Checkout</span>
      </header>

      <button
        className="checkout-back"
        onClick={() => navigate("/")}
      >
        <ArrowLeft size={17} /> Continue Shopping
      </button>

      <h1>Checkout</h1>
      <p className="checkout-subtitle">
        Complete your information to place your order.
      </p>

      <div className="checkout-layout">
        <form className="checkout-form" onSubmit={handleSubmit}>
          <section className="checkout-section">
            <h2>01. Customer Information</h2>

            <label>Full Name</label>
            <input
              name="fullName"
              value={formData.fullName}
              onChange={handleChange}
              placeholder="Enter your full name"
              required
            />

            <label>Email Address</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              placeholder="example@email.com"
              required
            />

            <label>Mobile Number</label>
            <input
              name="phone"
              value={formData.phone}
              onChange={handleChange}
              placeholder="10-digit mobile number"
              maxLength="10"
              required
            />
          </section>

          <section className="checkout-section">
            <h2>02. Delivery Address</h2>

            <label>Complete Address</label>
            <textarea
              name="address"
              value={formData.address}
              onChange={handleChange}
              placeholder="House number, street, locality"
              required
            />

            <label>City</label>
            <input
              name="city"
              value={formData.city}
              onChange={handleChange}
              required
            />

            <label>State</label>
            <input
              name="state"
              value={formData.state}
              onChange={handleChange}
              required
            />

            <label>PIN Code</label>
            <input
              name="pincode"
              value={formData.pincode}
              onChange={handleChange}
              maxLength="6"
              required
            />
          </section>

          <section className="checkout-section">
            <h2>03. Payment Method</h2>

            <label className="payment-option">
              <input
                type="radio"
                name="paymentMethod"
                value="COD"
                checked={formData.paymentMethod === "COD"}
                onChange={handleChange}
              />
              Cash on Delivery
            </label>

            <p className="payment-note">
              Pay when your order is delivered.
            </p>
          </section>

          {error && (
            <p className="checkout-error">{error}</p>
          )}

          <button type="submit" className="place-order-button">
            Place Order · ₹{cartTotal.toLocaleString("en-IN")}
          </button>
        </form>

        <aside className="order-summary">
          <h2>Your Order</h2>

          {cart.map((item) => (
            <div className="summary-item" key={item.id}>
              <div>
                <strong>{item.name}</strong>
                <small>Quantity: {item.quantity}</small>
              </div>

              <span>
                ₹{(item.price * item.quantity).toLocaleString("en-IN")}
              </span>
            </div>
          ))}

          <div className="summary-total">
            <span>Total</span>
            <strong>
              ₹{cartTotal.toLocaleString("en-IN")}
            </strong>
          </div>
        </aside>
      </div>
    </div>
  );
}

export default Checkout;