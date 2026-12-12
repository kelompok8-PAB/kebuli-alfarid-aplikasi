<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::table('transaksis', function (Blueprint $table) {
            // Channel online: gofood, grabfood, shopeefood (null untuk penjualan offline)
            $table->string('channel')->nullable()->after('tipe_penjualan');
            // Catatan tambahan dari kasir (opsional)
            $table->text('catatan')->nullable()->after('status');
        });
    }

    public function down(): void
    {
        Schema::table('transaksis', function (Blueprint $table) {
            $table->dropColumn(['channel', 'catatan']);
        });
    }
};
