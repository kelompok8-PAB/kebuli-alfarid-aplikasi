<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Transaksi extends Model
{
    use HasFactory;

    protected $table = 'transaksis';

    protected $fillable = [
        'total_harga',
        'metode_pembayaran',
        'tanggal',
    ];

    public function details()
    {
        return $this->hasMany(DetailTransaksi::class);
    }
}
