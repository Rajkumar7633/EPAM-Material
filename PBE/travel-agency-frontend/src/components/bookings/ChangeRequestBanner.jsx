export default function ChangeRequestBanner({ pendingChangeRequest, onApprove, onReject, processing }) {
  const pending = pendingChangeRequest;
  if (!pending || pending.status !== 'PENDING') return null;

  return (
    <div className="mt-4 p-4 rounded-xl border border-amber-200 bg-amber-50">
      <p className="text-sm font-bold text-amber-900 mb-2">Change request from your travel agent</p>
      <ul className="text-xs text-amber-900 space-y-1 mb-3">
        {pending.date && (
          <li>
            <span className="font-semibold">Start date / duration:</span> {pending.date}
          </li>
        )}
        {pending.duration && (
          <li>
            <span className="font-semibold">Days in tour:</span> {pending.duration}
          </li>
        )}
        {pending.mealPlan && (
          <li>
            <span className="font-semibold">Meal plan:</span> {pending.mealPlan}
          </li>
        )}
        {pending.guests && (
          <li>
            <span className="font-semibold">Guests:</span> {pending.guests}
          </li>
        )}
      </ul>
      <div className="flex gap-2 justify-end">
        <button
          type="button"
          disabled={processing}
          onClick={onReject}
          className="px-4 py-1.5 border-2 border-amber-700 text-amber-900 rounded-lg text-xs font-bold hover:bg-amber-100 disabled:opacity-50"
        >
          Reject
        </button>
        <button
          type="button"
          disabled={processing}
          onClick={onApprove}
          className="px-4 py-1.5 bg-[#015878] text-white rounded-lg text-xs font-bold hover:bg-[#013d5c] disabled:opacity-50"
        >
          {processing ? 'Processing...' : 'Approve changes'}
        </button>
      </div>
    </div>
  );
}
