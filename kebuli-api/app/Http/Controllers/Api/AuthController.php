<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

class AuthController extends Controller
{
    public function login(Request $request)
    {
        return response()->json(['success' => true, 'message' => 'Login endpoint skeleton', 'data' => null]);
    }

    public function register(Request $request)
    {
        return response()->json(['success' => true, 'message' => 'Register endpoint skeleton', 'data' => null]);
    }

    public function logout(Request $request)
    {
        return response()->json(['success' => true, 'message' => 'Logout endpoint skeleton', 'data' => null]);
    }
}
