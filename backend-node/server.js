const path = require('path');
const express = require('express');
const cors = require('cors');
const morgan = require('morgan');
require('dotenv').config();

const { initDb } = require('./src/db');
const authRoutes = require('./src/routes/auth');
const uploadRoutes = require('./src/routes/uploads');
const statusRoutes = require('./src/routes/status');

const app = express();
const PORT = process.env.PORT || 8000;

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));
app.use(morgan('dev'));

// Serve uploaded files
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// Initialize database
initDb();

// 1. Base Root Route
app.get('/', (req, res) => {
  res.json({ 
    success: true, 
    message: 'Backend Server is running', 
    version: '1.0.0' 
  });
});

// 2. Base API Route
app.get('/api', (req, res) => {
  res.json({ success: true, message: 'API is working' });
});

// 3. Register Routes (Express Router)
app.use('/api', authRoutes);
app.use('/api', uploadRoutes);
app.use('/api', statusRoutes);

// 4. Fallback 404 Handler
app.use((req, res) => {
  res.status(404).json({ success: false, message: 'Route not found' });
});

// 5. Centralized Error Handler
app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ success: false, message: 'Internal server error' });
});

app.listen(PORT, () => {
  console.log(`API server running at http://localhost:${PORT}`);
});

