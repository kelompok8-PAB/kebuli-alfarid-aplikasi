<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Transaksi;
use App\Models\DetailTransaksi;
use App\Models\Menu;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class TransaksiController extends Controller
{
    /**
     * Daftar transaksi.
     * Filter:
     * - tipe_penjualan=offline  -> hanya penjualan offline (POS kasir)
     * - tipe_penjualan=online   -> penjualan online (record baru bertipe "online"
     *                              + record lama bertipe gofood/grabfood/shopeefood)
     * - channel=gofood|grabfood|shopeefood -> berdasarkan channel online
     * - tanggal=YYYY-MM-DD
     */
    public function index(Request $request)
    {
        $query = Transaksi::with(['user', 'details.menu']);

        $tipe = $request->input('tipe_penjualan');
        if ($tipe === 'offline') {
            $query->where('tipe_penjualan', 'offline');
        } elseif ($tipe === 'online') {
            $query->where(function ($q) {
                $q->where('tipe_penjualan', 'online')
                  ->orWhereIn('tipe_penjualan', ['gofood', 'grabfood', 'shopeefood']);
            });
        } elseif (! empty($tipe)) {
            $query->where('tipe_penjualan', $tipe);
        }

        if ($request->has('channel')) {
            $query->where('channel', $request->channel);
        }

        if ($request->has('tanggal')) {
            $query->whereDate('tanggal', $request->tanggal);
        }

        $transaksi = $query->orderBy('tanggal', 'desc')->orderBy('created_at', 'desc')->get();

        return response()->json([
            'success' => true,
            'data' => $transaksi
        ]);
    }

    /**
     * Simpan transaksi kasir (offline / online) dengan banyak item (keranjang).
     *
     * Payload:
     * {
     *   "tipe_penjualan": "offline" | "online",
     *   "channel": "gofood" | "grabfood" | "shopeefood" | "lainnya" (khusus online),
     *   "tanggal": "2026-12-12",
     *   "catatan": "...",
     *   "metode_pembayaran": "Cash" | "QRIS" | "Transfer Bank",
     *   "items": [
     *     { "menu_id": 1, "nama_menu": "Kebuli Ayam", "qty": 2, "harga_satuan": 25000, "subtotal": 50000 }
     *   ]
     * }
     *
     * Kompatibel dengan payload lama: tipe gofood/grabfood/shopeefood dinormalisasi
     * menjadi tipe "online" + channel terkait, dan "jumlah" diterima sebagai alias "qty".
     * Total transaksi dihitung ulang di server dari subtotal setiap item.
     */
    public function store(Request $request)
    {
        $request->validate([
            'tipe_penjualan' => 'required|in:offline,online,gofood,grabfood,shopeefood',
            'channel' => 'nullable|in:gofood,grabfood,shopeefood,lainnya',
            'total_harga' => 'nullable|numeric|min:0',
            'metode_pembayaran' => 'required|string',
            'catatan' => 'nullable|string',
            'tanggal' => 'required|date',
            'items' => 'required|array|min:1',
            'items.*.menu_id' => 'nullable|exists:menus,id',
            'items.*.nama_menu' => 'nullable|string|max:255',
            'items.*.qty' => 'nullable|integer|min:1',
            'items.*.jumlah' => 'nullable|integer|min:1',
            'items.*.harga_satuan' => 'nullable|numeric|min:0',
            'items.*.subtotal' => 'nullable|numeric|min:0',
        ]);

        // Normalisasi tipe & channel
        $tipe = $request->tipe_penjualan;
        $channel = $request->input('channel');

        if (in_array($tipe, ['gofood', 'grabfood', 'shopeefood'], true)) {
            $channel = $channel ?: $tipe;
            $tipe = 'online';
        }

        if ($tipe === 'offline') {
            $channel = null;
        }

        try {
            DB::beginTransaction();

            $transaksi = Transaksi::create([
                'user_id' => $request->user()->id,
                'tipe_penjualan' => $tipe,
                'channel' => $channel,
                'total_harga' => 0, // dihitung ulang dari item di bawah
                'metode_pembayaran' => $request->metode_pembayaran,
                'status' => 'completed',
                'catatan' => $request->catatan,
                'tanggal' => $request->tanggal,
            ]);

            $totalHarga = 0;

            foreach ($request->items as $item) {
                $qty = (int) ($item['qty'] ?? $item['jumlah'] ?? 0);
                if ($qty <= 0) {
                    throw new \InvalidArgumentException('Jumlah (qty) setiap item harus minimal 1.');
                }

                // Cari menu berdasarkan menu_id atau nama_menu (buat baru bila belum ada)
                $menu = null;
                if (! empty($item['menu_id'])) {
                    $menu = Menu::find($item['menu_id']);
                }
                if (! $menu && ! empty($item['nama_menu'])) {
                    $menu = Menu::firstOrCreate(
                        ['nama_menu' => $item['nama_menu']],
                        [
                            'harga' => $item['harga_satuan'] ?? 0,
                            'kategori' => 'Kasir',
                        ]
                    );
                }
                if (! $menu) {
                    throw new \InvalidArgumentException('Menu tidak ditemukan. Pilih menu yang valid atau isi nama menu.');
                }

                $hargaSatuan = isset($item['harga_satuan']) ? (float) $item['harga_satuan'] : (float) $menu->harga;
                $subtotal = isset($item['subtotal']) ? (float) $item['subtotal'] : $hargaSatuan * $qty;

                $totalHarga += $subtotal;

                DetailTransaksi::create([
                    'transaksi_id' => $transaksi->id,
                    'menu_id' => $menu->id,
                    'jumlah' => $qty,
                    'subtotal' => $subtotal,
                ]);
            }

            $transaksi->update(['total_harga' => $totalHarga]);

            DB::commit();

            return response()->json([
                'success' => true,
                'message' => 'Transaksi berhasil disimpan',
                'data' => $transaksi->load(['user', 'details.menu'])
            ], 201);

        } catch (\InvalidArgumentException $e) {
            DB::rollBack();
            return response()->json([
                'success' => false,
                'message' => $e->getMessage()
            ], 422);
        } catch (\Exception $e) {
            DB::rollBack();
            return response()->json([
                'success' => false,
                'message' => 'Gagal menyimpan transaksi: ' . $e->getMessage()
            ], 500);
        }
    }

    public function show($id)
    {
        $transaksi = Transaksi::with(['user', 'details.menu'])->find($id);

        if (! $transaksi) {
            return response()->json([
                'success' => false,
                'message' => 'Transaksi tidak ditemukan'
            ], 404);
        }

        return response()->json([
            'success' => true,
            'data' => $transaksi
        ]);
    }
}
