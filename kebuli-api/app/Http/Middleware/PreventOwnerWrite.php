<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class PreventOwnerWrite
{
    /**
     * Memastikan role Owner bersifat READ-ONLY di seluruh endpoint API,
     * kecuali POST /api/auth/logout. Role lain tidak terpengaruh sama sekali.
     */
    public function handle(Request $request, Closure $next): Response
    {
        $user = $request->user();

        if ($user && $user->role === 'owner') {
            $method = strtoupper($request->method());
            $isWriteMethod = in_array($method, ['POST', 'PUT', 'PATCH', 'DELETE'], true);
            $isLogout = $request->is('api/auth/logout');

            if ($isWriteMethod && ! $isLogout) {
                return response()->json([
                    'success' => false,
                    'message' => 'Akses ditolak. Role Owner bersifat Read-Only dan tidak dapat mengubah data operasional.',
                ], 403);
            }
        }

        return $next($request);
    }
}
