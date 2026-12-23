<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\BahanBaku;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Schema;

class BahanBakuController extends Controller
{
    public function index(Request $request)
    {
        $query = BahanBaku::query();

        if ($request->filled('search')) {
            $search = trim((string) $request->search);
            $query->where('nama_bahan', 'like', "%{$search}%");
        }

        $hasStokMin = Schema::hasColumn('bahan_bakus', 'stok_minimum');

        if ($request->boolean('stok_minimum_only') && $hasStokMin) {
            $query->whereColumn('stok', '<=', 'stok_minimum');
        }

        $items = $query->orderBy('nama_bahan')->get()->map(function (BahanBaku $b) use ($hasStokMin) {
            $stokMin = $hasStokMin ? (float) ($b->stok_minimum ?? 5) : 5.0;
            return [
                'id' => $b->id,
                'nama_bahan' => $b->nama_bahan,
                'satuan' => $b->satuan,
                'stok' => (float) $b->stok,
                'stok_minimum' => $stokMin,
                'is_stok_minimum' => (float) $b->stok <= $stokMin,
            ];
        })->values();

        return response()->json([
            'success' => true,
            'data' => $items,
        ]);
    }

    public function store(Request $request)
    {
        $validated = $request->validate([
            'nama_bahan' => 'required|string|max:255',
            'satuan' => 'required|string|max:100',
            'stok' => 'required|numeric|min:0',
            'stok_minimum' => 'nullable|numeric|min:0',
        ]);

        $payload = [
            'nama_bahan' => $validated['nama_bahan'],
            'satuan' => $validated['satuan'],
            'stok' => (float) $validated['stok'],
        ];

        $hasStokMin = Schema::hasColumn('bahan_bakus', 'stok_minimum');
        $stokMin = isset($validated['stok_minimum']) ? (float) $validated['stok_minimum'] : 5.0;
        if ($hasStokMin) {
            $payload['stok_minimum'] = $stokMin;
        }

        $bahan = BahanBaku::create($payload);

        return response()->json([
            'success' => true,
            'message' => 'Bahan baku berhasil ditambahkan',
            'data' => [
                'id' => $bahan->id,
                'nama_bahan' => $bahan->nama_bahan,
                'satuan' => $bahan->satuan,
                'stok' => (float) $bahan->stok,
                'stok_minimum' => $hasStokMin ? (float) ($bahan->stok_minimum ?? $stokMin) : $stokMin,
            ],
        ], 201);
    }

    public function show($id)
    {
        $bahan = BahanBaku::find($id);

        if (! $bahan) {
            return response()->json([
                'success' => false,
                'message' => 'Bahan baku tidak ditemukan',
            ], 404);
        }

        $hasStokMin = Schema::hasColumn('bahan_bakus', 'stok_minimum');

        return response()->json([
            'success' => true,
            'data' => [
                'id' => $bahan->id,
                'nama_bahan' => $bahan->nama_bahan,
                'satuan' => $bahan->satuan,
                'stok' => (float) $bahan->stok,
                'stok_minimum' => $hasStokMin ? (float) ($bahan->stok_minimum ?? 5) : 5.0,
            ],
        ]);
    }

    public function update(Request $request, $id)
    {
        $bahan = BahanBaku::find($id);

        if (! $bahan) {
            return response()->json([
                'success' => false,
                'message' => 'Bahan baku tidak ditemukan',
            ], 404);
        }

        $validated = $request->validate([
            'nama_bahan' => 'sometimes|required|string|max:255',
            'satuan' => 'sometimes|required|string|max:100',
            'stok' => 'sometimes|required|numeric|min:0',
            'stok_minimum' => 'nullable|numeric|min:0',
        ]);

        $hasStokMin = Schema::hasColumn('bahan_bakus', 'stok_minimum');

        $payload = [];
        if (array_key_exists('nama_bahan', $validated)) {
            $payload['nama_bahan'] = $validated['nama_bahan'];
        }
        if (array_key_exists('satuan', $validated)) {
            $payload['satuan'] = $validated['satuan'];
        }
        if (array_key_exists('stok', $validated)) {
            $payload['stok'] = (float) $validated['stok'];
        }
        if ($hasStokMin && array_key_exists('stok_minimum', $validated) && $validated['stok_minimum'] !== null) {
            $payload['stok_minimum'] = (float) $validated['stok_minimum'];
        }

        $bahan->update($payload);

        return response()->json([
            'success' => true,
            'message' => 'Bahan baku berhasil diperbarui',
            'data' => [
                'id' => $bahan->id,
                'nama_bahan' => $bahan->nama_bahan,
                'satuan' => $bahan->satuan,
                'stok' => (float) $bahan->stok,
                'stok_minimum' => $hasStokMin ? (float) ($bahan->stok_minimum ?? 5) : 5.0,
            ],
        ]);
    }

    public function destroy($id)
    {
        $bahan = BahanBaku::find($id);

        if (! $bahan) {
            return response()->json([
                'success' => false,
                'message' => 'Bahan baku tidak ditemukan',
            ], 404);
        }

        $bahan->delete();

        return response()->json([
            'success' => true,
            'message' => 'Bahan baku berhasil dihapus',
        ]);
    }
}
