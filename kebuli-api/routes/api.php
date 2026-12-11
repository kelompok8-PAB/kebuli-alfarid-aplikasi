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
use App\Http\Controllers\Api\PemasukanController;
use App\Http\Controllers\Api\PengeluaranController;
use App\Http\Controllers\Api\LaporanController;
use App\Http\Controllers\Api\UserController;

Route::prefix('auth')->group(function () {
    Route::post('login', [AuthController::class, 'login']);
    Route::post('register', [AuthController::class, 'register']);
});

Route::middleware('auth:sanctum')->group(function () {
    Route::post('auth/logout', [AuthController::class, 'logout']);
    Route::get('dashboard', [DashboardController::class, 'index']);

    Route::apiResource('bahan-baku', BahanBakuController::class);
    Route::apiResource('mutasi-stok', MutasiStokController::class)->only(['index', 'store']);
    Route::apiResource('menu', MenuController::class);
    Route::apiResource('resep', ResepController::class)->only(['index', 'store', 'destroy']);
    Route::apiResource('produksi', ProduksiController::class)->only(['index', 'store']);
    Route::apiResource('transaksi', TransaksiController::class)->only(['index', 'store', 'show']);
    Route::apiResource('pemasukan', PemasukanController::class)->only(['index', 'store', 'destroy']);
    Route::apiResource('pengeluaran', PengeluaranController::class)->only(['index', 'store', 'destroy']);

    Route::get('laporan/keuangan', [LaporanController::class, 'keuangan']);
    Route::get('laporan/operasional', [LaporanController::class, 'operasional']);

    Route::get('user/profile', [UserController::class, 'profile']);
    Route::put('user/profile', [UserController::class, 'updateProfile']);

    // Super Admin user management
    Route::apiResource('users', UserController::class)->except(['show', 'create', 'edit']);
});
