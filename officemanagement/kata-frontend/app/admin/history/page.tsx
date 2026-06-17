'use client';

import { useState } from 'react';
import Link from 'next/link';
import DashboardLayout from '../../components/DashboardLayout';
import Table from '../../components/ui/Table';
import StatusBadge from '../../components/StatusBadge';
import EmptyState from '../../components/EmptyState';
import { useRequests } from '../../context/RequestsContext';
import type { RequestStatus } from '../../lib/types';

type FilterTab = 'ALL' | RequestStatus;

const TABS: { label: string; value: FilterTab }[] = [
  { label: 'All', value: 'ALL' },
  { label: 'Pending', value: 'PENDING' },
  { label: 'Approved', value: 'APPROVED' },
  { label: 'Rejected', value: 'REJECTED' },
];

export default function AdminHistoryPage() {
  const { requests, loading, refreshRequests } = useRequests();
  const [activeTab, setActiveTab] = useState<FilterTab>('ALL');

  const filtered =
    activeTab === 'ALL' ? requests : requests.filter((r) => r.status === activeTab);

  const counts = {
    ALL: requests.length,
    PENDING: requests.filter((r) => r.status === 'PENDING').length,
    APPROVED: requests.filter((r) => r.status === 'APPROVED').length,
    REJECTED: requests.filter((r) => r.status === 'REJECTED').length,
  };

  return (
    <DashboardLayout>
      <div className="space-y-5">
        {/* Header */}
        <div className="flex items-center justify-between gap-4">
          <div>
            <h2 className="text-xl font-bold text-slate-900">Request History</h2>
            <p className="text-sm text-slate-500 mt-0.5">All supply requests across the organization</p>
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
          {/* Filter tabs */}
          <div className="flex border-b border-slate-100 px-2">
            {TABS.map((tab) => (
              <button
                key={tab.value}
                type="button"
                onClick={() => setActiveTab(tab.value)}
                className={`flex items-center gap-1.5 px-4 py-3.5 text-sm font-medium border-b-2 transition-colors ${
                  activeTab === tab.value
                    ? 'border-indigo-600 text-indigo-600'
                    : 'border-transparent text-slate-500 hover:text-slate-700 hover:border-slate-200'
                }`}
              >
                {tab.label}
                <span
                  className={`text-xs px-1.5 py-0.5 rounded-full font-semibold ${
                    activeTab === tab.value
                      ? 'bg-indigo-100 text-indigo-600'
                      : 'bg-slate-100 text-slate-500'
                  }`}
                >
                  {counts[tab.value]}
                </span>
              </button>
            ))}
          </div>

          <div className="p-6">
            {loading ? (
              <div className="py-12 text-center text-sm text-slate-500">Loading requests…</div>
            ) : filtered.length === 0 ? (
              <EmptyState type="no-requests" />
            ) : (
              <Table
                headers={['Request ID', 'Employee', 'Date', 'Items', 'Status', 'Updated', 'Rejection Reason']}
              >
                {filtered.map((req) => (
                  <tr key={req.id} className="hover:bg-slate-50 transition-colors">
                    <td className="px-6 py-3.5 text-sm font-semibold text-indigo-600">
                      <Link href={`/admin/review/${req.id}`} className="hover:underline">
                        {req.id}
                      </Link>
                    </td>
                    <td className="px-6 py-3.5 text-sm text-slate-600">{req.requestedBy}</td>
                    <td className="px-6 py-3.5 text-sm text-slate-500">{req.date}</td>
                    <td className="px-6 py-3.5 text-sm text-slate-600 max-w-xs truncate">
                      {req.items.map((i) => `${i.itemName} ×${i.quantity}`).join(', ')}
                    </td>
                    <td className="px-6 py-3.5">
                      <StatusBadge status={req.status} />
                    </td>
                    <td className="px-6 py-3.5 text-sm text-slate-500">{req.updatedAt || '—'}</td>
                    <td className="px-6 py-3.5 text-sm text-slate-500 max-w-xs truncate">
                      {req.rejectionReason || '—'}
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
