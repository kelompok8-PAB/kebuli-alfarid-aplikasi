<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

class LaporanController extends Controller
{
    public function keuangan(Request $request) { return response()->json(['success' => true, 'data' => []]); }
    public function operasional(Request $request) { return response()->json(['success' => true, 'data' => []]); }
}
