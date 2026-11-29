<?php

namespace Database\Seeders;

use App\Models\Report;
use App\Models\User;
use Illuminate\Database\Seeder;

class ReportSeeder extends Seeder
{
    public function run(): void
    {
        $alumno = User::where('email', 'alumno@reportacampus.test')->first();

        // 5 reportes de ejemplo hechos por el alumno
        Report::factory()->count(5)->create([
            'user_id' => $alumno->id,
        ]);
    }
}
