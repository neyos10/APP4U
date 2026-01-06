const fs = require('fs');
const path = require('path');
const express = require('express');
const multer = require('multer');
const auth = require('../middleware/auth');
const { get, run } = require('../db');
const { deriveStatus } = require('../utils/status');

const router = express.Router();
const uploadsDir = path.join(__dirname, '..', '..', 'uploads', 'documents');

// Create uploads directory
if (!fs.existsSync(uploadsDir)) {
  fs.mkdirSync(uploadsDir, { recursive: true });
}

const storage = multer.diskStorage({
  destination: (_req, _file, cb) => cb(null, uploadsDir),
  filename: (req, file, cb) => {
    const unique = `${Date.now()}-${Math.round(Math.random() * 1e9)}`;
    const ext = path.extname(file.originalname) || '.jpg';
    cb(null, `${req.userId}-${file.fieldname}-${unique}${ext}`);
  },
});

const upload = multer({
  storage,
  limits: { fileSize: 5 * 1024 * 1024 },
  fileFilter: (_req, file, cb) => {
    if (!file.mimetype.startsWith('image/')) {
      return cb(new Error('Only image uploads are allowed'));
    }
    cb(null, true);
  },
});

const updateUserStatus = async (userId) => {
  const user = await get('SELECT * FROM users WHERE id = ?', [userId]);
  const status = deriveStatus(user);
  await run(
    `UPDATE users SET status = ?, status_message = ?, status_updated_at = ?, updated_at = ? WHERE id = ?`,
    [status.status, status.message, status.updatedAt, status.updatedAt, userId]
  );
};

const sendSuccessResponse = async (userId, res, message) => {
  const user = await get(
    `SELECT id, name, email, bac_document, cin_document, status, status_message, status_updated_at, created_at, updated_at
     FROM users WHERE id = ?`,
    [userId]
  );
  return res.json({
    success: true,
    message,
    data: user,
  });
};

router.post('/upload-bac', auth, upload.single('bac_document'), async (req, res) => {
  try {
    if (!req.file) {
      return res.status(400).json({ success: false, message: 'BAC document is required' });
    }

    const now = new Date().toISOString();
    await run(
      `UPDATE users SET bac_document = ?, updated_at = ? WHERE id = ?`,
      [`/uploads/documents/${req.file.filename}`, now, req.userId]
    );

    await updateUserStatus(req.userId);
    return sendSuccessResponse(req.userId, res, 'BAC document uploaded successfully');
  } catch (err) {
    console.error(err);
    return res.status(500).json({ success: false, message: 'BAC upload failed' });
  }
});

router.post('/upload-cin', auth, upload.single('cin_document'), async (req, res) => {
  try {
    if (!req.file) {
      return res.status(400).json({ success: false, message: 'CIN document is required' });
    }

    const now = new Date().toISOString();
    await run(
      `UPDATE users SET cin_document = ?, updated_at = ? WHERE id = ?`,
      [`/uploads/documents/${req.file.filename}`, now, req.userId]
    );

    await updateUserStatus(req.userId);
    return sendSuccessResponse(req.userId, res, 'CIN document uploaded successfully');
  } catch (err) {
    console.error(err);
    return res.status(500).json({ success: false, message: 'CIN upload failed' });
  }
});

module.exports = router;



