<?php

namespace Database\Seeders;

use App\Models\Category;
use Illuminate\Database\Seeder;

class CategorySeeder extends Seeder
{
    public function run(): void
    {
        $categorias = ['Electricidad', 'Baños', 'Aulas', 'Internet', 'Otro'];

        foreach ($categorias as $nombre) {
            Category::firstOrCreate(['name' => $nombre]);
        }
    }
}
