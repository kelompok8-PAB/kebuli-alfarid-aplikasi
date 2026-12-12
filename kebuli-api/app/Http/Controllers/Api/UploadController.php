<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class UploadController extends Controller
{
    /**
     * Unggah gambar (mis. bukti struk pengeluaran).
     * Field form-data: "image" (file gambar, maks 5MB).
     * File disimpan di storage/app/public/receipts/ dan dapat diakses
     * melalui URL /storage/receipts/... (jalankan `php artisan storage:link`).
     *
     * Response: { success, message, data: { path, url } }
     */
    public function image(Request $request)
    {
        $request->validate([
            'image' => 'required|file|image|mimes:jpg,jpeg,png,webp|max:5120',
        ]);

        $path = $request->file('image')->store('receipts', 'public');

        return response()->json([
            'success' => true,
            'message' => 'Gambar berhasil diunggah',
            'data' => [
                'path' => $path,
                'url' => Storage::disk('public')->url($path),
            ],
        ], 201);
    }
}
