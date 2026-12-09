# Kebuli Alfarid API Documentation

Base URL: `http://localhost:8000/api/` (or `http://10.0.2.2:8000/api/` for Android Emulator)

## Authentication Endpoints
- `POST /api/auth/login`: Authenticate user and return token.
- `POST /api/auth/register`: Register new user account.
- `POST /api/auth/logout`: Revoke authentication token.

## Protected Endpoints (Requires Bearer Token)
- `GET /api/dashboard`: Summary statistics (total sales, stock levels, production count).
- **Bahan Baku (Raw Materials):**
  - `GET /api/bahan-baku`: List raw materials.
  - `POST /api/bahan-baku`: Add new raw material.
  - `GET /api/bahan-baku/{id}`: Get material details.
  - `PUT /api/bahan-baku/{id}`: Update material.
  - `DELETE /api/bahan-baku/{id}`: Delete material.
- **Mutasi Stok (Stock Mutation):**
  - `GET /api/mutasi-stok`: List stock mutations.
  - `POST /api/mutasi-stok`: Record stock in/out.
- **Menu:**
  - `GET /api/menu`: List menu items.
  - `POST /api/menu`: Add menu item.
  - `PUT /api/menu/{id}`: Update menu item.
  - `DELETE /api/menu/{id}`: Delete menu item.
- **Resep (Recipes):**
  - `GET /api/resep/{menuId}`: Get recipe ingredients for a menu.
  - `POST /api/resep`: Add recipe mapping.
  - `DELETE /api/resep/{id}`: Remove recipe component.
- **Produksi (Production):**
  - `GET /api/produksi`: List production logs.
  - `POST /api/produksi`: Record daily food preparation / production.
- **Transaksi (Sales / POS):**
  - `GET /api/transaksi`: List sales transactions.
  - `POST /api/transaksi`: Create new sales transaction with detail items.
  - `GET /api/transaksi/{id}`: Get transaction details.
- **Keuangan (Finance):**
  - `GET /api/pemasukan`: List cash in / income.
  - `POST /api/pemasukan`: Add income record.
  - `GET /api/pengeluaran`: List expenses.
  - `POST /api/pengeluaran`: Record expense.
  - `DELETE /api/pengeluaran/{id}`: Delete expense record.
- **Laporan (Reporting):**
  - `GET /api/laporan/keuangan`: Financial summary (income vs expense).
  - `GET /api/laporan/operasional`: Operational report (stock usage & production summary).
- **User Profile:**
  - `GET /api/user/profile`: Get logged-in user profile.
  - `PUT /api/user/profile`: Update user profile.
