<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\BahanBaku;
use App\Models\DetailTransaksi;
use App\Models\MutasiStok;
use App\Models\Pengeluaran;
use App\Models\Produksi;
use App\Models\Transaksi;
use App\Services\SimpleXlsxExporter;
use Carbon\Carbon;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;
use Throwable;

class OwnerReportController extends Controller
{
    private const VALID_TRANSAKSI_STATUSES = ['completed', 'selesai', 'paid', 'lunas'];
    private const ONLINE_TIPES = ['online', 'gofood', 'grabfood', 'shopeefood'];
    private const DEFAULT_MIN_STOCK = 10.0;

    // =========================================================================
    // 1. DASHBOARD OWNER
    // =========================================================================

    public function dashboard(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $minStock = $this->resolveMinStock($request);

            // Sales summary (valid transactions only)
            $salesBase = $this->validTransaksiQuery($period);
            $totalPenjualan = (float) (clone $salesBase)->sum('total_harga');
            $totalTransaksi = (int) (clone $salesBase)->count();
            $totalOffline = (float) (clone $salesBase)->where('tipe_penjualan', 'offline')->sum('total_harga');
            $totalOnline = (float) (clone $salesBase)->whereIn('tipe_penjualan', self::ONLINE_TIPES)->sum('total_harga');
            $countOffline = (int) (clone $salesBase)->where('tipe_penjualan', 'offline')->count();
            $countOnline = (int) (clone $salesBase)->whereIn('tipe_penjualan', self::ONLINE_TIPES)->count();

            // Production summary
            $produksiBase = $this->applyPeriod(Produksi::query(), 'tanggal', $period);
            $totalProduksi = (int) (clone $produksiBase)->sum('jumlah_produksi');
            $jumlahMenuDiproduksi = (int) (clone $produksiBase)->distinct('menu_id')->count('menu_id');

            // Finance summary (single source of truth: valid transactions & pengeluaran)
            $totalPemasukan = $totalPenjualan;
            $totalPengeluaran = (float) $this->applyPeriod(Pengeluaran::query(), 'tanggal', $period)->sum('jumlah');
            $selisih = $totalPemasukan - $totalPengeluaran;

            // Inventory summary
            $allBahan = BahanBaku::orderBy('stok', 'asc')->get();
            $totalBahanBaku = $allBahan->count();
            $lowStockItems = $allBahan->filter(fn ($b) => (float) $b->stok <= $minStock)->values();
            $nearMinItems = $allBahan->filter(fn ($b) => (float) $b->stok > $minStock && (float) $b->stok <= ($minStock * 2))->values();
            $attentionItems = $allBahan->filter(fn ($b) => (float) $b->stok <= ($minStock * 2))
                ->take(8)
                ->map(fn ($b) => $this->formatBahanBaku($b, $minStock))
                ->values();

            return response()->json([
                'success' => true,
                'message' => 'Data dashboard owner berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'summary' => [
                        'total_penjualan' => $totalPenjualan,
                        'total_transaksi' => $totalTransaksi,
                        'total_produksi' => $totalProduksi,
                        'jumlah_menu_diproduksi' => $jumlahMenuDiproduksi,
                        'total_pemasukan' => $totalPemasukan,
                        'total_pengeluaran' => $totalPengeluaran,
                        'selisih_keuangan' => $selisih,
                        'total_bahan_baku' => $totalBahanBaku,
                        'jumlah_stok_minimum' => $lowStockItems->count(),
                        'jumlah_hampir_minimum' => $nearMinItems->count(),
                        'batas_minimum_default' => $minStock,
                    ],
                    'sales_trend' => $this->buildSalesTrend($period),
                    'online_vs_offline' => [
                        'online' => $totalOnline,
                        'offline' => $totalOffline,
                        'online_count' => $countOnline,
                        'offline_count' => $countOffline,
                        'total' => $totalPenjualan,
                    ],
                    'finance_summary' => [
                        'total_pemasukan' => $totalPemasukan,
                        'total_pengeluaran' => $totalPengeluaran,
                        'selisih' => $selisih,
                    ],
                    'inventory_summary' => [
                        'total_bahan_baku' => $totalBahanBaku,
                        'jumlah_stok_minimum' => $lowStockItems->count(),
                        'jumlah_hampir_minimum' => $nearMinItems->count(),
                        'batas_minimum' => $minStock,
                        'attention_items' => $attentionItems,
                    ],
                    'recent_activities' => $this->buildRecentActivities($period),
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat dashboard owner', $e);
        }
    }

    public function salesChart(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $salesBase = $this->validTransaksiQuery($period);
            $totalOffline = (float) (clone $salesBase)->where('tipe_penjualan', 'offline')->sum('total_harga');
            $totalOnline = (float) (clone $salesBase)->whereIn('tipe_penjualan', self::ONLINE_TIPES)->sum('total_harga');

            return response()->json([
                'success' => true,
                'message' => 'Grafik penjualan berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'sales_trend' => $this->buildSalesTrend($period),
                    'online_vs_offline' => [
                        'online' => $totalOnline,
                        'offline' => $totalOffline,
                        'total' => $totalOnline + $totalOffline,
                    ],
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat grafik penjualan', $e);
        }
    }

    public function financeSummary(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $totalPemasukan = (float) $this->validTransaksiQuery($period)->sum('total_harga');
            $totalPengeluaran = (float) $this->applyPeriod(Pengeluaran::query(), 'tanggal', $period)->sum('jumlah');
            $selisih = $totalPemasukan - $totalPengeluaran;

            $pengeluaranByKategori = $this->applyPeriod(Pengeluaran::query(), 'tanggal', $period)
                ->select('kategori')
                ->selectRaw('SUM(jumlah) as total, COUNT(*) as count')
                ->groupBy('kategori')
                ->orderByDesc('total')
                ->get()
                ->map(fn ($row) => [
                    'kategori' => $row->kategori,
                    'total' => (float) $row->total,
                    'count' => (int) $row->count,
                ]);

            return response()->json([
                'success' => true,
                'message' => 'Ringkasan keuangan berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'summary' => [
                        'total_pemasukan' => $totalPemasukan,
                        'total_pengeluaran' => $totalPengeluaran,
                        'selisih' => $selisih,
                    ],
                    'breakdown_pengeluaran' => $pengeluaranByKategori,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat ringkasan keuangan', $e);
        }
    }

    public function recentActivities(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            return response()->json([
                'success' => true,
                'message' => 'Aktivitas terbaru berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'recent_activities' => $this->buildRecentActivities($period),
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat aktivitas terbaru', $e);
        }
    }

    // =========================================================================
    // 2. PRODUKSI & PERSEDIAAN
    // =========================================================================

    public function production(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $search = trim((string) $request->input('search', ''));

            $query = $this->applyPeriod(Produksi::with('menu'), 'tanggal', $period);
            if ($search !== '') {
                $query->whereHas('menu', function ($q) use ($search) {
                    $q->where('nama_menu', 'like', "%{$search}%")
                      ->orWhere('kategori', 'like', "%{$search}%");
                });
            }

            $rows = $query->orderByDesc('tanggal')->orderByDesc('id')->get();
            $totalProduksi = (int) $rows->sum('jumlah_produksi');
            $jumlahMenu = (int) $rows->pluck('menu_id')->unique()->count();

            $history = $rows->map(fn ($p) => [
                'id' => $p->id,
                'tanggal' => $p->tanggal,
                'menu_id' => $p->menu_id,
                'nama_menu' => $p->menu?->nama_menu ?? 'Menu #' . $p->menu_id,
                'kategori' => $p->menu?->kategori ?? '-',
                'jumlah_produksi' => (int) $p->jumlah_produksi,
                'satuan' => 'porsi',
                'keterangan' => 'Produksi ' . ($p->menu?->nama_menu ?? 'Menu'),
            ])->values();

            return response()->json([
                'success' => true,
                'message' => 'Laporan produksi berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'summary' => [
                        'total_produksi' => $totalProduksi,
                        'jumlah_menu_diproduksi' => $jumlahMenu,
                        'jumlah_catatan' => $history->count(),
                    ],
                    'history' => $history,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat laporan produksi', $e);
        }
    }

    public function productionHistory(Request $request)
    {
        return $this->production($request);
    }

    public function inventory(Request $request)
    {
        try {
            $minStock = $this->resolveMinStock($request);
            $search = trim((string) $request->input('search', ''));

            $query = BahanBaku::query();
            if ($search !== '') {
                $query->where(function ($q) use ($search) {
                    $q->where('nama_bahan', 'like', "%{$search}%")
                      ->orWhere('satuan', 'like', "%{$search}%");
                });
            }

            $items = $query->orderBy('nama_bahan', 'asc')->get()
                ->map(fn ($b) => $this->formatBahanBaku($b, $minStock))
                ->values();

            $minCount = $items->where('status_kode', 'minimum')->count();
            $nearCount = $items->where('status_kode', 'hampir_minimum')->count();
            $normalCount = $items->where('status_kode', 'normal')->count();

            return response()->json([
                'success' => true,
                'message' => 'Daftar bahan baku berhasil dimuat',
                'data' => [
                    'summary' => [
                        'total_bahan_baku' => $items->count(),
                        'jumlah_stok_minimum' => $minCount,
                        'jumlah_hampir_minimum' => $nearCount,
                        'jumlah_normal' => $normalCount,
                        'batas_minimum' => $minStock,
                    ],
                    'items' => $items,
                ],
            ]);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat daftar bahan baku', $e);
        }
    }

    public function inventoryMovements(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $search = trim((string) $request->input('search', ''));
            $tipe = trim((string) $request->input('tipe', ''));

            $query = $this->applyPeriod(MutasiStok::with('bahanBaku'), 'tanggal', $period);

            if ($tipe !== '' && in_array(strtolower($tipe), ['masuk', 'keluar'], true)) {
                $query->whereRaw('LOWER(tipe) = ?', [strtolower($tipe)]);
            }

            if ($search !== '') {
                $query->where(function ($q) use ($search) {
                    $q->where('keterangan', 'like', "%{$search}%")
                      ->orWhere('tipe', 'like', "%{$search}%")
                      ->orWhereHas('bahanBaku', fn ($b) => $b->where('nama_bahan', 'like', "%{$search}%"));
                });
            }

            $rows = $query->orderByDesc('tanggal')->orderByDesc('id')->get();
            $items = $rows->map(fn ($m) => [
                'id' => $m->id,
                'tanggal' => $m->tanggal,
                'bahan_baku_id' => $m->bahan_baku_id,
                'nama_bahan' => $m->bahanBaku?->nama_bahan ?? 'Bahan #' . $m->bahan_baku_id,
                'satuan' => $m->bahanBaku?->satuan ?? '-',
                'tipe' => strtolower((string) $m->tipe),
                'jumlah' => (float) $m->jumlah,
                'keterangan' => $m->keterangan ?: '-',
            ])->values();

            $totalMasuk = (float) $items->where('tipe', 'masuk')->sum('jumlah');
            $totalKeluar = (float) $items->where('tipe', 'keluar')->sum('jumlah');

            return response()->json([
                'success' => true,
                'message' => 'Riwayat mutasi stok berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'summary' => [
                        'total_aktivitas' => $items->count(),
                        'total_masuk' => $totalMasuk,
                        'total_keluar' => $totalKeluar,
                    ],
                    'items' => $items,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat riwayat mutasi stok', $e);
        }
    }

    public function inventoryMinimumStock(Request $request)
    {
        try {
            $minStock = $this->resolveMinStock($request);
            $includeNear = filter_var($request->input('include_near', true), FILTER_VALIDATE_BOOLEAN);

            $threshold = $includeNear ? ($minStock * 2) : $minStock;
            $items = BahanBaku::where('stok', '<=', $threshold)
                ->orderBy('stok', 'asc')
                ->get()
                ->map(fn ($b) => $this->formatBahanBaku($b, $minStock))
                ->values();

            return response()->json([
                'success' => true,
                'message' => 'Daftar stok minimum berhasil dimuat',
                'data' => [
                    'batas_minimum' => $minStock,
                    'total_minimum' => $items->where('status_kode', 'minimum')->count(),
                    'total_hampir_minimum' => $items->where('status_kode', 'hampir_minimum')->count(),
                    'items' => $items,
                ],
            ]);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat data stok minimum', $e);
        }
    }

    // =========================================================================
    // 3. LAPORAN PENJUALAN
    // =========================================================================

    public function salesSummary(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $salesBase = $this->validTransaksiQuery($period);

            $totalPenjualan = (float) (clone $salesBase)->sum('total_harga');
            $jumlahTransaksi = (int) (clone $salesBase)->count();
            $totalOffline = (float) (clone $salesBase)->where('tipe_penjualan', 'offline')->sum('total_harga');
            $totalOnline = (float) (clone $salesBase)->whereIn('tipe_penjualan', self::ONLINE_TIPES)->sum('total_harga');
            $countOffline = (int) (clone $salesBase)->where('tipe_penjualan', 'offline')->count();
            $countOnline = (int) (clone $salesBase)->whereIn('tipe_penjualan', self::ONLINE_TIPES)->count();

            $byChannel = (clone $salesBase)
                ->selectRaw("CASE WHEN tipe_penjualan = 'offline' THEN 'offline' ELSE COALESCE(NULLIF(channel, ''), tipe_penjualan) END as channel_name")
                ->selectRaw('SUM(total_harga) as total, COUNT(*) as count')
                ->groupBy('channel_name')
                ->orderByDesc('total')
                ->get()
                ->map(fn ($r) => [
                    'channel' => $r->channel_name,
                    'total' => (float) $r->total,
                    'count' => (int) $r->count,
                ]);

            return response()->json([
                'success' => true,
                'message' => 'Ringkasan penjualan berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'summary' => [
                        'total_penjualan_online' => $totalOnline,
                        'total_penjualan_offline' => $totalOffline,
                        'jumlah_transaksi_online' => $countOnline,
                        'jumlah_transaksi_offline' => $countOffline,
                        'jumlah_transaksi' => $jumlahTransaksi,
                        'total_keseluruhan' => $totalPenjualan,
                    ],
                    'breakdown_channel' => $byChannel,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat ringkasan penjualan', $e);
        }
    }

    public function salesTransactions(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $search = trim((string) $request->input('search', ''));
            $tipe = strtolower(trim((string) $request->input('tipe', '')));

            $query = $this->applyPeriod(Transaksi::with(['user', 'details.menu']), 'tanggal', $period);

            if ($tipe === 'offline') {
                $query->where('tipe_penjualan', 'offline');
            } elseif ($tipe === 'online') {
                $query->whereIn('tipe_penjualan', self::ONLINE_TIPES);
            }

            if ($search !== '') {
                $numericSearch = preg_replace('/[^0-9]/', '', $search);
                $query->where(function ($q) use ($search, $numericSearch) {
                    $q->where('metode_pembayaran', 'like', "%{$search}%")
                      ->orWhere('tipe_penjualan', 'like', "%{$search}%")
                      ->orWhere('channel', 'like', "%{$search}%")
                      ->orWhere('catatan', 'like', "%{$search}%")
                      ->orWhere('status', 'like', "%{$search}%");
                    if ($numericSearch !== '') {
                        $q->orWhere('id', (int) $numericSearch);
                    }
                });
            }

            $rows = $query->orderByDesc('tanggal')->orderByDesc('id')->get();
            $items = $rows->map(fn ($t) => $this->formatTransaksi($t))->values();

            return response()->json([
                'success' => true,
                'message' => 'Riwayat transaksi berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'total_records' => $items->count(),
                    'items' => $items,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat riwayat transaksi', $e);
        }
    }

    public function salesProducts(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $search = trim((string) $request->input('search', ''));

            $query = DetailTransaksi::query()
                ->join('transaksis', 'detail_transaksis.transaksi_id', '=', 'transaksis.id')
                ->join('menus', 'detail_transaksis.menu_id', '=', 'menus.id')
                ->whereIn(DB::raw('LOWER(transaksis.status)'), self::VALID_TRANSAKSI_STATUSES);

            if ($period['start_date'] && $period['end_date']) {
                $query->whereBetween('transaksis.tanggal', [$period['start_date'], $period['end_date']]);
            }

            if ($search !== '') {
                $query->where(function ($q) use ($search) {
                    $q->where('menus.nama_menu', 'like', "%{$search}%")
                      ->orWhere('menus.kategori', 'like', "%{$search}%");
                });
            }

            $rows = $query
                ->select(
                    'menus.id as menu_id',
                    'menus.nama_menu',
                    'menus.kategori',
                    DB::raw('SUM(detail_transaksis.jumlah) as jumlah_terjual'),
                    DB::raw('SUM(detail_transaksis.subtotal) as total_penjualan')
                )
                ->groupBy('menus.id', 'menus.nama_menu', 'menus.kategori')
                ->orderByDesc('jumlah_terjual')
                ->orderByDesc('total_penjualan')
                ->get()
                ->map(fn ($r) => [
                    'menu_id' => (int) $r->menu_id,
                    'nama_menu' => $r->nama_menu,
                    'kategori' => $r->kategori,
                    'jumlah_terjual' => (int) $r->jumlah_terjual,
                    'total_penjualan' => (float) $r->total_penjualan,
                ])
                ->values();

            return response()->json([
                'success' => true,
                'message' => 'Rincian menu terjual berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'total_qty' => (int) $rows->sum('jumlah_terjual'),
                    'total_nilai' => (float) $rows->sum('total_penjualan'),
                    'items' => $rows,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat rincian menu terjual', $e);
        }
    }

    // =========================================================================
    // 4. LAPORAN KEUANGAN
    // =========================================================================

    public function financeIncome(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $search = trim((string) $request->input('search', ''));

            $query = $this->validTransaksiQuery($period)->with('user');
            if ($search !== '') {
                $query->where(function ($q) use ($search) {
                    $q->where('tipe_penjualan', 'like', "%{$search}%")
                      ->orWhere('channel', 'like', "%{$search}%")
                      ->orWhere('metode_pembayaran', 'like', "%{$search}%")
                      ->orWhere('catatan', 'like', "%{$search}%");
                });
            }

            $rows = $query->orderByDesc('tanggal')->orderByDesc('id')->get();
            $items = $rows->map(function ($t) {
                $isOffline = $t->tipe_penjualan === 'offline';
                $channelLabel = $isOffline
                    ? 'Penjualan Offline (Kasir)'
                    : 'Penjualan Online (' . strtoupper($t->channel ?: $t->tipe_penjualan) . ')';

                return [
                    'id' => $t->id,
                    'nomor_transaksi' => $this->formatNomorTransaksi($t->id, $t->tanggal),
                    'tanggal' => $t->tanggal,
                    'sumber' => $channelLabel,
                    'metode_pembayaran' => $t->metode_pembayaran,
                    'nominal' => (float) $t->total_harga,
                ];
            })->values();

            return response()->json([
                'success' => true,
                'message' => 'Daftar pemasukan berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'total_pemasukan' => (float) $items->sum('nominal'),
                    'items' => $items,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat daftar pemasukan', $e);
        }
    }

    public function financeExpenses(Request $request)
    {
        try {
            $period = $this->resolvePeriod($request);
            $search = trim((string) $request->input('search', ''));

            $query = $this->applyPeriod(Pengeluaran::with('user'), 'tanggal', $period);
            if ($search !== '') {
                $query->where(function ($q) use ($search) {
                    $q->where('kategori', 'like', "%{$search}%")
                      ->orWhere('keterangan', 'like', "%{$search}%");
                });
            }

            $rows = $query->orderByDesc('tanggal')->orderByDesc('id')->get();
            $items = $rows->map(fn ($p) => [
                'id' => $p->id,
                'tanggal' => $p->tanggal,
                'kategori' => $p->kategori,
                'keterangan' => $p->keterangan,
                'nominal' => (float) $p->jumlah,
                'dicatat_oleh' => $p->user?->name ?? '-',
                'bukti_url' => $p->bukti_path ? asset('storage/' . $p->bukti_path) : null,
            ])->values();

            return response()->json([
                'success' => true,
                'message' => 'Daftar pengeluaran berhasil dimuat',
                'data' => [
                    'periode' => $period,
                    'total_pengeluaran' => (float) $items->sum('nominal'),
                    'items' => $items,
                ],
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal memuat daftar pengeluaran', $e);
        }
    }

    // =========================================================================
    // 5. PROFIL OWNER (READ-ONLY)
    // =========================================================================

    public function profile(Request $request)
    {
        $user = $request->user();
        return response()->json([
            'success' => true,
            'message' => 'Profil owner berhasil dimuat',
            'data' => [
                'id' => $user->id,
                'name' => $user->name,
                'email' => $user->email,
                'role' => $user->role,
                'role_label' => 'Owner (Read-Only)',
                'created_at' => optional($user->created_at)->toDateTimeString(),
            ],
        ]);
    }

    // =========================================================================
    // 6. EXPORT EXCEL (.xlsx) & CSV (.csv)
    // =========================================================================

    public function export(Request $request, string $type)
    {
        try {
            $type = strtolower($type);
            $format = strtolower((string) $request->input('format', 'xlsx'));

            if (! in_array($format, ['xlsx', 'csv'], true)) {
                return response()->json([
                    'success' => false,
                    'message' => 'Format export harus xlsx atau csv.',
                ], 422);
            }

            $period = $this->resolvePeriod($request);
            $minStock = $this->resolveMinStock($request);

            switch ($type) {
                case 'produksi':
                    $sheetName = 'Laporan Produksi';
                    $headers = ['Tanggal', 'Nama Menu', 'Kategori', 'Jumlah Produksi', 'Satuan', 'Keterangan'];
                    $rows = $this->applyPeriod(Produksi::with('menu'), 'tanggal', $period)
                        ->orderByDesc('tanggal')->orderByDesc('id')->get()
                        ->map(fn ($p) => [
                            $p->tanggal,
                            $p->menu?->nama_menu ?? 'Menu #' . $p->menu_id,
                            $p->menu?->kategori ?? '-',
                            (int) $p->jumlah_produksi,
                            'porsi',
                            $p->keterangan ?: '-',
                        ])->all();
                    $filePrefix = 'laporan_produksi';
                    break;

                case 'persediaan':
                    $sheetName = 'Laporan Persediaan';
                    $headers = ['Nama Bahan Baku', 'Satuan', 'Stok Tersedia', 'Batas Minimum', 'Status Stok'];
                    $rows = BahanBaku::orderBy('nama_bahan', 'asc')->get()
                        ->map(function ($b) use ($minStock) {
                            $f = $this->formatBahanBaku($b, $minStock);
                            return [
                                $f['nama_bahan'],
                                $f['satuan'],
                                $f['stok'],
                                $f['batas_minimum'],
                                $f['status_label'],
                            ];
                        })->all();
                    $filePrefix = 'laporan_persediaan';
                    break;

                case 'penjualan':
                    $sheetName = 'Laporan Penjualan';
                    $headers = ['Nama Menu', 'Kategori', 'Jumlah Terjual', 'Total Penjualan (Rp)'];
                    $q = DetailTransaksi::query()
                        ->join('transaksis', 'detail_transaksis.transaksi_id', '=', 'transaksis.id')
                        ->join('menus', 'detail_transaksis.menu_id', '=', 'menus.id')
                        ->whereIn(DB::raw('LOWER(transaksis.status)'), self::VALID_TRANSAKSI_STATUSES);
                    if ($period['start_date'] && $period['end_date']) {
                        $q->whereBetween('transaksis.tanggal', [$period['start_date'], $period['end_date']]);
                    }
                    $rows = $q->select(
                        'menus.nama_menu',
                        'menus.kategori',
                        DB::raw('SUM(detail_transaksis.jumlah) as qty'),
                        DB::raw('SUM(detail_transaksis.subtotal) as total')
                    )
                        ->groupBy('menus.id', 'menus.nama_menu', 'menus.kategori')
                        ->orderByDesc('qty')
                        ->get()
                        ->map(fn ($r) => [
                            $r->nama_menu,
                            $r->kategori,
                            (int) $r->qty,
                            (float) $r->total,
                        ])->all();
                    $filePrefix = 'laporan_penjualan';
                    break;

                case 'transaksi':
                    $sheetName = 'Riwayat Transaksi';
                    $headers = ['No Transaksi', 'Tanggal', 'Jenis', 'Channel', 'Metode Pembayaran', 'Total (Rp)', 'Status'];
                    $rows = $this->applyPeriod(Transaksi::query(), 'tanggal', $period)
                        ->orderByDesc('tanggal')->orderByDesc('id')->get()
                        ->map(function ($t) {
                            $f = $this->formatTransaksi($t);
                            return [
                                $f['nomor_transaksi'],
                                $f['tanggal'],
                                $f['jenis_label'],
                                $f['channel_label'],
                                $f['metode_pembayaran'],
                                $f['total_harga'],
                                $f['status'],
                            ];
                        })->all();
                    $filePrefix = 'riwayat_transaksi';
                    break;

                case 'keuangan':
                    $sheetName = 'Laporan Keuangan';
                    $headers = ['Tanggal', 'Tipe', 'Sumber / Kategori', 'Keterangan', 'Nominal (Rp)'];
                    $incomeRows = $this->validTransaksiQuery($period)
                        ->orderByDesc('tanggal')->orderByDesc('id')->get()
                        ->map(fn ($t) => [
                            $t->tanggal,
                            'Pemasukan',
                            $t->tipe_penjualan === 'offline'
                                ? 'Penjualan Offline'
                                : 'Penjualan Online (' . strtoupper($t->channel ?: $t->tipe_penjualan) . ')',
                            $this->formatNomorTransaksi($t->id, $t->tanggal) . ' - ' . $t->metode_pembayaran,
                            (float) $t->total_harga,
                        ])->all();

                    $expenseRows = $this->applyPeriod(Pengeluaran::query(), 'tanggal', $period)
                        ->orderByDesc('tanggal')->orderByDesc('id')->get()
                        ->map(fn ($p) => [
                            $p->tanggal,
                            'Pengeluaran',
                            $p->kategori,
                            $p->keterangan,
                            (float) $p->jumlah,
                        ])->all();

                    $rows = array_merge($incomeRows, $expenseRows);
                    usort($rows, fn ($a, $b) => strcmp((string) $b[0], (string) $a[0]));

                    $totalMasuk = array_sum(array_column($incomeRows, 4));
                    $totalKeluar = array_sum(array_column($expenseRows, 4));
                    $rows[] = ['', 'RINGKASAN', 'Total Pemasukan', $period['label'], (float) $totalMasuk];
                    $rows[] = ['', 'RINGKASAN', 'Total Pengeluaran', $period['label'], (float) $totalKeluar];
                    $rows[] = ['', 'RINGKASAN', 'Selisih (Pemasukan - Pengeluaran)', $period['label'], (float) ($totalMasuk - $totalKeluar)];
                    $filePrefix = 'laporan_keuangan';
                    break;

                default:
                    return response()->json([
                        'success' => false,
                        'message' => 'Jenis laporan tidak valid. Gunakan: produksi, persediaan, penjualan, transaksi, atau keuangan.',
                    ], 422);
            }

            $filename = $filePrefix . '_' . $period['file_suffix'] . '.' . $format;

            if ($format === 'csv') {
                $content = SimpleXlsxExporter::toCsv($headers, $rows);
                return response($content, 200, [
                    'Content-Type' => 'text/csv; charset=UTF-8',
                    'Content-Disposition' => 'attachment; filename="' . $filename . '"',
                    'X-Export-Filename' => $filename,
                ]);
            }

            $content = SimpleXlsxExporter::toXlsx($sheetName, $headers, $rows);
            return response($content, 200, [
                'Content-Type' => 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
                'Content-Disposition' => 'attachment; filename="' . $filename . '"',
                'X-Export-Filename' => $filename,
            ]);
        } catch (ValidationException $e) {
            return $this->validationError($e);
        } catch (Throwable $e) {
            return $this->serverError('Gagal mengekspor laporan', $e);
        }
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    /**
     * Memproses parameter filter periode:
     * - filter_type=date  & date=YYYY-MM-DD
     * - filter_type=month & month=YYYY-MM (default: bulan ini)
     * - filter_type=year  & year=YYYY
     * - filter_type=range & start_date=YYYY-MM-DD & end_date=YYYY-MM-DD
     * - filter_type=all
     */
    private function resolvePeriod(Request $request): array
    {
        $request->validate([
            'filter_type' => 'nullable|in:date,month,year,range,all',
            'date' => 'nullable|date',
            'month' => ['nullable', 'regex:/^\d{4}-\d{2}$/'],
            'year' => 'nullable|integer|min:2000|max:2100',
            'start_date' => 'nullable|date',
            'end_date' => 'nullable|date',
        ]);

        $type = $request->input('filter_type');
        if (! $type) {
            if ($request->filled('start_date') && $request->filled('end_date')) {
                $type = 'range';
            } elseif ($request->filled('date')) {
                $type = 'date';
            } elseif ($request->filled('year') && ! $request->filled('month')) {
                $type = 'year';
            } else {
                $type = 'month';
            }
        }

        if ($type === 'all') {
            return [
                'type' => 'all',
                'start_date' => null,
                'end_date' => null,
                'label' => 'Semua Periode',
                'file_suffix' => 'semua',
            ];
        }

        if ($type === 'date') {
            $d = Carbon::parse($request->input('date', Carbon::now()->toDateString()));
            return [
                'type' => 'date',
                'start_date' => $d->toDateString(),
                'end_date' => $d->toDateString(),
                'label' => $d->translatedFormat('d M Y'),
                'file_suffix' => $d->format('Y-m-d'),
            ];
        }

        if ($type === 'year') {
            $year = (int) $request->input('year', Carbon::now()->year);
            $start = Carbon::create($year, 1, 1);
            $end = Carbon::create($year, 12, 31);
            return [
                'type' => 'year',
                'start_date' => $start->toDateString(),
                'end_date' => $end->toDateString(),
                'label' => 'Tahun ' . $year,
                'file_suffix' => (string) $year,
            ];
        }

        if ($type === 'range') {
            $start = Carbon::parse($request->input('start_date', Carbon::now()->startOfMonth()->toDateString()));
            $end = Carbon::parse($request->input('end_date', Carbon::now()->toDateString()));
            if ($start->gt($end)) {
                throw ValidationException::withMessages([
                    'start_date' => ['Tanggal awal tidak boleh lebih besar dari tanggal akhir.'],
                ]);
            }
            return [
                'type' => 'range',
                'start_date' => $start->toDateString(),
                'end_date' => $end->toDateString(),
                'label' => $start->format('d/m/Y') . ' - ' . $end->format('d/m/Y'),
                'file_suffix' => $start->format('Y-m-d') . '_sd_' . $end->format('Y-m-d'),
            ];
        }

        // Default: month
        $monthStr = $request->input('month', Carbon::now()->format('Y-m'));
        $start = Carbon::createFromFormat('Y-m', $monthStr)->startOfMonth();
        $end = (clone $start)->endOfMonth();

        return [
            'type' => 'month',
            'start_date' => $start->toDateString(),
            'end_date' => $end->toDateString(),
            'label' => $start->translatedFormat('F Y'),
            'file_suffix' => $start->format('Y-m'),
        ];
    }

    private function resolveMinStock(Request $request): float
    {
        $val = (float) $request->input('min_stock', self::DEFAULT_MIN_STOCK);
        return $val > 0 ? $val : self::DEFAULT_MIN_STOCK;
    }

    private function applyPeriod($query, string $column, array $period)
    {
        if ($period['start_date'] && $period['end_date']) {
            $query->whereBetween($column, [$period['start_date'], $period['end_date']]);
        }
        return $query;
    }

    private function validTransaksiQuery(array $period)
    {
        $query = Transaksi::query()
            ->whereIn(DB::raw('LOWER(status)'), self::VALID_TRANSAKSI_STATUSES);

        return $this->applyPeriod($query, 'tanggal', $period);
    }

    private function buildSalesTrend(array $period): array
    {
        $query = $this->validTransaksiQuery($period);

        if ($period['type'] === 'year' || $period['type'] === 'all') {
            $rows = $query
                ->selectRaw("DATE_FORMAT(tanggal, '%Y-%m') as bucket")
                ->selectRaw('SUM(total_harga) as total, COUNT(*) as count')
                ->groupBy('bucket')
                ->orderBy('bucket', 'asc')
                ->get();

            return $rows->map(fn ($r) => [
                'label' => $r->bucket,
                'total' => (float) $r->total,
                'count' => (int) $r->count,
            ])->values()->all();
        }

        $rows = $query
            ->select('tanggal as bucket')
            ->selectRaw('SUM(total_harga) as total, COUNT(*) as count')
            ->groupBy('tanggal')
            ->orderBy('tanggal', 'asc')
            ->get();

        return $rows->map(fn ($r) => [
            'label' => Carbon::parse($r->bucket)->format('d/m'),
            'tanggal' => $r->bucket,
            'total' => (float) $r->total,
            'count' => (int) $r->count,
        ])->values()->all();
    }

    private function buildRecentActivities(array $period): array
    {
        $recentTx = $this->applyPeriod(Transaksi::with('user'), 'tanggal', $period)
            ->orderByDesc('tanggal')->orderByDesc('id')->limit(5)->get()
            ->map(fn ($t) => [
                'id' => $t->id,
                'nomor_transaksi' => $this->formatNomorTransaksi($t->id, $t->tanggal),
                'tanggal' => $t->tanggal,
                'jenis' => $t->tipe_penjualan === 'offline' ? 'Offline' : 'Online',
                'total_harga' => (float) $t->total_harga,
                'status' => $t->status,
            ])->values()->all();

        $recentProd = $this->applyPeriod(Produksi::with('menu'), 'tanggal', $period)
            ->orderByDesc('tanggal')->orderByDesc('id')->limit(5)->get()
            ->map(fn ($p) => [
                'id' => $p->id,
                'tanggal' => $p->tanggal,
                'nama_menu' => $p->menu?->nama_menu ?? 'Menu #' . $p->menu_id,
                'jumlah_produksi' => (int) $p->jumlah_produksi,
            ])->values()->all();

        $recentStock = $this->applyPeriod(MutasiStok::with('bahanBaku'), 'tanggal', $period)
            ->orderByDesc('tanggal')->orderByDesc('id')->limit(5)->get()
            ->map(fn ($m) => [
                'id' => $m->id,
                'tanggal' => $m->tanggal,
                'nama_bahan' => $m->bahanBaku?->nama_bahan ?? 'Bahan #' . $m->bahan_baku_id,
                'satuan' => $m->bahanBaku?->satuan ?? '-',
                'tipe' => strtolower((string) $m->tipe),
                'jumlah' => (float) $m->jumlah,
                'keterangan' => $m->keterangan ?: '-',
            ])->values()->all();

        return [
            'transaksi' => $recentTx,
            'produksi' => $recentProd,
            'stok' => $recentStock,
        ];
    }

    private function formatBahanBaku(BahanBaku $b, float $minStock): array
    {
        $stok = (float) $b->stok;
        if ($stok <= $minStock) {
            $kode = 'minimum';
            $label = 'Di Bawah / Mencapai Minimum';
        } elseif ($stok <= $minStock * 2) {
            $kode = 'hampir_minimum';
            $label = 'Hampir Minimum';
        } else {
            $kode = 'normal';
            $label = 'Normal';
        }

        return [
            'id' => $b->id,
            'nama_bahan' => $b->nama_bahan,
            'satuan' => $b->satuan,
            'stok' => $stok,
            'batas_minimum' => $minStock,
            'status_kode' => $kode,
            'status_label' => $label,
        ];
    }

    private function formatTransaksi(Transaksi $t): array
    {
        $isOffline = $t->tipe_penjualan === 'offline';
        $channelLabel = $isOffline ? 'Kasir POS' : strtoupper((string) ($t->channel ?: $t->tipe_penjualan));

        return [
            'id' => $t->id,
            'nomor_transaksi' => $this->formatNomorTransaksi($t->id, $t->tanggal),
            'tanggal' => $t->tanggal,
            'tipe_penjualan' => $t->tipe_penjualan,
            'jenis_label' => $isOffline ? 'Offline' : 'Online',
            'channel' => $t->channel,
            'channel_label' => $channelLabel,
            'metode_pembayaran' => $t->metode_pembayaran,
            'total_harga' => (float) $t->total_harga,
            'status' => $t->status,
            'catatan' => $t->catatan,
            'kasir' => $t->user?->name ?? '-',
            'items' => $t->relationLoaded('details')
                ? $t->details->map(fn ($d) => [
                    'menu_id' => $d->menu_id,
                    'nama_menu' => $d->menu?->nama_menu ?? 'Menu #' . $d->menu_id,
                    'jumlah' => (int) $d->jumlah,
                    'subtotal' => (float) $d->subtotal,
                ])->values()->all()
                : [],
        ];
    }

    private function formatNomorTransaksi(int $id, ?string $tanggal): string
    {
        $datePart = $tanggal ? str_replace('-', '', $tanggal) : date('Ymd');
        return 'TRX-' . $datePart . '-' . str_pad((string) $id, 4, '0', STR_PAD_LEFT);
    }

    private function validationError(ValidationException $e)
    {
        return response()->json([
            'success' => false,
            'message' => $e->getMessage(),
            'errors' => $e->errors(),
        ], 422);
    }

    private function serverError(string $prefix, Throwable $e)
    {
        return response()->json([
            'success' => false,
            'message' => $prefix . ': ' . $e->getMessage(),
        ], 500);
    }
}
