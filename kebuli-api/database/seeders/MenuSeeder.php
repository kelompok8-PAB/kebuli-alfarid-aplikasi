<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\Menu;

class MenuSeeder extends Seeder
{
    public function run(): void
    {
        $productItems = [
            // Porsi & Satuan
            ['nama_menu' => 'Kebuli Ayam', 'harga' => 40000, 'kategori' => 'Porsi & Satuan'],
            ['nama_menu' => 'Kebuli Iga Sapi', 'harga' => 80000, 'kategori' => 'Porsi & Satuan'],
            ['nama_menu' => 'Kebuli Kambing', 'harga' => 100000, 'kategori' => 'Porsi & Satuan'],
            ['nama_menu' => 'Nasi Kebuli Saja', 'harga' => 30000, 'kategori' => 'Porsi & Satuan'],
            ['nama_menu' => 'Ayam Perpotong', 'harga' => 25000, 'kategori' => 'Porsi & Satuan'],
            ['nama_menu' => 'Ayam Perekor', 'harga' => 100000, 'kategori' => 'Porsi & Satuan'],
            ['nama_menu' => 'Iga Sapi Perpotong', 'harga' => 60000, 'kategori' => 'Porsi & Satuan'],
            ['nama_menu' => 'Kambing Perpotong', 'harga' => 80000, 'kategori' => 'Porsi & Satuan'],

            // Tambahan
            ['nama_menu' => 'Sambal Bungkus', 'harga' => 5000, 'kategori' => 'Tambahan'],
            ['nama_menu' => 'Sambal Botol', 'harga' => 25000, 'kategori' => 'Tambahan'],
            ['nama_menu' => 'Acar Segar Kecil', 'harga' => 5000, 'kategori' => 'Tambahan'],
            ['nama_menu' => 'Acar Segar Besar', 'harga' => 15000, 'kategori' => 'Tambahan'],

            // Loyang Ayam
            ['nama_menu' => 'Loyang Kecil Ayam (3 Potong)', 'harga' => 130000, 'kategori' => 'Loyang Ayam'],
            ['nama_menu' => 'Loyang Sedang Ayam (5 Potong)', 'harga' => 220000, 'kategori' => 'Loyang Ayam'],
            ['nama_menu' => 'Loyang Besar Ayam (10 Potong)', 'harga' => 420000, 'kategori' => 'Loyang Ayam'],

            // Loyang Iga Sapi
            ['nama_menu' => 'Loyang Kecil Iga Sapi (3 pcs)', 'harga' => 270000, 'kategori' => 'Loyang Iga Sapi'],
            ['nama_menu' => 'Loyang Sedang Iga Sapi (5 pcs)', 'harga' => 430000, 'kategori' => 'Loyang Iga Sapi'],
            ['nama_menu' => 'Loyang Besar Iga Sapi (10 pcs)', 'harga' => 830000, 'kategori' => 'Loyang Iga Sapi'],

            // Loyang Sapi Mix
            ['nama_menu' => 'Loyang Sapi Mix (1 Iga + 2 Ayam)', 'harga' => 190000, 'kategori' => 'Loyang Sapi Mix'],
            ['nama_menu' => 'Loyang Sapi Mix (2 Iga + 1 Ayam)', 'harga' => 230000, 'kategori' => 'Loyang Sapi Mix'],
            ['nama_menu' => 'Loyang Sapi Mix (2 Iga + 3 Ayam)', 'harga' => 310000, 'kategori' => 'Loyang Sapi Mix'],
            ['nama_menu' => 'Loyang Sapi Mix (3 Iga + 2 Ayam)', 'harga' => 350000, 'kategori' => 'Loyang Sapi Mix'],
            ['nama_menu' => 'Loyang Sapi Mix (5 Iga + 5 Ayam)', 'harga' => 630000, 'kategori' => 'Loyang Sapi Mix'],

            // Loyang Kambing
            ['nama_menu' => 'Loyang Kecil Kambing (3 pcs)', 'harga' => 330000, 'kategori' => 'Loyang Kambing'],
            ['nama_menu' => 'Loyang Sedang Kambing (5 pcs)', 'harga' => 530000, 'kategori' => 'Loyang Kambing'],
            ['nama_menu' => 'Loyang Besar Kambing (10 pcs)', 'harga' => 1100000, 'kategori' => 'Loyang Kambing'],

            // Loyang Kambing Mix
            ['nama_menu' => 'Loyang Kambing Mix (1 Kambing + 2 Ayam)', 'harga' => 210000, 'kategori' => 'Loyang Kambing Mix'],
            ['nama_menu' => 'Loyang Kambing Mix (2 Kambing + 1 Ayam)', 'harga' => 270000, 'kategori' => 'Loyang Kambing Mix'],
            ['nama_menu' => 'Loyang Kambing Mix (2 Kambing + 3 Ayam)', 'harga' => 350000, 'kategori' => 'Loyang Kambing Mix'],
            ['nama_menu' => 'Loyang Kambing Mix (3 Kambing + 2 Ayam)', 'harga' => 410000, 'kategori' => 'Loyang Kambing Mix'],
            ['nama_menu' => 'Loyang Kambing Mix (5 Kambing + 5 Ayam)', 'harga' => 930000, 'kategori' => 'Loyang Kambing Mix'],
        ];

        // Hapus menu yang diminta agar tidak muncul
        \App\Models\Menu::whereIn('nama_menu', [
            'Paket Kebuli Ayam',
            'Paket Kebuli Kambing',
            'Paket Kebuli Sapi',
            'Kebuli Sapi'
        ])->delete();

        foreach ($productItems as $item) {
            Menu::updateOrCreate(['nama_menu' => $item['nama_menu']], $item);
        }
    }
}
