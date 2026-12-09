<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

class MutasiStokController extends Controller
{
    public function index() { return response()->json(['success' => true, 'data' => []]); }
    public function store(Request $request) { return response()->json(['success' => true, 'data' => null]); }
}
