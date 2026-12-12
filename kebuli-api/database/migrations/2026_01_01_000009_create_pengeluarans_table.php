<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void {
        Schema::create('pengeluarans', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->nullable()->constrained('users')->onDelete('set null');
            $table->string('kategori'); // Bahan Baku, Operasional, Gaji Staff, Lain-lain
            $table->string('keterangan');
            $table->decimal('jumlah', 12, 2);
            $table->date('tanggal');
            $table->string('bukti_path')->nullable(); // path to uploaded receipt image
            $table->timestamps();
        });
    }
    public function down(): void {
        Schema::dropIfExists('pengeluarans');
    }
};
