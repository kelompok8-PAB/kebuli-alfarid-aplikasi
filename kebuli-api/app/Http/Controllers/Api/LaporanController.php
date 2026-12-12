<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Transaksi;
use App\Models\Pengeluaran;
use Illuminate\Http\Request;
use Carbon\Carbon;
use Throwable;

class LaporanController extends Controller
{
    public function keuangan(Request $request)
    {
        try {
            $period = $request->input('period', 'bulanan'); // bulanan, tahunan, harian
            $startDate = $request->input('start_date');
            $endDate = $request->input('end_date');

            if (! $startDate || ! $endDate) {
                if ($period === 'tahunan') {
                    $startDate = Carbon::now()->startOfYear()->toDateString();
                    $endDate = Carbon::now()->endOfYear()->toDateString();
                } elseif ($period === 'harian') {
                    $startDate = Carbon::now()->toDateString();
                    $endDate = Carbon::now()->toDateString();
                } else {
                    $startDate = Carbon::now()->startOfMonth()->toDateString();
                    $endDate = Carbon::now()->endOfMonth()->toDateString();
                }
            }

            $penjualanQuery = Transaksi::whereBetween('tanggal', [$startDate, $endDate]);

            $totalPenjualan = (clone $penjualanQuery)->sum('total_harga');

            $totalPenjualanOffline = (clone $penjualanQuery)
                ->where('tipe_penjualan', 'offline')
                ->sum('total_harga');

            $totalPenjualanOnline = (clone $penjualanQuery)
                ->where('tipe_penjualan', '!=', 'offline')
                ->sum('total_harga');

            if ($totalPenjualanOnline == 0 && $totalPenjualan > $totalPenjualanOffline) {
                $totalPenjualanOnline = $totalPenjualan - $totalPenjualanOffline;
            }

            $totalPengeluaran = Pengeluaran::whereBetween('tanggal', [$startDate, $endDate])->sum('jumlah');

            $totalPemasukan = $totalPenjualan;
            $labaBersih = $totalPemasukan - $totalPengeluaran;

            $penjualanByChannel = Transaksi::whereBetween('tanggal', [$startDate, $endDate])
                ->select('tipe_penjualan')
                ->selectRaw('sum(total_harga) as total, count(*) as count')
                ->groupBy('tipe_penjualan')
                ->get();

            $pengeluaranByKategori = Pengeluaran::whereBetween('tanggal', [$startDate, $endDate])
                ->select('kategori')
                ->selectRaw('sum(jumlah) as total, count(*) as count')
                ->groupBy('kategori')
                ->get();

            return response()->json([
                'success' => true,
                'data' => [
                    'periode' => [
                        'start_date' => $startDate,
                        'end_date' => $endDate,
                        'type' => $period,
                    ],
                    'summary' => [
                        'total_penjualan' => $totalPenjualan,
                        'total_penjualan_offline' => $totalPenjualanOffline,
                        'total_penjualan_online' => $totalPenjualanOnline,
                        'total_pemasukan' => $totalPemasukan,
                        'total_pengeluaran' => $totalPengeluaran,
                        'laba_bersih' => $labaBersih,
                    ],
                    'breakdown_penjualan' => $penjualanByChannel,
                    'breakdown_pengeluaran' => $pengeluaranByKategori,
                ]
            ]);
        } catch (Throwable $e) {
            return response()->json([
                'success' => false,
                'message' => 'Error Laporan Keuangan (500): ' . $e->getMessage()
            ], 500);
        }
    }
}
