<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\BahanBaku;
use App\Models\MutasiStok;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class MutasiStokController extends Controller
{
    public function index(Request $request)
    {
        $query = MutasiStok::with('bahanBaku');

        if ($request->filled('tipe') && in_array(strtolower($request->tipe), ['masuk', 'keluar'], true)) {
            $query->whereRaw('LOWER(tipe) = ?', [strtolower($request->tipe)]);
        }

        if ($request->filled('bahan_baku_id')) {
            $query->where('bahan_baku_id', $request->bahan_baku_id);
        }

        $items = $query->orderByDesc('tanggal')
            ->orderByDesc('id')
            ->get()
            ->map(fn (MutasiStok $m) => [
                'id' => $m->id,
                'bahan_baku_id' => $m->bahan_baku_id,
                'nama_bahan' => $m->bahanBaku?->nama_bahan ?? 'Bahan #' . $m->bahan_baku_id,
                'satuan' => $m->bahanBaku?->satuan ?? '',
                'jumlah' => (float) $m->jumlah,
                'tipe' => strtolower((string) $m->tipe),
                'keterangan' => $m->keterangan ?? '',
                'tanggal' => $m->tanggal,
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
            'bahan_baku_id' => 'required|exists:bahan_bakus,id',
            'jumlah' => 'required|numeric|gt:0',
            'tipe' => 'required|in:masuk,keluar,MASUK,KELUAR',
            'keterangan' => 'nullable|string|max:255',
            'tanggal' => 'required|date',
        ]);

        $tipe = strtolower($validated['tipe']);
        $jumlah = (float) $validated['jumlah'];

        return DB::transaction(function () use ($validated, $tipe, $jumlah) {
            $bahan = BahanBaku::where('id', $validated['bahan_baku_id'])
                ->lockForUpdate()
                ->first();

            if (! $bahan) {
                return response()->json([
                    'success' => false,
                    'message' => 'Bahan baku tidak ditemukan',
                ], 404);
            }

            $currentStok = (float) $bahan->stok;
            if ($tipe === 'keluar' && $currentStok < $jumlah) {
                return response()->json([
                    'success' => false,
                    'message' => "Stok {$bahan->nama_bahan} tidak mencukupi (sisa: {$currentStok} {$bahan->satuan})",
                ], 422);
            }

            $newStok = $tipe === 'masuk' ? $currentStok + $jumlah : $currentStok - $jumlah;
            $bahan->stok = $newStok;
            $bahan->save();

            $mutasi = MutasiStok::create([
                'bahan_baku_id' => $bahan->id,
                'jumlah' => $jumlah,
                'tipe' => $tipe,
                'keterangan' => $validated['keterangan'] ?? '',
                'tanggal' => $validated['tanggal'],
            ]);

            return response()->json([
                'success' => true,
                'message' => $tipe === 'masuk'
                    ? 'Stok masuk berhasil dicatat'
                    : 'Stok keluar berhasil dicatat',
                'data' => [
                    'id' => $mutasi->id,
                    'bahan_baku_id' => $mutasi->bahan_baku_id,
                    'nama_bahan' => $bahan->nama_bahan,
                    'satuan' => $bahan->satuan,
                    'jumlah' => (float) $mutasi->jumlah,
                    'tipe' => $mutasi->tipe,
                    'keterangan' => $mutasi->keterangan ?? '',
                    'tanggal' => $mutasi->tanggal,
                    'stok_terbaru' => (float) $newStok,
                ],
            ], 201);
        });
    }
}
