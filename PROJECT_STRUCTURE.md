# Kebuli Alfarid Project Architecture & Structure

## 1. Android Application (`com.kebulalfarid.management`)
Located in `app/src/main/java/com/kebulalfarid/management/`:
- **data/model/**: Data classes (`User`, `BahanBaku`, `MutasiStok`, `Menu`, `Resep`, `Produksi`, `Transaksi`, `DetailTransaksi`, `Pengeluaran`, `ApiResponse`)
- **data/remote/**: Retrofit client & API definition (`ApiClient`, `ApiService`)
- **data/repository/**: Data repositories handling data streams and network calls (`AuthRepository`, `BahanBakuRepository`, `StokRepository`, `MenuRepository`, `ProduksiRepository`, `TransaksiRepository`, `KeuanganRepository`, `LaporanRepository`, `UserRepository`)
- **ui/auth/**: Authentication activities & ViewModels (`LoginActivity`, `LoginViewModel`, `RegisterActivity`, `RegisterViewModel`)
- **ui/dashboard/**: Dashboard (`DashboardActivity`, `DashboardViewModel`)
- **ui/bahanbaku/**: Raw materials management (`BahanBakuActivity`, `BahanBakuViewModel`, `FormBahanBakuActivity`)
- **ui/stok/**: Stock tracking (`StokActivity`, `StokViewModel`)
- **ui/menu/**: Menu management (`MenuActivity`, `MenuViewModel`)
- **ui/produksi/**: Production tracking (`ProduksiActivity`, `ProduksiViewModel`)
- **ui/penjualan/**: Sales / POS (`PenjualanActivity`, `PenjualanViewModel`)
- **ui/pemasukan/**: Income tracking (`PemasukanActivity`, `PemasukanViewModel`)
- **ui/pengeluaran/**: Expense tracking (`PengeluaranActivity`, `PengeluaranViewModel`)
- **ui/laporan/**: Financial & operational reports (`LaporanActivity`, `LaporanViewModel`)
- **ui/profile/**: User profile (`ProfileActivity`, `ProfileViewModel`)
- **utils/**: Utilities (`SessionManager`, `Constants`, `UserRole`, `UserSection`)

### Layouts (`app/src/main/res/layout/`)
`activity_login.xml`, `activity_register.xml`, `activity_dashboard.xml`, `activity_bahan_baku.xml`, `activity_form_bahan_baku.xml`, `activity_stok.xml`, `activity_menu.xml`, `activity_produksi.xml`, `activity_penjualan.xml`, `activity_pemasukan.xml`, `activity_pengeluaran.xml`, `activity_laporan.xml`, `activity_profile.xml`

## 2. Laravel Backend (`kebuli-api`)
Located in `kebuli-api/`:
- **app/Models/**: Eloquent ORM models (`User`, `BahanBaku`, `MutasiStok`, `Menu`, `Resep`, `Produksi`, `Transaksi`, `DetailTransaksi`, `Pengeluaran`)
- **app/Http/Controllers/Api/**: REST API controllers (`AuthController`, `DashboardController`, `BahanBakuController`, `MutasiStokController`, `MenuController`, `ResepController`, `ProduksiController`, `TransaksiController`, `PemasukanController`, `PengeluaranController`, `LaporanController`, `UserController`)
- **routes/api.php**: API route definitions
- **database/migrations/**: Database migrations for all 9 core entities
- **.env.example**: Environment configuration template with MySQL `kebuli` settings
