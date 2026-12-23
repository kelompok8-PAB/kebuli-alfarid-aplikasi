<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class BahanBaku extends Model
{
    use HasFactory;

    protected $table = 'bahan_bakus';

    protected $fillable = [
        'nama_bahan',
        'satuan',
        'stok',
        'stok_minimum',
    ];

    protected $casts = [
        'stok' => 'float',
        'stok_minimum' => 'float',
    ];

    public function mutasiStoks()
    {
        return $this->hasMany(MutasiStok::class, 'bahan_baku_id');
    }
}
