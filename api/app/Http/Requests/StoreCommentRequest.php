<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StoreCommentRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'body' => ['required', 'string', 'max:1000', function (string $attribute, mixed $value, \Closure $fail) {
                if (is_string($value) && ! mb_check_encoding($value, 'UTF-8')) {
                    $fail('El texto tiene caracteres invalidos, envialo en UTF-8.');
                }
            }],
        ];
    }

    public function messages(): array
    {
        return [
            'body.required' => 'El comentario no puede ir vacio.',
            'body.max' => 'El comentario no puede tener mas de 1000 caracteres.',
        ];
    }
}
