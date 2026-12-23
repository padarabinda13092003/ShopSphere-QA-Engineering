const express = require("express");
const router = express.Router();

// Import controller
const authController = require("../controllers/authController");

// Import middleware
const authMiddleware = require("../middleware/authMiddleware");

// Debug exports
console.log("========== AUTH DEBUG ==========");
console.log("Controller exports:", Object.keys(authController));
console.log("registerUser:", typeof authController.registerUser);
console.log("loginUser:", typeof authController.loginUser);
console.log("getUserProfile:", typeof authController.getUserProfile);
console.log("protect:", typeof authMiddleware.protect);
console.log("================================");

// Public routes
router.post("/register", authController.registerUser);
router.post("/login", authController.loginUser);

// Protected route
router.get(
  "/profile",
  authMiddleware.protect,
  authController.getUserProfile
);

module.exports = router;