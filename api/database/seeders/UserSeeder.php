<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Seeder;

class UserSeeder extends Seeder
{
    public function run(): void
    {
        // usuarios de prueba, la contraseña de los dos es "password"
        User::factory()->create([
            'name' => 'Administrador',
            'email' => 'admin@reportacampus.test',
            'role' => 'admin',
        ]);

        User::factory()->create([
            'name' => 'Alumno de Prueba',
            'email' => 'alumno@reportacampus.test',
            'role' => 'alumno',
        ]);
    }
}
