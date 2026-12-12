<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\User;
use App\Models\Menu;
use Illuminate\Support\Facades\Hash;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        // 1. Super Admin
        User::updateOrCreate(
            ['email' => 'superadmin@kebuli.com'],
            [
                'name' => 'Super Admin',
                'password' => Hash::make('password123'),
                'role' => 'super_admin'
            ]
        );

        // 2. Owner
        User::updateOrCreate(
            ['email' => 'owner@kebuli.com'],
            [
                'name' => 'Owner Kebuli Alfarid',
                'password' => Hash::make('password123'),
                'role' => 'owner'
            ]
        );

        // 3. Staff Keuangan
        User::updateOrCreate(
            ['email' => 'keuangan@kebuli.com'],
            [
                'name' => 'Staff Keuangan',
                'password' => Hash::make('password123'),
                'role' => 'staff_keuangan'
            ]
        );

        // 4. Staff Produksi
        User::updateOrCreate(
            ['email' => 'produksi@kebuli.com'],
            [
                'name' => 'Staff Produksi',
                'password' => Hash::make('password123'),
                'role' => 'staff_produksi'
            ]
        );

        // 5. Sample Menus
        $menus = [
            ['nama_menu' => 'Paket Kebuli Ayam', 'harga' => 25000, 'kategori' => 'Makanan'],
            ['nama_menu' => 'Paket Kebuli Kambing', 'harga' => 35000, 'kategori' => 'Makanan'],
            ['nama_menu' => 'Paket Kebuli Sapi', 'harga' => 32000, 'kategori' => 'Makanan'],
            ['nama_menu' => 'Nasi Kebuli Polos', 'harga' => 15000, 'kategori' => 'Makanan'],
            ['nama_menu' => 'Es Teh Manis', 'harga' => 5000, 'kategori' => 'Minuman'],
        ];

        foreach ($menus as $m) {
            Menu::updateOrCreate(['nama_menu' => $m['nama_menu']], $m);
        }

        // 6. Daftar Menu Kasir Kebuli Alfarid (31 menu)
        $this->call(MenuSeeder::class);
    }
}
