<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Transaksi;
use App\Models\PemasukanLain;
use App\Models\Pengeluaran;
use Illuminate\Http\Request;

class LaporanController extends Controller
{
    public function keuangan(Request $request)
    {
        $startDate = $request->input('start_date', now()->startOfMonth()->toDateString());
        $endDate = $request->input('end_date', now()->endOfMonth()->toDateString());

        $totalPenjualan = Transaksi::whereBetween('tanggal', [$startDate, $endDate])->sum('total_harga');
        $totalPemasukanLain = PemasukanLain::whereBetween('tanggal', [$startDate, $endDate])->sum('jumlah');
        $totalPengeluaran = Pengeluaran::whereBetween('tanggal', [$startDate, $endDate])->sum('jumlah');

        $totalPemasukan = $totalPenjualan + $totalPemasukanLain;
        $labaBersih = $totalPemasukan - $totalPengeluaran;

        $penjualanByTipe = Transaksi::whereBetween('tanggal', [$startDate, $endDate])
            ->selectRaw('tipe_penjualan, sum(total_harga) as total, count(*) as count')
            ->groupBy('tipe_penjualan')
            ->get();

        $pengeluaranByKategori = Pengeluaran::whereBetween('tanggal', [$startDate, $endDate])
            ->selectRaw('kategori, sum(jumlah) as total, count(*) as count')
            ->groupBy('kategori')
            ->get();

        return response()->json([
            'success' => true,
            'data' => [
                'periode' => [
                    'start_date' => $startDate,
                    'end_date' => $endDate,
                ],
                'summary' => [
                    'total_penjualan' => $totalPenjualan,
                    'total_pemasukan_lain' => $totalPemasukanLain,
                    'total_pemasukan' => $totalPemasukan,
                    'total_pengeluaran' => $totalPengeluaran,
                    'laba_bersih' => $labaBersih,
                ],
                'breakdown_penjualan' => $penjualanByTipe,
                'breakdown_pengeluaran' => $pengeluaranByKategori,
            ]
        ]);
    }
}
