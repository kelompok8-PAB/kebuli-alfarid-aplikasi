<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Produksi extends Model
{
    use HasFactory;

    protected $table = 'produksis';

    protected $fillable = [
        'menu_id',
        'jumlah_produksi',
        'tanggal',
        'keterangan',
    ];

    protected $casts = [
        'jumlah_produksi' => 'integer',
    ];

    public function menu()
    {
        return $this->belongsTo(Menu::class);
    }
}
