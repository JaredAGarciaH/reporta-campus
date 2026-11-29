<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreReportRequest;
use App\Http\Requests\UpdateReportStatusRequest;
use App\Http\Resources\ReportResource;
use App\Models\Report;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Gate;
use Illuminate\Support\Facades\Storage;
use Illuminate\Validation\Rule;

class ReportController extends Controller
{
    public function index(Request $request)
    {
        $request->validate([
            'status' => ['nullable', Rule::in(Report::STATUSES)],
            'category_id' => ['nullable', 'integer'],
        ], [
            'status.in' => 'El estado debe ser pendiente, en_proceso o resuelto.',
        ]);

        $reports = Report::with(['category', 'user'])
            ->withCount('comments')
            ->when($request->status, fn ($q, $status) => $q->where('status', $status))
            ->when($request->category_id, fn ($q, $id) => $q->where('category_id', $id))
            ->when($request->boolean('mine'), fn ($q) => $q->where('user_id', $request->user()->id))
            ->latest()
            ->latest('id')
            ->paginate(15)
            ->withQueryString();

        return ReportResource::collection($reports);
    }

    public function store(StoreReportRequest $request)
    {
        $photoPath = null;

        if ($request->hasFile('photo')) {
            $photoPath = $request->file('photo')->store('reports', config('filesystems.reports_disk'));
        }

        try {
            $report = Report::create([
                'user_id' => $request->user()->id,
                'category_id' => $request->category_id,
                'title' => $request->title,
                'description' => $request->description,
                'location' => $request->location,
                'photo_path' => $photoPath,
                'status' => 'pendiente', // siempre empieza pendiente
            ]);
        } catch (\Throwable $e) {
            // si no se pudo guardar el reporte, se borra la foto para que no quede suelta
            if ($photoPath) {
                Storage::disk(config('filesystems.reports_disk'))->delete($photoPath);
            }

            throw $e;
        }

        $report->load(['category', 'user'])->loadCount('comments');

        return (new ReportResource($report))->response()->setStatusCode(201);
    }

    public function show(Report $report)
    {
        $report->load([
            'category',
            'user',
            'comments' => fn ($q) => $q->with('user')->oldest()->oldest('id'),
        ])->loadCount('comments');

        return new ReportResource($report);
    }

    public function updateStatus(UpdateReportStatusRequest $request, Report $report)
    {
        Gate::authorize('updateStatus', $report);

        $report->update(['status' => $request->status]);

        $report->load(['category', 'user'])->loadCount('comments');

        return new ReportResource($report);
    }

    public function destroy(Request $request, Report $report)
    {
        Gate::authorize('delete', $report);

        if ($report->photo_path) {
            Storage::disk(config('filesystems.reports_disk'))->delete($report->photo_path);
        }

        $report->delete();

        return response()->noContent();
    }
}
