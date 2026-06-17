import Input from './ui/Input';

export interface ItemRowValue {
  itemName: string;
  quantity: string;
}

interface ItemRowProps {
  index: number;
  value: ItemRowValue;
  onChange: (index: number, field: keyof ItemRowValue, val: string) => void;
  onRemove: (index: number) => void;
  canRemove: boolean;
  errors?: { itemName?: string; quantity?: string };
}

export default function ItemRow({
  index,
  value,
  onChange,
  onRemove,
  canRemove,
  errors = {},
}: ItemRowProps) {
  return (
    <div className="flex gap-3 items-start">
      <div className="flex items-center justify-center w-6 h-10 shrink-0 text-xs font-semibold text-slate-400 mt-0.5">
        {index + 1}
      </div>
      <div className="flex-1">
        <Input
          id={`item-name-${index}`}
          label={index === 0 ? 'Item Name' : undefined}
          placeholder="e.g. A4 Paper"
          value={value.itemName}
          onChange={(e) => onChange(index, 'itemName', e.target.value)}
          error={errors.itemName}
        />
      </div>
      <div className="w-28">
        <Input
          id={`item-qty-${index}`}
          label={index === 0 ? 'Quantity' : undefined}
          type="number"
          min={1}
          placeholder="1"
          value={value.quantity}
          onChange={(e) => onChange(index, 'quantity', e.target.value)}
          error={errors.quantity}
        />
      </div>
      <div className={index === 0 ? 'mt-7' : 'mt-0.5'}>
        <button
          type="button"
          onClick={() => onRemove(index)}
          disabled={!canRemove}
          aria-label={`Remove item ${index + 1}`}
          className="w-9 h-9 flex items-center justify-center rounded-lg border border-slate-200 text-slate-400 hover:text-rose-500 hover:border-rose-200 hover:bg-rose-50 transition-colors disabled:opacity-30 disabled:cursor-not-allowed"
        >
          <svg className="w-4 h-4" viewBox="0 0 16 16" fill="currentColor" aria-hidden="true">
            <path d="M4.293 4.293a1 1 0 011.414 0L8 6.586l2.293-2.293a1 1 0 111.414 1.414L9.414 8l2.293 2.293a1 1 0 01-1.414 1.414L8 9.414l-2.293 2.293a1 1 0 01-1.414-1.414L6.586 8 4.293 5.707a1 1 0 010-1.414z"/>
          </svg>
        </button>
      </div>
    </div>
  );
}
