<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Pengeluaran extends Model
{
    use HasFactory;

    protected $table = 'pengeluarans';

    protected $fillable = [
        'user_id',
        'kategori',
        'keterangan',
        'jumlah',
        'tanggal',
        'bukti_path',
    ];

    public function user()
    {
        return $this->belongsTo(User::class);
    }
}
