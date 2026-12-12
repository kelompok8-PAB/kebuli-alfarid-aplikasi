<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::table('pengeluarans', function (Blueprint $table) {
            if (! Schema::hasColumn('pengeluarans', 'bukti_path')) {
                // Path file bukti struk/nota di storage publik (disimpan via endpoint upload)
                $table->string('bukti_path')->nullable()->after('tanggal');
            }
        });
    }

    public function down(): void
    {
        Schema::table('pengeluarans', function (Blueprint $table) {
            if (Schema::hasColumn('pengeluarans', 'bukti_path')) {
                $table->dropColumn('bukti_path');
            }
        });
    }
};
