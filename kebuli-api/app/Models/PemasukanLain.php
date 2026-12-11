<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class PemasukanLain extends Model
{
    use HasFactory;

    protected $table = 'pemasukan_lains';

    protected $fillable = [
        'user_id',
        'sumber',
        'keterangan',
        'jumlah',
        'tanggal',
    ];

    public function user()
    {
        return $this->belongsTo(User::class);
    }
}
