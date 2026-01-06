# Complete Setup Guide

This guide will help you set up both the Android app and Laravel backend.

## Prerequisites

### For Android App:
- Android Studio (latest version)
- JDK 8 or higher
- Android SDK (API 24+)

### For Laravel Backend:
- PHP >= 8.1
- Composer
- MySQL
- Web server (Apache/Nginx) or use `php artisan serve`

## Step 1: Setup Laravel Backend

### 1.1 Install Dependencies
```bash
cd backend
composer install
```

### 1.2 Configure Environment
```bash
cp .env.example .env
php artisan key:generate
```

### 1.3 Update .env File
Edit `backend/.env` and set your database credentials:
```env
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3306
DB_DATABASE=inscription_db
DB_USERNAME=root
DB_PASSWORD=your_password
```

### 1.4 Create Database
```sql
CREATE DATABASE inscription_db;
```

### 1.5 Run Migrations
```bash
php artisan migrate
```

### 1.6 Create Storage Link
```bash
php artisan storage:link
```

### 1.7 Start Server
```bash
php artisan serve
```

The API will be running at: `http://localhost:8000`

### 1.8 Test API (Optional)
Test registration endpoint:
```bash
curl -X POST http://localhost:8000/api/register \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "name=Test User&email=test@example.com&password=password123"
```

## Step 2: Setup Android App

### 2.1 Open Project
1. Open Android Studio
2. Select "Open an Existing Project"
3. Navigate to the project root directory

### 2.2 Sync Gradle
- Android Studio will automatically sync Gradle
- Wait for dependencies to download

### 2.3 Configure API URL (if needed)

**For Android Emulator:**
- No changes needed - uses `http://10.0.2.2:8000/api/`

**For Physical Device:**
1. Find your computer's IP address:
   - Windows: `ipconfig` (look for IPv4 Address)
   - Mac/Linux: `ifconfig` or `ip addr`
2. Open `app/src/main/java/com/example/yourapplication4inscription/api/RetrofitClient.java`
3. Change BASE_URL to: `http://YOUR_IP_ADDRESS:8000/api/`
   Example: `http://192.168.1.100:8000/api/`

### 2.4 Run the App
1. Connect an Android device or start an emulator
2. Click "Run" button in Android Studio
3. The app will install and launch

## Step 3: Test the Complete Flow

### 3.1 Register a New User
1. Open the app
2. Click "Don't have an account? Register here"
3. Fill in:
   - Name: Your full name
   - Email: your@email.com
   - Password: (min 6 characters)
   - Confirm Password: (same as password)
4. Click "Register"
5. You should be redirected to Dashboard

### 3.2 Upload BAC Document
1. On Dashboard, click "Upload BAC Document"
2. Click "Select BAC Document"
3. Choose an image from your device
4. Preview will appear
5. Click "Upload BAC Document"
6. Wait for success message

### 3.3 Upload CIN Document
1. On Dashboard, click "Upload CIN Document"
2. Click "Select CIN Document"
3. Choose an image from your device
4. Preview will appear
5. Click "Upload CIN Document"
6. Wait for success message

### 3.4 Verify Uploads
- Check Dashboard - both documents should show "Status: Uploaded"
- Check backend: `backend/storage/app/public/documents/`

## Troubleshooting

### Backend Issues

**Problem: "Class 'PDO' not found"**
- Solution: Install PHP PDO extension
  ```bash
  # Ubuntu/Debian
  sudo apt-get install php-pdo php-mysql
  
  # macOS
  brew install php
  ```

**Problem: "SQLSTATE[HY000] [2002] Connection refused"**
- Solution: 
  - Check if MySQL is running
  - Verify database credentials in `.env`
  - Ensure database exists

**Problem: "No application encryption key"**
- Solution: Run `php artisan key:generate`

### Android App Issues

**Problem: "Network error" or "Connection refused"**
- Solution:
  - Ensure Laravel server is running (`php artisan serve`)
  - Check API URL in `RetrofitClient.java`
  - For physical device, ensure phone and computer are on same network
  - Check firewall settings

**Problem: "Permission denied" when selecting image**
- Solution:
  - Grant storage permission when prompted
  - Check app permissions in device settings

**Problem: "Upload failed"**
- Solution:
  - Check file size (max 5MB)
  - Ensure file is an image (JPEG, PNG, JPG, GIF)
  - Verify you're logged in (token exists)

## API Endpoints Reference

### Public Endpoints
- `POST /api/register` - Register new user
- `POST /api/login` - Login user

### Protected Endpoints (Require Bearer Token)
- `POST /api/upload-bac` - Upload BAC document
- `POST /api/upload-cin` - Upload CIN document
- `POST /api/logout` - Logout user

## File Locations

### Backend Files
- Documents stored in: `backend/storage/app/public/documents/`
- Database: MySQL `inscription_db`
- Logs: `backend/storage/logs/laravel.log`

### Android Files
- User data: Room database (local)
- SharedPreferences: Token storage
- Logs: Android Studio Logcat

## Next Steps

1. ✅ Backend running on `http://localhost:8000`
2. ✅ Android app connected to API
3. ✅ Test registration and login
4. ✅ Test document uploads
5. ✅ Verify files are stored correctly

## Production Deployment

### Backend:
- Set `APP_ENV=production` and `APP_DEBUG=false`
- Use HTTPS
- Configure proper CORS
- Set up proper file storage (S3, etc.)
- Use environment-specific database

### Android:
- Change API URL to production server
- Use HTTPS
- Remove `usesCleartextTraffic`
- Enable ProGuard/R8
- Sign APK for release

## Support

For detailed API documentation, see `backend/README.md`
For backend installation details, see `backend/INSTALLATION.md`




