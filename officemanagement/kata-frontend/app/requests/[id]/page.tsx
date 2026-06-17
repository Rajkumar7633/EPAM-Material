'use client';

import { use } from 'react';
import Link from 'next/link';
import DashboardLayout from '../../components/DashboardLayout';
import Table from '../../components/ui/Table';
import StatusBadge from '../../components/StatusBadge';
import { useRequests } from '../../context/RequestsContext';

interface TimelineStep {
  label: string;
  date: string;
  done: boolean;
  variant: 'blue' | 'green' | 'red' | 'gray';
}

export default function RequestDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = use(params);
  const { requests, loading } = useRequests();
  const req = requests.find((r) => r.id === id);

  if (loading && !req) {
    return (
      <DashboardLayout>
        <div className="py-12 text-center text-sm text-slate-500">Loading request…</div>
      </DashboardLayout>
    );
  }

  if (!req) {
    return (
      <DashboardLayout>
        <p className="text-sm text-slate-500">Request not found.</p>
      </DashboardLayout>
    );
  }

  const timelineSteps: TimelineStep[] = [
    { label: 'Submitted', date: req.date, done: true, variant: 'blue' },
    {
      label: req.status === 'REJECTED' ? 'Rejected' : 'Approved',
      date: req.status === 'PENDING' ? '' : (req.updatedAt || req.date),
      done: req.status !== 'PENDING',
      variant: req.status === 'REJECTED' ? 'red' : req.status === 'APPROVED' ? 'green' : 'gray',
    },
  ];

  return (
    <DashboardLayout>
      <div className="max-w-2xl space-y-5">
        <div>
          <Link
            href="/requests"
            className="inline-flex items-center gap-1.5 text-sm text-slate-500 hover:text-indigo-600 transition-colors font-medium"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 19l-7-7m0 0l7-7m-7 7h18"/>
            </svg>
            Back to requests
          </Link>
        </div>

        {/* Request details card */}
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
            <h2 className="text-sm font-semibold text-slate-900">Request {req.id}</h2>
            <StatusBadge status={req.status} />
          </div>
          <div className="px-6 py-5">
            <dl className="grid grid-cols-2 gap-x-8 gap-y-5 text-sm">
              <div>
                <dt className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-1">Date</dt>
                <dd className="text-slate-900 font-medium">{req.date}</dd>
              </div>
              <div>
                <dt className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-1">Status</dt>
                <dd><StatusBadge status={req.status} /></dd>
              </div>
              <div className="col-span-2">
                <dt className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-1">Remarks</dt>
                <dd className="text-slate-700">{req.remarks || <span className="text-slate-400">None</span>}</dd>
              </div>
              {req.rejectionReason && (
                <div className="col-span-2">
                  <dt className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-1">Rejection Reason</dt>
                  <dd className="text-rose-700 bg-rose-50 rounded-lg px-3 py-2 text-sm">{req.rejectionReason}</dd>
                </div>
              )}
            </dl>
          </div>
        </div>

        {/* Items card */}
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100">
            <h2 className="text-sm font-semibold text-slate-900">Requested Items</h2>
          </div>
          <div className="px-6 py-5">
            <Table headers={['Item Name', 'Quantity']}>
              {req.items.map((item, i) => (
                <tr key={i} className="hover:bg-slate-50 transition-colors">
                  <td className="px-6 py-3.5 text-sm font-medium text-slate-900">{item.itemName}</td>
                  <td className="px-6 py-3.5 text-sm text-slate-600">{item.quantity}</td>
                </tr>
              ))}
            </Table>
          </div>
        </div>

        {/* Timeline card */}
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100">
            <h2 className="text-sm font-semibold text-slate-900">Timeline</h2>
          </div>
          <div className="px-6 py-5">
            <ol className="relative border-l-2 border-slate-200 ml-3 space-y-6">
              {timelineSteps.map((step, i) => {
                const dotColor =
                  !step.done
                    ? 'bg-slate-300 border-slate-200'
                    : step.variant === 'green'
                    ? 'bg-emerald-500 border-emerald-200'
                    : step.variant === 'red'
                    ? 'bg-rose-500 border-rose-200'
                    : 'bg-indigo-500 border-indigo-200';

                return (
                  <li key={i} className="ml-5">
                    <span
                      className={`absolute -left-2 w-4 h-4 rounded-full border-2 border-white ${dotColor}`}
                    />
                    <p className={`text-sm font-semibold ${!step.done ? 'text-slate-400' : 'text-slate-900'}`}>
                      {step.label}
                    </p>
                    {step.date ? (
                      <p className="text-xs text-slate-400 mt-0.5">{step.date}</p>
                    ) : (
                      <p className="text-xs text-slate-400 mt-0.5">Awaiting decision</p>
                    )}
                  </li>
                );
              })}
            </ol>
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
}
