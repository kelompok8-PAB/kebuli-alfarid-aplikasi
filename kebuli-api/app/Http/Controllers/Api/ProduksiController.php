<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Produksi;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Schema;

class ProduksiController extends Controller
{
    public function index(Request $request)
    {
        $query = Produksi::with('menu');

        if ($request->filled('tanggal')) {
            $query->where('tanggal', $request->tanggal);
        }

        if ($request->filled('menu_id')) {
            $query->where('menu_id', $request->menu_id);
        }

        $hasKeterangan = Schema::hasColumn('produksis', 'keterangan');

        $items = $query->orderByDesc('tanggal')
            ->orderByDesc('id')
            ->get()
            ->map(fn (Produksi $p) => [
                'id' => $p->id,
                'menu_id' => $p->menu_id,
                'nama_menu' => $p->menu?->nama_menu ?? 'Menu #' . $p->menu_id,
                'jumlah_produksi' => (int) $p->jumlah_produksi,
                'tanggal' => $p->tanggal,
                'keterangan' => $hasKeterangan && !empty($p->keterangan) ? $p->keterangan : '-',
            ])
            ->values();

        return response()->json([
            'success' => true,
            'data' => $items,
        ]);
    }

    public function store(Request $request)
    {
        $validated = $request->validate([
            'menu_id' => 'required|exists:menus,id',
            'jumlah_produksi' => 'required|integer|min:1',
            'tanggal' => 'required|date',
            'keterangan' => 'nullable|string|max:500',
        ]);

        $hasKeterangan = Schema::hasColumn('produksis', 'keterangan');

        $payload = [
            'menu_id' => $validated['menu_id'],
            'jumlah_produksi' => (int) $validated['jumlah_produksi'],
            'tanggal' => $validated['tanggal'],
        ];

        if ($hasKeterangan) {
            $payload['keterangan'] = !empty($validated['keterangan']) ? $validated['keterangan'] : '-';
        }

        $produksi = Produksi::create($payload);
        $produksi->load('menu');

        $savedKet = $hasKeterangan ? ($produksi->keterangan ?? '-') : ($validated['keterangan'] ?? '-');

        return response()->json([
            'success' => true,
            'message' => 'Data produksi berhasil dicatat',
            'data' => [
                'id' => $produksi->id,
                'menu_id' => $produksi->menu_id,
                'nama_menu' => $produksi->menu?->nama_menu ?? 'Menu #' . $produksi->menu_id,
                'jumlah_produksi' => (int) $produksi->jumlah_produksi,
                'tanggal' => $produksi->tanggal,
                'keterangan' => !empty($savedKet) ? $savedKet : '-',
            ],
        ], 201);
    }
}
