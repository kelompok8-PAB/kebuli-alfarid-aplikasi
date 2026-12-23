<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Pengeluaran;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class PengeluaranController extends Controller
{
    public function index(Request $request)
    {
        $query = Pengeluaran::with('user');
        if ($request->has('kategori')) {
            $query->where('kategori', $request->kategori);
        }
        if ($request->has('tanggal')) {
            $query->whereDate('tanggal', $request->tanggal);
        }
        $baseUrl = $request->getSchemeAndHttpHost();
        $data = $query->orderBy('created_at', 'desc')->get()->map(function ($item) use ($baseUrl) {
            if ($item->bukti_path) {
                $item->bukti_url = $baseUrl . '/storage/' . $item->bukti_path;
            } else {
                $item->bukti_url = null;
            }
            return $item;
        });

        return response()->json([
            'success' => true,
            'data' => $data
        ]);
    }

    public function store(Request $request)
    {
        $request->validate([
            'kategori' => 'required|string|max:255',
            'keterangan' => 'required|string',
            'jumlah' => 'required|numeric',
            'tanggal' => 'required|date',
            'bukti' => 'nullable|image|mimes:jpeg,png,jpg,pdf|max:2048',
        ]);

        $buktiPath = null;
        if ($request->hasFile('bukti')) {
            $file = $request->file('bukti');
            $filename = time() . '_' . $file->getClientOriginalName();
            $path = $file->storeAs('bukti_struk', $filename, 'public');
            $buktiPath = $path;
        }

        $pengeluaran = Pengeluaran::create([
            'user_id' => $request->user()->id,
            'kategori' => $request->kategori,
            'keterangan' => $request->keterangan,
            'jumlah' => $request->jumlah,
            'tanggal' => $request->tanggal,
            'bukti_path' => $buktiPath,
        ]);

        $responseObj = $pengeluaran->load('user');
        if ($pengeluaran->bukti_path) {
            $responseObj->bukti_url = $request->getSchemeAndHttpHost() . '/storage/' . $pengeluaran->bukti_path;
        }

        return response()->json([
            'success' => true,
            'message' => 'Pengeluaran harian berhasil disimpan',
            'data' => $responseObj
        ], 201);
    }

    public function update(Request $request, $id)
    {
        $pengeluaran = Pengeluaran::find($id);
        if (! $pengeluaran) {
            return response()->json(['success' => false, 'message' => 'Data tidak ditemukan'], 404);
        }

        $request->validate([
            'kategori' => 'sometimes|required|string|max:255',
            'keterangan' => 'sometimes|required|string',
            'jumlah' => 'sometimes|required|numeric',
            'tanggal' => 'sometimes|required|date',
            'bukti' => 'nullable|image|mimes:jpeg,png,jpg,pdf|max:2048',
        ]);

        if ($request->hasFile('bukti')) {
            if ($pengeluaran->bukti_path) {
                Storage::disk('public')->delete($pengeluaran->bukti_path);
            }
            $file = $request->file('bukti');
            $filename = time() . '_' . $file->getClientOriginalName();
            $path = $file->storeAs('bukti_struk', $filename, 'public');
            $pengeluaran->bukti_path = $path;
        }

        $pengeluaran->update($request->only(['kategori', 'keterangan', 'jumlah', 'tanggal']));
        if ($request->hasFile('bukti')) {
            $pengeluaran->save();
        }

        $responseObj = $pengeluaran->load('user');
        if ($pengeluaran->bukti_path) {
            $responseObj->bukti_url = $request->getSchemeAndHttpHost() . '/storage/' . $pengeluaran->bukti_path;
        } else {
            $responseObj->bukti_url = null;
        }

        return response()->json([
            'success' => true,
            'message' => 'Pengeluaran harian berhasil diubah',
            'data' => $responseObj
        ]);
    }

    public function destroy($id)
    {
        $pengeluaran = Pengeluaran::find($id);
        if (! $pengeluaran) {
            return response()->json(['success' => false, 'message' => 'Data tidak ditemukan'], 404);
        }

        if ($pengeluaran->bukti_path) {
            Storage::disk('public')->delete($pengeluaran->bukti_path);
        }

        $pengeluaran->delete();

        return response()->json(['success' => true, 'message' => 'Pengeluaran harian berhasil dihapus']);
    }
}
