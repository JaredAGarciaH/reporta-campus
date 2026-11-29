<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;
use Illuminate\Support\Facades\Storage;

class ReportResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'title' => $this->title,
            'description' => $this->description,
            'location' => $this->location,
            'status' => $this->status,
            'category' => [
                'id' => $this->category->id,
                'name' => $this->category->name,
            ],
            'user' => [
                'id' => $this->user->id,
                'name' => $this->user->name,
            ],
            'photo_url' => $this->photo_path
                ? Storage::disk(config('filesystems.reports_disk'))->url($this->photo_path)
                : null,
            'comments_count' => $this->comments_count ?? $this->comments()->count(),
            'created_at' => $this->created_at,
            // para que la app sepa si mostrar el boton de borrar
            'can_delete' => (bool) $request->user()?->can('delete', $this->resource),
            // los comentarios solo salen en el detalle
            'comments' => CommentResource::collection($this->whenLoaded('comments')),
        ];
    }
}
