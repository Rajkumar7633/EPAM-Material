'use client';

import { use, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import DashboardLayout from '../../../components/DashboardLayout';
import Table from '../../../components/ui/Table';
import Button from '../../../components/ui/Button';
import StatusBadge from '../../../components/StatusBadge';
import Modal from '../../../components/ui/Modal';
import Textarea from '../../../components/ui/Textarea';
import { useRequests } from '../../../context/RequestsContext';
import { useInventory } from '../../../context/InventoryContext';

export default function AdminReviewPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = use(params);
  const { requests, approveRequest, rejectRequest, loading: requestsLoading } = useRequests();
  const { inventory } = useInventory();
  const router = useRouter();

  const req = requests.find((r) => r.id === id);

  const [rejectOpen, setRejectOpen] = useState(false);
  const [rejectReason, setRejectReason] = useState('');
  const [rejectError, setRejectError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [actionLoading, setActionLoading] = useState(false);
  const [approveError, setApproveError] = useState('');

  if (requestsLoading && !req) {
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

  const isPending = req.status === 'PENDING';

  const handleApprove = async () => {
    setActionLoading(true);
    setApproveError('');
    try {
      await approveRequest(req.id);
      setSuccessMsg('Request approved successfully.');
      setTimeout(() => router.push('/admin/pending'), 2000);
    } catch (err: unknown) {
      setApproveError(err instanceof Error ? err.message : 'Failed to approve');
    } finally {
      setActionLoading(false);
    }
  };

  const handleRejectConfirm = async () => {
    if (!rejectReason.trim()) {
      setRejectError('Rejection reason is required.');
      return;
    }
    setActionLoading(true);
    try {
      await rejectRequest(req.id, rejectReason.trim());
      setRejectOpen(false);
      setSuccessMsg('Request rejected.');
      setTimeout(() => router.push('/admin/pending'), 2000);
    } catch (err: unknown) {
      setRejectError(err instanceof Error ? err.message : 'Failed to reject');
    } finally {
      setActionLoading(false);
    }
  };

  const getStock = (itemName: string) =>
    inventory.find((i) => i.name.toLowerCase() === itemName.toLowerCase())?.quantity ?? null;

  const hasShortage = req.items.some((item) => {
    const stock = getStock(item.itemName);
    return stock !== null && item.quantity > stock;
  });

  return (
    <DashboardLayout>
      <div className="max-w-2xl space-y-5">
        {/* Back link */}
        <div>
          <Link
            href="/admin/pending"
            className="inline-flex items-center gap-1.5 text-sm text-slate-500 hover:text-indigo-600 transition-colors font-medium"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 19l-7-7m0 0l7-7m-7 7h18"/>
            </svg>
            Back to pending
          </Link>
        </div>

        {/* Success banner */}
        {successMsg && (
          <div className="flex items-center gap-3 p-4 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800">
            <svg className="w-5 h-5 text-emerald-500 shrink-0" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd"/>
            </svg>
            <p className="text-sm font-medium">{successMsg} Redirecting…</p>
          </div>
        )}

        {/* Stock shortage warning */}
        {hasShortage && isPending && (
          <div className="flex items-start gap-3 p-4 bg-amber-50 border border-amber-200 rounded-xl">
            <svg className="w-5 h-5 text-amber-500 shrink-0 mt-0.5" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
              <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd"/>
            </svg>
            <div>
              <p className="text-sm font-semibold text-amber-800">Insufficient Stock Warning</p>
              <p className="text-xs text-amber-700 mt-0.5">Some items in this request exceed available inventory.</p>
            </div>
          </div>
        )}

        {/* Request info card */}
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
            <h2 className="text-sm font-semibold text-slate-900">Request {req.id}</h2>
            <StatusBadge status={req.status} />
          </div>
          <div className="px-6 py-5">
            <dl className="grid grid-cols-2 gap-x-8 gap-y-5 text-sm">
              <div>
                <dt className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-1">Employee</dt>
                <dd className="text-slate-900 font-medium">{req.requestedBy}</dd>
              </div>
              <div>
                <dt className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-1">Date</dt>
                <dd className="text-slate-900 font-medium">{req.date}</dd>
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
            <Table headers={['Item Name', 'Qty Requested', 'Stock Available', 'Note']}>
              {req.items.map((item, i) => {
                const stock = getStock(item.itemName);
                const shortage = stock !== null && item.quantity > stock;
                return (
                  <tr key={i} className={shortage ? 'bg-rose-50' : 'hover:bg-slate-50 transition-colors'}>
                    <td className="px-6 py-3.5 text-sm font-medium text-slate-900">{item.itemName}</td>
                    <td className="px-6 py-3.5 text-sm text-slate-600">{item.quantity}</td>
                    <td className={`px-6 py-3.5 text-sm font-semibold ${shortage ? 'text-rose-700' : 'text-emerald-700'}`}>
                      {stock !== null ? stock : (
                        <span className="text-slate-400 font-normal">Unknown</span>
                      )}
                    </td>
                    <td className="px-6 py-3.5 text-sm">
                      {shortage && (
                        <span className="inline-flex items-center gap-1 text-rose-700 font-medium text-xs">
                          <svg className="w-3.5 h-3.5" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
                            <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd"/>
                          </svg>
                          Insufficient stock
                        </span>
                      )}
                    </td>
                  </tr>
                );
              })}
            </Table>
          </div>
        </div>

        {/* Error */}
        {approveError && (
          <div className="flex items-center gap-2.5 p-4 bg-rose-50 border border-rose-200 rounded-xl text-rose-800">
            <svg className="w-4 h-4 text-rose-500 shrink-0" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
              <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd"/>
            </svg>
            <p className="text-sm">{approveError}</p>
          </div>
        )}

        {/* Actions */}
        {isPending && (
          <div className="flex gap-3">
            <Button
              onClick={handleApprove}
              disabled={!!successMsg || actionLoading}
            >
              {actionLoading ? (
                <span className="flex items-center gap-2">
                  <svg className="w-4 h-4 animate-spin" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"/>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                  </svg>
                  Processing…
                </span>
              ) : (
                <span className="flex items-center gap-1.5">
                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7"/>
                  </svg>
                  Approve
                </span>
              )}
            </Button>
            <Button
              variant="danger"
              onClick={() => {
                setRejectReason('');
                setRejectError('');
                setRejectOpen(true);
              }}
              disabled={!!successMsg || actionLoading}
            >
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12"/>
              </svg>
              Reject
            </Button>
          </div>
        )}
      </div>

      {/* Reject Modal */}
      <Modal
        isOpen={rejectOpen}
        onClose={() => setRejectOpen(false)}
        title="Reject Request"
      >
        <div className="space-y-4">
          <p className="text-sm text-slate-500">
            Please provide a reason for rejecting this request. This will be visible to the employee.
          </p>
          <Textarea
            id="reject-reason"
            label="Rejection Reason"
            placeholder="e.g. Sufficient stock already available in the office"
            value={rejectReason}
            onChange={(e) => {
              setRejectReason(e.target.value);
              setRejectError('');
            }}
            error={rejectError}
            required
          />
          <div className="flex gap-3 pt-1">
            <Button
              variant="danger"
              onClick={handleRejectConfirm}
              disabled={!rejectReason.trim() || actionLoading}
            >
              Confirm Rejection
            </Button>
            <Button variant="secondary" onClick={() => setRejectOpen(false)}>
              Cancel
            </Button>
          </div>
        </div>
      </Modal>
    </DashboardLayout>
  );
}
