<?php

namespace Database\Factories;

use App\Models\Category;
use App\Models\Report;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends \Illuminate\Database\Eloquent\Factories\Factory<\App\Models\Report>
 */
class ReportFactory extends Factory
{
    public function definition(): array
    {
        // titulo, descripcion y la categoria que le toca
        $ejemplos = [
            ['Foco fundido en el pasillo', 'El foco del pasillo del segundo piso no prende desde hace dias.', 'Electricidad'],
            ['Contacto sin corriente', 'Los contactos de la pared del fondo no tienen corriente.', 'Electricidad'],
            ['Lavabo tapado', 'El lavabo del baño de hombres esta tapado y se sale el agua.', 'Baños'],
            ['Proyector no enciende', 'El proyector del aula no prende, ya revisamos el cable.', 'Aulas'],
            ['No hay wifi en la biblioteca', 'La red del campus no conecta en la biblioteca.', 'Internet'],
            ['Banca rota', 'Hay una banca rota en la explanada, alguien se puede lastimar.', 'Otro'],
        ];

        [$titulo, $descripcion, $categoria] = fake()->randomElement($ejemplos);

        return [
            'user_id' => User::factory(),
            'category_id' => Category::firstOrCreate(['name' => $categoria])->id,
            'title' => $titulo,
            'description' => $descripcion,
            'location' => fake()->randomElement(['Edificio A', 'Edificio B', 'Biblioteca', 'Cafeteria', 'Laboratorio 3']),
            'photo_path' => null,
            'status' => fake()->randomElement(Report::STATUSES),
        ];
    }
}
