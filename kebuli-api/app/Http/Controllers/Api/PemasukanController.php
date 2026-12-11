<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\PemasukanLain;
use Illuminate\Http\Request;

class PemasukanController extends Controller
{
    public function index(Request $request)
    {
        $query = PemasukanLain::with('user');
        if ($request->has('tanggal')) {
            $query->whereDate('tanggal', $request->tanggal);
        }
        $data = $query->orderBy('created_at', 'desc')->get();

        return response()->json([
            'success' => true,
            'data' => $data
        ]);
    }

    public function store(Request $request)
    {
        $request->validate([
            'sumber' => 'required|string|max:255',
            'keterangan' => 'nullable|string',
            'jumlah' => 'required|numeric',
            'tanggal' => 'required|date',
        ]);

        $pemasukan = PemasukanLain::create([
            'user_id' => $request->user()->id,
            'sumber' => $request->sumber,
            'keterangan' => $request->keterangan,
            'jumlah' => $request->jumlah,
            'tanggal' => $request->tanggal,
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Pemasukan lain berhasil disimpan',
            'data' => $pemasukan->load('user')
        ], 201);
    }

    public function destroy($id)
    {
        $pemasukan = PemasukanLain::find($id);
        if (! $pemasukan) {
            return response()->json(['success' => false, 'message' => 'Data tidak ditemukan'], 404);
        }
        $pemasukan->delete();

        return response()->json(['success' => true, 'message' => 'Pemasukan lain berhasil dihapus']);
    }
}
