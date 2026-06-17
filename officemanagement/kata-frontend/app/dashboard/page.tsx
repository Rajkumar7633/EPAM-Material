'use client';

import Link from 'next/link';
import { useEffect, useState, type ReactNode } from 'react';
import { useUser } from '../context/UserContext';
import { useRequests } from '../context/RequestsContext';
import { useInventory } from '../context/InventoryContext';
import DashboardLayout from '../components/DashboardLayout';
import Button from '../components/ui/Button';
import StatusBadge from '../components/StatusBadge';
import Table from '../components/ui/Table';
import EmptyState from '../components/EmptyState';
import { StatCardSkeleton, TableSkeleton } from '../components/ui/Skeleton';

function StatCard({
  label,
  value,
  iconBg,
  icon,
  textColor,
}: {
  label: string;
  value: number;
  iconBg: string;
  icon: ReactNode;
  textColor: string;
}) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-6 hover:shadow-md transition-shadow">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-sm font-medium text-slate-500">{label}</p>
          <p className={`text-3xl font-bold mt-1.5 ${textColor}`}>{value}</p>
        </div>
        <div className={`w-11 h-11 rounded-xl flex items-center justify-center shrink-0 ${iconBg}`}>
          {icon}
        </div>
      </div>
    </div>
  );
}

export default function DashboardPage() {
  const { currentUser } = useUser();
  const { requests, refreshRequests, loading: requestsLoading } = useRequests();
  const { inventory } = useInventory();

  const [mounted, setMounted] = useState(false);
  useEffect(() => { setMounted(true); }, []);

  if (!currentUser) return null;

  const isAdmin = currentUser.role === 'admin';

  const myRequests = isAdmin
    ? requests
    : requests.filter((r) => r.requestedBy === currentUser.email);

  const pendingRequests = myRequests.filter((r) => r.status === 'PENDING');
  const recent = myRequests.slice(0, 5);
  const pending = pendingRequests.length;
  const approved = myRequests.filter((r) => r.status === 'APPROVED').length;
  const rejected = myRequests.filter((r) => r.status === 'REJECTED').length;

  return (
    <DashboardLayout>
      <div className="space-y-6">
        {/* Page header */}
        <div className="flex items-start justify-between gap-4">
          <div>
            <h2 className="text-xl font-bold text-slate-900">
              Welcome back, {currentUser.name} 👋
            </h2>
            <p className="text-sm text-slate-500 mt-1">
              {isAdmin
                ? 'Here\'s an overview of all supply requests.'
                : 'Here\'s a summary of your supply requests.'}
            </p>
          </div>
          {!isAdmin && (
            <div className="flex items-center gap-2 shrink-0">
              <button
                type="button"
                onClick={refreshRequests}
                disabled={requestsLoading}
                className="text-sm text-indigo-600 hover:text-indigo-700 font-medium disabled:text-slate-400 transition-colors"
              >
                {requestsLoading ? 'Refreshing…' : 'Refresh'}
              </button>
              <Link href="/requests/new">
                <Button>
                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4"/>
                  </svg>
                  New Request
                </Button>
              </Link>
            </div>
          )}
        </div>

        {/* Stat cards */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
          {!mounted ? (
            <>
              <StatCardSkeleton />
              <StatCardSkeleton />
              <StatCardSkeleton />
              <StatCardSkeleton />
            </>
          ) : isAdmin ? (
            <>
              <StatCard
                label="Total Requests"
                value={myRequests.length}
                textColor="text-indigo-600"
                iconBg="bg-indigo-50"
                icon={
                  <svg className="w-5 h-5 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                  </svg>
                }
              />
              <StatCard
                label="Pending"
                value={pending}
                textColor="text-amber-600"
                iconBg="bg-amber-50"
                icon={
                  <svg className="w-5 h-5 text-amber-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                }
              />
              <StatCard
                label="Approved"
                value={approved}
                textColor="text-emerald-600"
                iconBg="bg-emerald-50"
                icon={
                  <svg className="w-5 h-5 text-emerald-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                }
              />
              <StatCard
                label="Inventory Items"
                value={inventory.length}
                textColor="text-purple-600"
                iconBg="bg-purple-50"
                icon={
                  <svg className="w-5 h-5 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"/>
                  </svg>
                }
              />
            </>
          ) : (
            <>
              <StatCard
                label="Total"
                value={myRequests.length}
                textColor="text-indigo-600"
                iconBg="bg-indigo-50"
                icon={
                  <svg className="w-5 h-5 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                  </svg>
                }
              />
              <StatCard
                label="Pending"
                value={pending}
                textColor="text-amber-600"
                iconBg="bg-amber-50"
                icon={
                  <svg className="w-5 h-5 text-amber-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                }
              />
              <StatCard
                label="Approved"
                value={approved}
                textColor="text-emerald-600"
                iconBg="bg-emerald-50"
                icon={
                  <svg className="w-5 h-5 text-emerald-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                }
              />
              <StatCard
                label="Rejected"
                value={rejected}
                textColor="text-rose-600"
                iconBg="bg-rose-50"
                icon={
                  <svg className="w-5 h-5 text-rose-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                }
              />
            </>
          )}
        </div>

        {/* Admin: pending requests table */}
        {isAdmin && (
          <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
            <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
              <h2 className="text-sm font-semibold text-slate-900">Pending Requests</h2>
              <button
                type="button"
                onClick={refreshRequests}
                disabled={requestsLoading}
                className="text-xs font-medium text-indigo-600 hover:text-indigo-700 disabled:text-slate-400 transition-colors"
              >
                {requestsLoading ? 'Refreshing…' : 'Refresh'}
              </button>
            </div>
            <div className="px-6 py-5">
              {!mounted ? (
                <TableSkeleton rows={3} />
              ) : pendingRequests.length === 0 ? (
                <EmptyState type="no-requests" message="No pending requests — all caught up!" />
              ) : (
                <>
                  <Table headers={['Request ID', 'Employee', 'Date', 'Items', 'Action']}>
                    {pendingRequests.slice(0, 5).map((req) => (
                      <tr key={req.id} className="hover:bg-slate-50 transition-colors">
                        <td className="px-6 py-3.5 text-sm font-semibold text-indigo-600">{req.id}</td>
                        <td className="px-6 py-3.5 text-sm text-slate-600">{req.requestedBy}</td>
                        <td className="px-6 py-3.5 text-sm text-slate-500">{req.date}</td>
                        <td className="px-6 py-3.5 text-sm text-slate-600 max-w-xs truncate">
                          {req.items.map((i) => `${i.itemName} ×${i.quantity}`).join(', ')}
                        </td>
                        <td className="px-6 py-3.5">
                          <Link
                            href={`/admin/review/${req.id}`}
                            className="inline-flex items-center gap-1 px-3 py-1.5 bg-indigo-600 text-white text-xs font-semibold rounded-lg hover:bg-indigo-700 transition-colors"
                          >
                            Review
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </Table>
                  {pendingRequests.length > 5 && (
                    <div className="mt-4 text-right">
                      <Link href="/admin/pending" className="text-sm text-indigo-600 hover:text-indigo-700 font-medium hover:underline">
                        View all pending →
                      </Link>
                    </div>
                  )}
                </>
              )}
            </div>
          </div>
        )}

        {/* Employee: recent requests */}
        {!isAdmin && (
          <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
            <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
              <h2 className="text-sm font-semibold text-slate-900">Recent Requests</h2>
              {mounted && myRequests.length > 5 && (
                <Link href="/requests" className="text-xs font-medium text-indigo-600 hover:text-indigo-700 hover:underline">
                  View all →
                </Link>
              )}
            </div>
            <div className="px-6 py-5">
              {!mounted ? (
                <TableSkeleton rows={3} />
              ) : recent.length === 0 ? (
                <EmptyState type="no-requests" />
              ) : (
                <Table headers={['Request ID', 'Date', 'Items', 'Remarks', 'Status']}>
                  {recent.map((req) => (
                    <tr key={req.id} className="hover:bg-slate-50 transition-colors">
                      <td className="px-6 py-3.5 text-sm font-semibold text-indigo-600">
                        <Link href={`/requests/${req.id}`} className="hover:underline">{req.id}</Link>
                      </td>
                      <td className="px-6 py-3.5 text-sm text-slate-500">{req.date}</td>
                      <td className="px-6 py-3.5 text-sm text-slate-600 max-w-xs truncate">
                        {req.items.map((i) => `${i.itemName} ×${i.quantity}`).join(', ')}
                      </td>
                      <td className="px-6 py-3.5 text-sm text-slate-500 max-w-xs truncate">{req.remarks || '—'}</td>
                      <td className="px-6 py-3.5"><StatusBadge status={req.status} /></td>
                    </tr>
                  ))}
                </Table>
              )}
            </div>
          </div>
        )}
      </div>
    </DashboardLayout>
  );
}
