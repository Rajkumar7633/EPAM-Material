'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import DashboardLayout from '../../components/DashboardLayout';
import Button from '../../components/ui/Button';
import Textarea from '../../components/ui/Textarea';
import ItemRow, { type ItemRowValue } from '../../components/ItemRow';
import { useRequests } from '../../context/RequestsContext';

interface RowError {
  itemName?: string;
  quantity?: string;
}

const emptyRow = (): ItemRowValue => ({ itemName: '', quantity: '' });

export default function NewRequestPage() {
  const { addRequest } = useRequests();
  const router = useRouter();

  const [rows, setRows] = useState<ItemRowValue[]>([emptyRow()]);
  const [remarks, setRemarks] = useState('');
  const [errors, setErrors] = useState<RowError[]>([{}]);
  const [success, setSuccess] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState('');

  const updateRow = (index: number, field: keyof ItemRowValue, val: string) => {
    setRows((prev) => prev.map((r, i) => (i === index ? { ...r, [field]: val } : r)));
    setErrors((prev) =>
      prev.map((e, i) => (i === index ? { ...e, [field]: undefined } : e))
    );
  };

  const addRow = () => {
    setRows((prev) => [...prev, emptyRow()]);
    setErrors((prev) => [...prev, {}]);
  };

  const removeRow = (index: number) => {
    setRows((prev) => prev.filter((_, i) => i !== index));
    setErrors((prev) => prev.filter((_, i) => i !== index));
  };

  const validate = (): boolean => {
    const newErrors: RowError[] = rows.map((row) => {
      const e: RowError = {};
      if (!row.itemName.trim()) e.itemName = 'Item name is required';
      const qty = Number(row.quantity);
      if (!row.quantity || isNaN(qty) || qty < 1) e.quantity = 'Must be ≥ 1';
      return e;
    });
    setErrors(newErrors);
    return newErrors.every((e) => !e.itemName && !e.quantity);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validate()) return;

    setSubmitting(true);
    setSubmitError('');
    try {
      await addRequest(
        rows.map((r) => ({ itemName: r.itemName.trim(), quantity: Number(r.quantity) })),
        remarks.trim()
      );
      setSuccess(true);
      setTimeout(() => router.push('/requests'), 2000);
    } catch (err: unknown) {
      setSubmitError(err instanceof Error ? err.message : 'Failed to submit request');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <DashboardLayout>
      <div className="max-w-2xl">
        {/* Page header */}
        <div className="mb-6">
          <h2 className="text-xl font-bold text-slate-900">New Supply Request</h2>
          <p className="text-sm text-slate-500 mt-1">Fill in the items you need and submit for approval.</p>
        </div>

        {success && (
          <div className="mb-5 flex items-center gap-3 p-4 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800">
            <svg className="w-5 h-5 text-emerald-500 shrink-0" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd"/>
            </svg>
            <p className="text-sm font-medium">Request submitted successfully! Redirecting…</p>
          </div>
        )}

        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100">
            <h3 className="text-sm font-semibold text-slate-900">Request Details</h3>
          </div>
          <div className="px-6 py-5">
            <form onSubmit={handleSubmit} className="space-y-6">
              {/* Items section */}
              <div>
                <div className="flex items-center justify-between mb-3">
                  <p className="text-sm font-semibold text-slate-700">
                    Items
                    <span className="ml-2 text-xs font-normal text-slate-400">({rows.length} item{rows.length !== 1 ? 's' : ''})</span>
                  </p>
                </div>
                <div className="space-y-3">
                  {rows.map((row, i) => (
                    <ItemRow
                      key={i}
                      index={i}
                      value={row}
                      onChange={updateRow}
                      onRemove={removeRow}
                      canRemove={rows.length > 1}
                      errors={errors[i]}
                    />
                  ))}
                </div>
                <button
                  type="button"
                  onClick={addRow}
                  className="mt-4 flex items-center gap-2 text-sm font-medium text-indigo-600 hover:text-indigo-700 transition-colors"
                >
                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4"/>
                  </svg>
                  Add another item
                </button>
              </div>

              {/* Divider */}
              <div className="border-t border-slate-100" />

              {/* Remarks */}
              <Textarea
                id="remarks"
                label="Remarks (optional)"
                placeholder="Any additional notes or context for this request…"
                value={remarks}
                onChange={(e) => setRemarks(e.target.value)}
              />

              {submitError && (
                <div className="flex items-center gap-2 p-3.5 bg-rose-50 border border-rose-200 rounded-lg">
                  <svg className="w-4 h-4 text-rose-500 shrink-0" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
                    <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd"/>
                  </svg>
                  <p className="text-sm text-rose-700">{submitError}</p>
                </div>
              )}

              <div className="flex gap-3 pt-1">
                <Button type="submit" disabled={success || submitting}>
                  {submitting ? (
                    <span className="flex items-center gap-2">
                      <svg className="w-4 h-4 animate-spin" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                        <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"/>
                        <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                      </svg>
                      Submitting…
                    </span>
                  ) : 'Submit Request'}
                </Button>
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => router.back()}
                  disabled={success}
                >
                  Cancel
                </Button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
}
