<?php

namespace App\Policies;

use App\Models\Report;
use App\Models\User;

class ReportPolicy
{
    // solo el que hizo el reporte o un admin lo pueden borrar
    public function delete(User $user, Report $report): bool
    {
        return $user->id === $report->user_id || $user->isAdmin();
    }

    // solo un admin puede cambiar el estado
    public function updateStatus(User $user, Report $report): bool
    {
        return $user->isAdmin();
    }
}
