<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\User;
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
    }
}
