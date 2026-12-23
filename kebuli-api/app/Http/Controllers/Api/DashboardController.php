<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\BahanBaku;
use App\Models\Menu;
use App\Models\Produksi;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Schema;

class DashboardController extends Controller
{
    public function index(Request $request)
    {
        $hasStokMin = Schema::hasColumn('bahan_bakus', 'stok_minimum');
        $bahanList = BahanBaku::orderBy('stok', 'asc')->get();
        $stokMenipis = $bahanList->filter(function (BahanBaku $b) use ($hasStokMin) {
            $min = $hasStokMin ? (float) ($b->stok_minimum ?? 5) : 5.0;
            return (float) $b->stok <= $min;
        })->values();

        return response()->json([
            'success' => true,
            'message' => 'Dashboard summary berhasil dimuat',
            'data' => [
                'total_bahan' => $bahanList->count(),
                'total_menu' => Menu::count(),
                'stok_menipis' => $stokMenipis->count(),
                'total_produksi_hari_ini' => (int) Produksi::where('tanggal', now()->toDateString())->sum('jumlah_produksi'),
            ],
        ]);
    }
}
