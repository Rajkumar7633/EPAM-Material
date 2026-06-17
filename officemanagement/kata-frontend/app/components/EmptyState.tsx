type EmptyStateType = 'no-data' | 'no-requests' | 'no-inventory';

interface EmptyStateProps {
  type?: EmptyStateType;
  message?: string;
}

const defaults: Record<EmptyStateType, { title: string; description: string }> = {
  'no-data': {
    title: 'Nothing here yet',
    description: 'There is no data to display at the moment.',
  },
  'no-requests': {
    title: 'No requests found',
    description: 'No supply requests have been submitted yet.',
  },
  'no-inventory': {
    title: 'Inventory is empty',
    description: 'No items have been added to the inventory.',
  },
};

export default function EmptyState({ type = 'no-data', message }: EmptyStateProps) {
  const { title, description } = defaults[type];

  return (
    <div className="flex flex-col items-center justify-center py-16 text-center">
      <div className="w-14 h-14 rounded-2xl bg-slate-100 flex items-center justify-center mb-4">
        <svg
          className="w-7 h-7 text-slate-400"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
          aria-hidden="true"
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeWidth={1.5}
            d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"
          />
        </svg>
      </div>
      <h3 className="text-sm font-semibold text-slate-900 mb-1">{title}</h3>
      <p className="text-sm text-slate-500 max-w-xs">{message ?? description}</p>
    </div>
  );
}
