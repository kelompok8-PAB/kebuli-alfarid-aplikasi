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
            $period = $request->input('period', 'bulanan');
            $startDate = $request->input('start_date');
            $endDate = $request->input('end_date');

            if (empty($startDate) || empty($endDate)) {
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

            $transaksis = Transaksi::whereBetween('tanggal', [$startDate, $endDate])->get();

            $totalPenjualan = (float) $transaksis->sum('total_harga');

            $totalPenjualanOffline = (float) $transaksis->filter(function ($t) {
                return strtolower($t->tipe_penjualan) === 'offline';
            })->sum('total_harga');

            $totalPenjualanOnline = (float) $transaksis->filter(function ($t) {
                $tipe = strtolower($t->tipe_penjualan);
                $channel = strtolower($t->channel ?? '');
                return $tipe !== 'offline' || !empty($channel);
            })->sum('total_harga');

            if ($totalPenjualanOnline == 0 && $totalPenjualan > $totalPenjualanOffline) {
                $totalPenjualanOnline = $totalPenjualan - $totalPenjualanOffline;
            }

            $pengeluarans = Pengeluaran::whereBetween('tanggal', [$startDate, $endDate])->get();
            $totalPengeluaran = (float) $pengeluarans->sum('jumlah');

            $labaBersih = $totalPenjualan - $totalPengeluaran;

            $penjualanByChannel = $transaksis->groupBy(function ($item) {
                return !empty($item->channel) ? strtolower($item->channel) : strtolower($item->tipe_penjualan);
            })->map(function ($group, $key) {
                return [
                    'tipe_penjualan' => $key,
                    'total' => (float) $group->sum('total_harga'),
                    'count' => $group->count()
                ];
            })->values();

            $pengeluaranByKategori = $pengeluarans->groupBy(function ($item) {
                return $item->kategori ?: 'Lainnya';
            })->map(function ($group, $key) {
                return [
                    'kategori' => $key,
                    'total' => (float) $group->sum('jumlah'),
                    'count' => $group->count()
                ];
            })->values();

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
                        'total_pemasukan' => $totalPenjualan,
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
