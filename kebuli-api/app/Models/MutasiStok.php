<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class MutasiStok extends Model
{
    use HasFactory;

    protected $table = 'mutasi_stoks';

    protected $fillable = [
        'bahan_baku_id',
        'jumlah',
        'tipe',
        'keterangan',
        'tanggal',
    ];

    protected $casts = [
        'jumlah' => 'float',
    ];

    public function bahanBaku()
    {
        return $this->belongsTo(BahanBaku::class);
    }
}
