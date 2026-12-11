<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void {
        Schema::create('transaksis', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->nullable()->constrained('users')->onDelete('set null');
            $table->enum('tipe_penjualan', ['offline', 'gofood', 'grabfood', 'shopeefood'])->default('offline');
            $table->decimal('total_harga', 12, 2);
            $table->string('metode_pembayaran'); // Cash, Transfer, QRIS, etc.
            $table->string('status')->default('completed');
            $table->date('tanggal');
            $table->timestamps();
        });
    }
    public function down(): void {
        Schema::dropIfExists('transaksis');
    }
};
