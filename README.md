# Kebuli Alfarid Management System

Kebuli Alfarid Management is an integrated course project consisting of an Android Mobile Application and a Laravel REST API Backend designed for managing restaurant inventory, production, sales (POS), finance, and reporting for Kebuli Alfarid.

## Project Structure
- `app/`: Android Application (`com.kebulalfarid.management`) built with Jetpack Compose / XML, Material 3, Retrofit, Coroutines, and MVVM Architecture.
- `kebuli-api/`: Laravel REST API Backend providing endpoints for authentication (Sanctum), inventory, menu, production, transactions, and financial reporting connected to MySQL database `kebuli`.

## How to Run

### Backend (`kebuli-api`)
1. Ensure PHP and Composer are installed.
2. Navigate to `kebuli-api`:
   ```bash
   cd kebuli-api
   ```
3. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
4. Configure database settings in `.env` (`DB_DATABASE=kebuli`, `DB_USERNAME=root`, `DB_PASSWORD=`).
5. Install dependencies and generate application key:
   ```bash
   composer install
   php artisan key:generate
   ```
6. Run migrations:
   ```bash
   php artisan migrate
   ```
7. Start the development server:
   ```bash
   php artisan serve
   ```

### Android App (`app`)
1. Open project root (`C:/Users/Lenovo/AndroidStudioProjects/KebuliAlfaridAplikasi`) in Android Studio.
2. Sync project with Gradle files.
3. Run the app on an Android Emulator or physical device (`http://10.0.2.2:8000/api/` points to localhost backend).
