<<<<<<< HEAD
# Kebuli Alfarid Management System

Kebuli Alfarid Management is an integrated course project consisting of an Android Mobile Application and a Laravel REST API Backend designed for managing restaurant inventory, production, sales (POS), finance, and reporting for Kebuli Alfarid.

## Project Structure
- `app/`: Android Application (`com.kebulalfarid.management`) built with Jetpack Compose, Material 3, Retrofit, Coroutines, and Architecture Components.
- `kebuli-api/`: Laravel REST API Backend providing endpoints for authentication, inventory, menu, production, transactions, and financial reporting.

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
4. Configure database settings in `.env` (`DB_DATABASE=kebuli`).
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
=======
# Welcome to your organization's demo respository
This code repository (or "repo") is designed to demonstrate the best GitHub has to offer with the least amount of noise.

The repo includes an `index.html` file (so it can render a web page), two GitHub Actions workflows, and a CSS stylesheet dependency.
>>>>>>> 75d24b77d04d6f7b37955bbdb79b2af8b4357e6b
