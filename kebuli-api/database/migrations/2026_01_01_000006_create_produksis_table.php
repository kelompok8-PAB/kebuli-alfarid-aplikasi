<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void {
        Schema::create('produksis', function (Blueprint $table) {
            $table->id();
            $table->foreignId('menu_id')->constrained('menus')->onDelete('cascade');
            $table->integer('jumlah_produksi');
            $table->date('tanggal');
            $table->timestamps();
        });
    }
    public function down(): void {
        Schema::dropIfExists('produksis');
    }
};
