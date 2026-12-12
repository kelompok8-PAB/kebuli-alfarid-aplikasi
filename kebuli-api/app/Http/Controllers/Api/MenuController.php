<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Menu;
use Illuminate\Http\Request;

class MenuController extends Controller
{
    public function index(Request $request)
    {
        $query = Menu::query();

        if ($request->has('kategori')) {
            $query->where('kategori', $request->kategori);
        }

        $menus = $query->orderBy('nama_menu')->get();

        return response()->json([
            'success' => true,
            'data' => $menus,
        ]);
    }

    public function store(Request $request)
    {
        $request->validate([
            'nama_menu' => 'required|string|max:255',
            'harga' => 'required|numeric|min:0',
            'kategori' => 'nullable|string|max:255',
        ]);

        $menu = Menu::create([
            'nama_menu' => $request->nama_menu,
            'harga' => $request->harga,
            'kategori' => $request->kategori ?? 'Makanan',
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Menu berhasil ditambahkan',
            'data' => $menu,
        ], 201);
    }

    public function show($id)
    {
        $menu = Menu::find($id);

        if (! $menu) {
            return response()->json(['success' => false, 'message' => 'Menu tidak ditemukan'], 404);
        }

        return response()->json(['success' => true, 'data' => $menu]);
    }

    public function update(Request $request, $id)
    {
        $menu = Menu::find($id);

        if (! $menu) {
            return response()->json(['success' => false, 'message' => 'Menu tidak ditemukan'], 404);
        }

        $request->validate([
            'nama_menu' => 'sometimes|required|string|max:255',
            'harga' => 'sometimes|required|numeric|min:0',
            'kategori' => 'nullable|string|max:255',
        ]);

        $menu->update($request->only(['nama_menu', 'harga', 'kategori']));

        return response()->json([
            'success' => true,
            'message' => 'Menu berhasil diubah',
            'data' => $menu,
        ]);
    }

    public function destroy($id)
    {
        $menu = Menu::find($id);

        if (! $menu) {
            return response()->json(['success' => false, 'message' => 'Menu tidak ditemukan'], 404);
        }

        $menu->delete();

        return response()->json(['success' => true, 'message' => 'Menu berhasil dihapus']);
    }
}
