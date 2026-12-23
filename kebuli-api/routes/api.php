<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\DashboardController;
use App\Http\Controllers\Api\BahanBakuController;
use App\Http\Controllers\Api\MutasiStokController;
use App\Http\Controllers\Api\MenuController;
use App\Http\Controllers\Api\ResepController;
use App\Http\Controllers\Api\ProduksiController;
use App\Http\Controllers\Api\TransaksiController;
use App\Http\Controllers\Api\PengeluaranController;
use App\Http\Controllers\Api\UploadController;
use App\Http\Controllers\Api\LaporanController;
use App\Http\Controllers\Api\UserController;
use App\Http\Controllers\Api\OwnerReportController;

Route::prefix('auth')->group(function () {
    Route::post('login', [AuthController::class, 'login']);
    Route::post('register', [AuthController::class, 'register']);
});

Route::middleware(['auth:sanctum', 'owner.readonly'])->group(function () {
    Route::post('auth/logout', [AuthController::class, 'logout']);
    Route::get('dashboard', [DashboardController::class, 'index']);

    Route::apiResource('bahan-baku', BahanBakuController::class);
    Route::apiResource('mutasi-stok', MutasiStokController::class)->only(['index', 'store']);
    Route::apiResource('menu', MenuController::class);
    Route::apiResource('resep', ResepController::class)->only(['index', 'store', 'destroy']);
    Route::apiResource('produksi', ProduksiController::class)->only(['index', 'store']);
    Route::apiResource('transaksi', TransaksiController::class)->only(['index', 'store', 'show']);
    Route::apiResource('pengeluaran', PengeluaranController::class)->only(['index', 'store', 'update', 'destroy']);

    Route::post('upload/image', [UploadController::class, 'image']);

    Route::get('laporan/keuangan', [LaporanController::class, 'keuangan']);
    Route::get('laporan/operasional', [LaporanController::class, 'operasional']);

    Route::get('user/profile', [UserController::class, 'profile']);
    Route::put('user/profile', [UserController::class, 'updateProfile']);

    // Super Admin user management
    Route::apiResource('users', UserController::class)->except(['show', 'create', 'edit']);

    // =========================================================================
    // ROLE OWNER (READ-ONLY REPORTING & EXPORT)
    // =========================================================================
    Route::prefix('owner')->middleware('role:owner')->group(function () {
        Route::get('dashboard', [OwnerReportController::class, 'dashboard']);
        Route::get('dashboard/sales-chart', [OwnerReportController::class, 'salesChart']);
        Route::get('dashboard/finance-summary', [OwnerReportController::class, 'financeSummary']);
        Route::get('dashboard/recent-activities', [OwnerReportController::class, 'recentActivities']);

        Route::get('production', [OwnerReportController::class, 'production']);
        Route::get('production/history', [OwnerReportController::class, 'productionHistory']);
        Route::get('inventory', [OwnerReportController::class, 'inventory']);
        Route::get('inventory/movements', [OwnerReportController::class, 'inventoryMovements']);
        Route::get('inventory/minimum-stock', [OwnerReportController::class, 'inventoryMinimumStock']);

        Route::get('sales/summary', [OwnerReportController::class, 'salesSummary']);
        Route::get('sales/transactions', [OwnerReportController::class, 'salesTransactions']);
        Route::get('sales/products', [OwnerReportController::class, 'salesProducts']);

        Route::get('finance/summary', [OwnerReportController::class, 'financeSummary']);
        Route::get('finance/income', [OwnerReportController::class, 'financeIncome']);
        Route::get('finance/expenses', [OwnerReportController::class, 'financeExpenses']);

        Route::get('profile', [OwnerReportController::class, 'profile']);
        Route::get('export/{type}', [OwnerReportController::class, 'export']);
    });
});
