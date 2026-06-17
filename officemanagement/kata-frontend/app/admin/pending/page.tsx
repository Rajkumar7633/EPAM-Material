'use client';

import Link from 'next/link';
import DashboardLayout from '../../components/DashboardLayout';
import Table from '../../components/ui/Table';
import EmptyState from '../../components/EmptyState';
import { useRequests } from '../../context/RequestsContext';

export default function AdminPendingPage() {
  const { requests, loading, refreshRequests } = useRequests();
  const pending = requests.filter((r) => r.status === 'PENDING');

  return (
    <DashboardLayout>
      <div className="space-y-5">
        {/* Header */}
        <div className="flex items-center justify-between gap-4">
          <div>
            <h2 className="text-xl font-bold text-slate-900">Pending Requests</h2>
            <p className="text-sm text-slate-500 mt-0.5">
              {pending.length} request{pending.length !== 1 ? 's' : ''} awaiting review
            </p>
          </div>
          <button
            type="button"
            onClick={refreshRequests}
            disabled={loading}
            className="text-sm text-indigo-600 hover:text-indigo-700 font-medium disabled:text-slate-400 transition-colors"
          >
            {loading ? 'Refreshing…' : 'Refresh'}
          </button>
        </div>

        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-6 py-5">
            {loading ? (
              <div className="py-12 text-center text-sm text-slate-500">Loading requests…</div>
            ) : pending.length === 0 ? (
              <EmptyState type="no-requests" message="No pending requests — all caught up!" />
            ) : (
              <Table headers={['Request ID', 'Employee', 'Date', 'Items', 'Remarks', 'Action']}>
                {pending.map((req) => (
                  <tr key={req.id} className="hover:bg-slate-50 transition-colors">
                    <td className="px-6 py-3.5 text-sm font-semibold text-slate-900">{req.id}</td>
                    <td className="px-6 py-3.5 text-sm text-slate-600">{req.requestedBy}</td>
                    <td className="px-6 py-3.5 text-sm text-slate-500">{req.date}</td>
                    <td className="px-6 py-3.5 text-sm text-slate-600 max-w-xs truncate">
                      {req.items.map((i) => `${i.itemName} ×${i.quantity}`).join(', ')}
                    </td>
                    <td className="px-6 py-3.5 text-sm text-slate-500 max-w-xs truncate">
                      {req.remarks || '—'}
                    </td>
                    <td className="px-6 py-3.5">
                      <Link
                        href={`/admin/review/${req.id}`}
                        className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-indigo-600 text-white text-xs font-semibold rounded-lg hover:bg-indigo-700 transition-colors"
                      >
                        <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/>
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/>
                        </svg>
                        Review
                      </Link>
                    </td>
                  </tr>
                ))}
              </Table>
            )}
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
}
