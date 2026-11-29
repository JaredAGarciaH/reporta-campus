<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StoreReportRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        // el texto tiene que venir en UTF-8, si no la base de datos truena
        $utf8 = function (string $attribute, mixed $value, \Closure $fail) {
            if (is_string($value) && ! mb_check_encoding($value, 'UTF-8')) {
                $fail('El texto tiene caracteres invalidos, envialo en UTF-8.');
            }
        };

        return [
            'title' => ['required', 'string', 'max:255', $utf8],
            'description' => ['required', 'string', $utf8],
            'category_id' => ['required', 'integer', 'exists:categories,id'],
            'location' => ['nullable', 'string', 'max:255', $utf8],
            'photo' => ['nullable', 'image', 'max:5120'], // 5 MB
        ];
    }

    public function messages(): array
    {
        return [
            'title.required' => 'El titulo es obligatorio.',
            'title.max' => 'El titulo no puede tener mas de 255 caracteres.',
            'description.required' => 'La descripcion es obligatoria.',
            'category_id.required' => 'La categoria es obligatoria.',
            'category_id.exists' => 'La categoria no existe.',
            'location.max' => 'La ubicacion no puede tener mas de 255 caracteres.',
            'photo.image' => 'La foto debe ser una imagen (jpg, png, etc).',
            'photo.max' => 'La foto no puede pesar mas de 5 MB.',
        ];
    }
}
