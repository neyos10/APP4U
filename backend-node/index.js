const path = require('path');
const express = require('express');
const cors = require('cors');
const morgan = require('morgan');
require('dotenv').config();

// Import DB and Routes
const { initDb } = require('./src/db');
const authRoutes = require('./src/routes/auth');
const uploadRoutes = require('./src/routes/uploads');
const statusRoutes = require('./src/routes/status');

const app = express();
const PORT = process.env.PORT || 8000;

// 1. Middleware
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));
app.use(morgan('dev'));

// Serve uploaded files
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// 2. Initialize Database
initDb();

// 3. Base Routes (Requested)
app.get('/', (req, res) => {
  res.json({ success: true, message: 'Server is running' });
});

app.get('/api', (req, res) => {
  res.json({ success: true, message: 'API is working' });
});

// 4. Application Routes
app.use('/api', authRoutes);
app.use('/api', uploadRoutes);
app.use('/api', statusRoutes);

// 5. Fallback 404 Handler
app.use((req, res) => {
  res.status(404).json({ success: false, message: 'Route not found' });
});

// 6. Centralized Error Handler
app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ success: false, message: 'Internal server error' });
});

// 7. Start Server
app.listen(PORT, () => {
  console.log(`Server is running at http://localhost:${PORT}`);
});
