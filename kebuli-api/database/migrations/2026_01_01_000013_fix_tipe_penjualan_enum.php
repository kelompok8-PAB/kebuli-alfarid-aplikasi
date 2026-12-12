<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        // Tambahkan nilai 'online' ke ENUM tipe_penjualan.
        // Nilai lama (gofood/grabfood/shopeefood) dipertahankan agar data lama tetap valid.
        DB::statement("ALTER TABLE transaksis MODIFY COLUMN tipe_penjualan ENUM('offline', 'online', 'gofood', 'grabfood', 'shopeefood') NOT NULL DEFAULT 'offline'");

        // Pastikan kolom channel & catatan ada (aman bila migration 000012 belum dijalankan)
        Schema::table('transaksis', function (Blueprint $table) {
            if (! Schema::hasColumn('transaksis', 'channel')) {
                $table->string('channel')->nullable()->after('tipe_penjualan');
            }
            if (! Schema::hasColumn('transaksis', 'catatan')) {
                $table->text('catatan')->nullable()->after('status');
            }
        });
    }

    public function down(): void
    {
        DB::statement("ALTER TABLE transaksis MODIFY COLUMN tipe_penjualan ENUM('offline', 'gofood', 'grabfood', 'shopeefood') NOT NULL DEFAULT 'offline'");
    }
};
