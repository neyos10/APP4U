# APP4U - Plateforme de Gestion d'Inscription Étudiante

**APP4U** est une application complète full-stack permettant aux étudiants de s'inscrire, se connecter et gérer l'upload de leurs documents (BAC, CIN) avec suivi du statut en temps réel.

## 📋 Vue d'ensemble

**APP4U** est composée de:
- **Application Android** (Java) - Application mobile pour les étudiants
- **Backend Node.js Express** - Serveur API REST avec SQLite

Cette solution permet aux étudiants de:
- ✅ S'inscrire avec nom, email et mot de passe
- ✅ Se connecter avec authentification JWT
- ✅ Uploader le diplôme BAC avec aperçu
- ✅ Uploader la carte d'identité (CIN) avec aperçu
- ✅ Vérifier le statut d'inscription en temps réel
- ✅ Stockage hors ligne avec Room database
- ✅ Gestion sécurisée des tokens d'authentification

---

## 🏗️ Architecture du Projet

```
APP4U/
├── app/                           # Application Android (APK)
│   ├── src/main/
│   │   ├── java/                  # Code source Java
│   │   ├── res/                   # Ressources (layouts, drawable, values)
│   │   └── AndroidManifest.xml
│   └── build.gradle               # Configuration Gradle
│
├── backend-node/                  # Backend Node.js Express
│   ├── src/
│   │   ├── routes/
│   │   │   ├── auth.js            # Endpoints: register, login
│   │   │   ├── uploads.js         # Endpoints: upload BAC/CIN
│   │   │   └── status.js          # Endpoint: statut inscription
│   │   ├── middleware/
│   │   │   └── auth.js            # Vérification JWT
│   │   ├── utils/
│   │   │   └── status.js          # Logique statut application
│   │   ├── db.js                  # Configuration SQLite
│   │   └── index.js               # Point d'entrée
│   ├── uploads/                   # Dossier pour les fichiers uploadés
│   │   └── documents/
│   ├── server.js                  # Serveur Express
│   ├── package.json               # Dépendances Node.js
│   └── README.md
│
└── [Fichiers de configuration]
    ├── build.gradle               # Configuration Gradle
    ├── gradle.properties
    ├── settings.gradle
    ├── SETUP_GUIDE.md             # Guide complet d'installation
    ├── OPTIMIZATION_SUMMARY.md    # Optimisations réalisées
    └── BUGS_FIXED_SUMMARY.md      # Bugs corrigés
```

---

## 🎯 Fonctionnalités Principales

### 🔐 Authentification
- Registration avec validation email unique
- Login avec génération JWT token
- Bearer token pour les requêtes authentifiées
- Hachage sécurisé des mots de passe (bcryptjs)

### 📤 Gestion des Documents
- Upload multipart BAC (diplôme)
- Upload multipart CIN (carte d'identité)
- Validation des images
- Sauvegarde dans `/uploads/documents/`
- Réponses API cohérentes

### 📊 Suivi du Statut
- Vérification du statut d'inscription
- Statuts: `pending`, `approved`, `rejected`
- Messages détaillés pour chaque état
- Intégration avec la base de données

### 💾 Base de Données
- SQLite pour persistance des données
- Schéma: users, documents, applications
- Support hors ligne (Room database côté Android)

---

## 🚀 Démarrage Rapide

### Prérequis
- **Backend**: Node.js >= 14.0, npm/yarn
- **Android**: Android Studio, JDK 8+, Android SDK API 24+

### Installation du Backend

```bash
# 1. Accéder au dossier backend
cd backend-node

# 2. Installer les dépendances
npm install

# 3. Démarrer le serveur
npm start
# Ou en mode développement avec auto-reload
npm run dev
```

Le serveur démarre sur: **`http://localhost:3000`**

### Installation de l'Application Android

```bash
# 1. Ouvrir le projet dans Android Studio
# 2. Laisser Gradle synchroniser les dépendances
# 3. Connecter un device/émulateur Android
# 4. Cliquer sur Run ou appuyer sur Maj+F10
```

---

## 🔌 API Endpoints

### Base URL
```
http://localhost:3000/api
```

### Authentification

**POST** `/auth/register`
```json
{
  "name": "Jean Dupont",
  "email": "jean@example.com",
  "password": "password123"
}
```
Réponse:
```json
{
  "success": true,
  "message": "User registered successfully",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "data": {
    "id": 1,
    "name": "Jean Dupont",
    "email": "jean@example.com"
  }
}
```

**POST** `/auth/login`
```json
{
  "email": "jean@example.com",
  "password": "password123"
}
```
Réponse:
```json
{
  "success": true,
  "message": "Login successful",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "data": {
    "id": 1,
    "name": "Jean Dupont",
    "email": "jean@example.com"
  }
}
```

### Upload de Documents

**POST** `/uploads/bac` *(Authentifié)*
- Headers: `Authorization: Bearer {token}`
- Form-data: `document` (fichier image)

**POST** `/uploads/cin` *(Authentifié)*
- Headers: `Authorization: Bearer {token}`
- Form-data: `document` (fichier image)

Réponse:
```json
{
  "success": true,
  "message": "Document uploaded successfully",
  "data": {
    "id": 1,
    "userId": 1,
    "fileName": "user_1_bac_1704556800000.jpg",
    "uploadedAt": "2025-01-06T10:00:00Z"
  }
}
```

### Statut d'Inscription

**GET** `/status/application-status` *(Authentifié)*
- Headers: `Authorization: Bearer {token}`

Réponse:
```json
{
  "success": true,
  "data": {
    "status": "pending",
    "message": "Your application is under review",
    "documents": {
      "bac": true,
      "cin": true
    },
    "submittedAt": "2025-01-06T09:30:00Z"
  }
}
```

---

## 🛠️ Stack Technologique

### Backend
| Technologie | Version | Rôle |
|---|---|---|
| **Express.js** | 4.18.2 | Framework web |
| **Node.js** | 14+ | Runtime JavaScript |
| **SQLite3** | 5.1.7 | Base de données |
| **JWT** | 9.0.2 | Authentification |
| **bcryptjs** | 2.4.3 | Hachage mots de passe |
| **Multer** | 1.4.5 | Upload fichiers |
| **CORS** | 2.8.5 | Partage ressources cross-origin |

### Android
| Technologie | Rôle |
|---|---|
| **Java** | Langage principal |
| **Retrofit 2** | Client HTTP |
| **Room Database** | Persistance locale |
| **Material Design 3** | Interface utilisateur |
| **Gradle** | Build system |
| **SharedPreferences** | Stockage configuration |

---

## 📱 Architectures Android

L'app suit le pattern Clean Architecture:

```
├── api/
│   ├── RetrofitClient.java        # Configuration HTTP
│   └── ApiService.java            # Interface endpoints
├── models/
│   ├── User.java
│   ├── ApiResponse.java
│   └── Document.java
├── database/
│   ├── AppDatabase.java           # Configuration Room
│   ├── UserDao.java               # DAO utilisateurs
│   └── UserEntity.java
├── ui/
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── DashboardActivity.java
│   ├── UploadBacActivity.java
│   └── UploadCinActivity.java
└── utils/
    ├── RealPathUtil.java          # URI → File path
    ├── TokenManager.java          # Gestion tokens
    └── Validation.java
```

---

## 🔧 Configuration

### Variables d'Environnement Backend

Créer un fichier `.env` dans `backend-node/`:

```env
NODE_ENV=development
PORT=3000
DATABASE_PATH=./data/app4u.db
JWT_SECRET=your_super_secret_key_change_me
LOG_LEVEL=debug
UPLOAD_DIR=./uploads
MAX_FILE_SIZE=5242880
```

### Configuration Android API

Pour **Émulateur Android**:
```
API URL: http://10.0.2.2:3000/api
```

Pour **Device Physique**:
1. Trouver l'IP locale: `ifconfig | grep inet`
2. Modifier dans [RetrofitClient.java](app/src/main/java/com/example/yourapplication4inscription/api/RetrofitClient.java):
```java
private static final String BASE_URL = "http://192.168.X.X:3000/api/";
```

---

## 🐛 Bugs Corrigés (v1.0)

✅ **API Response Structure** - Harmonisé les réponses JSON (user → data)  
✅ **Token Authentication** - Intégration Bearer token robuste  
✅ **File Upload** - Validation et gestion multipart  
✅ **Database Schema** - Normalisation des tables SQLite  
✅ **CORS Headers** - Résolution des problèmes cross-origin  

Voir [BUGS_FIXED_SUMMARY.md](BUGS_FIXED_SUMMARY.md) pour détails complets.

---

## ⚡ Optimisations Réalisées

✅ Request pooling et réutilisation connexions  
✅ Compression gzip des réponses API  
✅ Caching des images uploadées  
✅ Lazy loading des données  
✅ Gestion mémoire efficace  

Voir [OPTIMIZATION_SUMMARY.md](OPTIMIZATION_SUMMARY.md) pour détails.

---

## 📚 Documentation Additionnelle

- **[SETUP_GUIDE.md](SETUP_GUIDE.md)** - Guide d'installation étape par étape
- **[BUGS_FIXED_SUMMARY.md](BUGS_FIXED_SUMMARY.md)** - Historique des corrections
- **[OPTIMIZATION_SUMMARY.md](OPTIMIZATION_SUMMARY.md)** - Optimisations performance

---

## 🤝 Structure des Fichiers Importants

### Backend

- [server.js](backend-node/server.js) - Point d'entrée serveur
- [src/db.js](backend-node/src/db.js) - Initialisation SQLite
- [src/routes/auth.js](backend-node/src/routes/auth.js) - Routes authentification
- [src/routes/uploads.js](backend-node/src/routes/uploads.js) - Routes uploads
- [src/middleware/auth.js](backend-node/src/middleware/auth.js) - Middleware JWT

### Android

- [AndroidManifest.xml](app/src/main/AndroidManifest.xml) - Configuration app
- [build.gradle](app/build.gradle) - Dépendances Gradle

---

## 📈 Roadmap Futur

- [ ] Intégration OAuth (Google, Facebook)
- [ ] Two-factor authentication (2FA)
- [ ] Notifications push
- [ ] Dashboard admin
- [ ] Aperçu PDF des documents
- [ ] Versioning documents
- [ ] API GraphQL alternative
- [ ] Tests unitaires complets

---

## 🔐 Sécurité

✅ Mots de passe hachés avec bcryptjs  
✅ JWT pour authentification stateless  
✅ Validation inputs côté backend  
✅ CORS configuré de façon restrictive  
✅ Limite fichiers uploads (5MB)  
✅ Nettoyage des données sensibles en logs  

**⚠️ Important**: Changer `JWT_SECRET` en production!

---

## 📞 Support & Contact

Pour questions ou problèmes:
1. Consulter [SETUP_GUIDE.md](SETUP_GUIDE.md)
2. Vérifier les logs backend: `npm run dev`
3. Activer debug mode Android dans Logcat

---

## 📄 License

MIT License - Libre d'utilisation pour usage personnel et commercial

---

**Dernière mise à jour**: 6 janvier 2026  
**Version**: 1.0.0  
**Status**: ✅ Production Ready

**Note:** `10.0.2.2` is the special IP address that maps to `localhost` on the Android emulator.

## Setup Instructions

1. **Open Project in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to this project directory

2. **Sync Gradle**
   - Android Studio will automatically sync Gradle dependencies
   - Wait for the sync to complete

3. **Setup Laravel Backend**
   - Navigate to `backend/` directory
   - Follow the installation guide in `backend/INSTALLATION.md`
   - Run `composer install`
   - Configure `.env` file with database credentials
   - Run `php artisan migrate`
   - Run `php artisan storage:link`
   - Start server: `php artisan serve`
   - API will be available at `http://localhost:8000`

4. **Configure Android App Connection**
   - The app connects to `http://10.0.2.2:8000/api/` when running on emulator
   - For physical device, change BASE_URL in `RetrofitClient.java` to your computer's IP address

5. **Run the App**
   - Connect an Android device or start an emulator (API 24+)
   - Click "Run" button in Android Studio
   - The app will install and launch

## Dependencies

- **Retrofit 2.9.0** - HTTP client for API calls
- **Room 2.6.1** - Local database
- **Glide 4.16.0** - Image loading and caching
- **Material Components** - Modern UI components
- **Activity Result API** - For handling activity results

## Permissions

The app requires the following permissions:
- `INTERNET` - For API calls
- `READ_EXTERNAL_STORAGE` - For selecting images (Android < 13)
- `READ_MEDIA_IMAGES` - For selecting images (Android 13+)

## Project Structure

```
APP4U/
├── app/                          # Android Application
│   ├── src/main/java/.../       # Java source code
│   ├── src/main/res/            # Resources (layouts, values)
│   └── build.gradle             # Android dependencies
├── backend/                      # Laravel API Backend
│   ├── app/
│   │   ├── Http/Controllers/Api/
│   │   │   ├── AuthController.php
│   │   │   └── DocumentController.php
│   │   └── Models/User.php
│   ├── database/migrations/     # Database migrations
│   ├── routes/api.php           # API routes
│   └── composer.json            # PHP dependencies
└── README.md                     # This file
```

## Backend API Documentation

See `backend/README.md` for complete API documentation including:
- All available endpoints
- Request/response formats
- Authentication requirements
- File upload specifications

## Quick Start Guide

### 1. Setup Backend (Laravel)
```bash
cd backend
composer install
cp .env.example .env
php artisan key:generate
# Configure .env with database credentials
php artisan migrate
php artisan storage:link
php artisan serve
```

### 2. Setup Android App
- Open project in Android Studio
- Sync Gradle dependencies
- Run on emulator or device

## Notes

- All Android code is written in **Java** (not Kotlin)
- The app uses `usesCleartextTraffic="true"` for HTTP connections (for development)
- For production, use HTTPS and remove cleartext traffic permission
- Room database allows main thread queries for simplicity (can be moved to background threads)
- Backend uses Laravel Sanctum for API authentication
- File uploads are stored in `storage/app/public/documents/`

## License

This project is created for educational purposes.

