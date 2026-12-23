<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (Schema::hasTable('bahan_bakus') && ! Schema::hasColumn('bahan_bakus', 'stok_minimum')) {
            Schema::table('bahan_bakus', function (Blueprint $table) {
                $table->decimal('stok_minimum', 10, 2)->default(5)->after('stok');
            });
        }

        if (Schema::hasTable('produksis') && ! Schema::hasColumn('produksis', 'keterangan')) {
            Schema::table('produksis', function (Blueprint $table) {
                $table->text('keterangan')->nullable()->after('tanggal');
            });
        }
    }

    public function down(): void
    {
        if (Schema::hasTable('produksis') && Schema::hasColumn('produksis', 'keterangan')) {
            Schema::table('produksis', function (Blueprint $table) {
                $table->dropColumn('keterangan');
            });
        }
    }
};
