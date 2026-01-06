const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { get, run } = require('../db');

const router = express.Router();
const JWT_SECRET = process.env.JWT_SECRET || 'dev_secret_key';

const sanitizeUser = (row) => {
  if (!row) return null;
  const { password_hash, ...safeUser } = row;
  return safeUser;
};

const handleAuthResponse = (user, res, message) => {
  if (!user) {
    return res.status(400).json({ success: false, message: 'User validation failed' });
  }
  const token = jwt.sign({ userId: user.id }, JWT_SECRET, { expiresIn: '7d' });
  return res.json({
    success: true,
    message,
    token,
    data: sanitizeUser(user),
  });
};

router.post('/register', async (req, res) => {
  try {
    const { name, email, password } = req.body;

    if (!name || !email || !password) {
      return res.status(400).json({ success: false, message: 'Missing required fields' });
    }

    if (password.length < 6) {
      return res.status(400).json({ success: false, message: 'Password must be at least 6 characters' });
    }

    const normalizedEmail = email.toLowerCase();
    const existing = await get('SELECT id FROM users WHERE email = ?', [normalizedEmail]);
    if (existing) {
      return res.status(409).json({ success: false, message: 'Email already registered' });
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const now = new Date().toISOString();
    await run(
      `INSERT INTO users (name, email, password_hash, status, status_message, status_updated_at, created_at, updated_at)
       VALUES (?, ?, ?, 'Dossier soumis', 'Votre dossier a été soumis et sera examiné.', ?, ?, ?)`,
      [name, normalizedEmail, passwordHash, now, now, now]
    );

    const user = await get(
      `SELECT id, name, email, bac_document, cin_document, status, status_message, status_updated_at, created_at, updated_at
       FROM users WHERE email = ?`,
      [normalizedEmail]
    );

    return handleAuthResponse(user, res, 'Registration successful');
  } catch (err) {
    console.error(err);
    return res.status(500).json({ success: false, message: 'Registration failed' });
  }
});

router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    
    if (!email || !password) {
      return res.status(400).json({ success: false, message: 'Email and password required' });
    }

    const normalizedEmail = email.toLowerCase();
    const user = await get('SELECT * FROM users WHERE email = ?', [normalizedEmail]);
    
    if (!user || !(await bcrypt.compare(password, user.password_hash))) {
      return res.status(401).json({ success: false, message: 'Invalid credentials' });
    }

    return handleAuthResponse(user, res, 'Login successful');
  } catch (err) {
    console.error(err);
    return res.status(500).json({ success: false, message: 'Login failed' });
  }
});

router.post('/logout', (req, res) => {
  return res.json({ success: true, message: 'Logged out successfully' });
});

module.exports = router;



