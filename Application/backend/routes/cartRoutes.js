const express = require("express");
const router = express.Router();

const {
  addToCart,
  getCart,
  updateCartItem,
  removeFromCart,
  clearCart,
} = require("../controllers/cartController");

const { protect } = require("../middleware/authMiddleware");

// All cart routes require authentication

// Get customer cart
router.get("/", protect, getCart);

// Add product to cart
router.post("/add", protect, addToCart);

// Update product quantity
router.put("/update/:productId", protect, updateCartItem);

// Remove product from cart
router.delete("/remove/:productId", protect, removeFromCart);

// Clear entire cart
router.delete("/clear", protect, clearCart);

module.exports = router;