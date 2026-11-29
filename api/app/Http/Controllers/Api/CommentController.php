<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreCommentRequest;
use App\Http\Resources\CommentResource;
use App\Models\Comment;
use App\Models\Report;
use Illuminate\Support\Facades\Gate;

class CommentController extends Controller
{
    public function index(Report $report)
    {
        // los mas antiguos primero, como en un chat
        $comments = $report->comments()->with('user')->oldest()->oldest('id')->get();

        return CommentResource::collection($comments);
    }

    public function store(StoreCommentRequest $request, Report $report)
    {
        $comment = $report->comments()->create([
            'user_id' => $request->user()->id,
            'body' => $request->body,
        ]);

        $comment->load('user');

        return (new CommentResource($comment))->response()->setStatusCode(201);
    }

    public function destroy(Comment $comment)
    {
        Gate::authorize('delete', $comment);

        $comment->delete();

        return response()->noContent();
    }
}
