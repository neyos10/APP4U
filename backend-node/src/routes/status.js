const express = require('express');
const auth = require('../middleware/auth');
const { get } = require('../db');
const { deriveStatus } = require('../utils/status');

const router = express.Router();

router.get('/application-status', auth, async (req, res) => {
  try {
    const user = await get('SELECT * FROM users WHERE id = ?', [req.userId]);
    if (!user) {
      return res.status(404).json({ success: false, message: 'User not found' });
    }

    const derived = deriveStatus(user);
    const status = user.status || derived.status;
    const message = user.status_message || derived.message;
    const updatedAt = user.status_updated_at || derived.updatedAt;

    return res.json({
      success: true,
      data: { status, message, updated_at: updatedAt }
    });
  } catch (err) {
    console.error(err);
    return res.status(500).json({ success: false, message: 'Failed to fetch status' });
  }
});

module.exports = router;

