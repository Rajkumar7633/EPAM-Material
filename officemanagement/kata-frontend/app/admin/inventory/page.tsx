'use client';

import { useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import Table from '../../components/ui/Table';
import Badge from '../../components/ui/Badge';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import Modal from '../../components/ui/Modal';
import EmptyState from '../../components/EmptyState';
import { useInventory } from '../../context/InventoryContext';

const LOW_STOCK = 5;

export default function AdminInventoryPage() {
  const { inventory, addItem, updateStock, refreshInventory, loading } = useInventory();

  const [addOpen, setAddOpen] = useState(false);
  const [newName, setNewName] = useState('');
  const [newQty, setNewQty] = useState('');
  const [addError, setAddError] = useState('');
  const [addLoading, setAddLoading] = useState(false);

  const [updateOpen, setUpdateOpen] = useState(false);
  const [updateName, setUpdateName] = useState('');
  const [updateQty, setUpdateQty] = useState('');
  const [updateError, setUpdateError] = useState('');
  const [updateLoading, setUpdateLoading] = useState(false);

  const [successMsg, setSuccessMsg] = useState('');

  const showSuccess = (msg: string) => {
    setSuccessMsg(msg);
    setTimeout(() => setSuccessMsg(''), 3000);
  };

  const handleAddItem = async () => {
    setAddError('');
    if (!newName.trim()) { setAddError('Item name is required'); return; }
    const qty = Number(newQty);
    if (!newQty || isNaN(qty) || qty < 1) { setAddError('Quantity must be ≥ 1'); return; }
    setAddLoading(true);
    try {
      await addItem(newName.trim(), qty);
      setAddOpen(false);
      setNewName('');
      setNewQty('');
      showSuccess(`"${newName.trim()}" added to inventory.`);
    } catch (err: unknown) {
      setAddError(err instanceof Error ? err.message : 'Failed to add item');
    } finally {
      setAddLoading(false);
    }
  };

  const handleUpdateStock = async () => {
    setUpdateError('');
    const qty = Number(updateQty);
    if (!updateQty || isNaN(qty) || qty < 0) { setUpdateError('Quantity must be ≥ 0'); return; }
    setUpdateLoading(true);
    try {
      await updateStock(updateName, qty);
      setUpdateOpen(false);
      showSuccess(`"${updateName}" stock updated to ${qty}.`);
    } catch (err: unknown) {
      setUpdateError(err instanceof Error ? err.message : 'Failed to update stock');
    } finally {
      setUpdateLoading(false);
    }
  };

  const openUpdate = (itemName: string, currentQty: number) => {
    setUpdateName(itemName);
    setUpdateQty(String(currentQty));
    setUpdateError('');
    setUpdateOpen(true);
  };

  const lowStockCount = inventory.filter((i) => i.quantity <= LOW_STOCK).length;

  return (
    <DashboardLayout>
      <div className="space-y-5">
        {/* Header */}
        <div className="flex items-center justify-between gap-4">
          <div>
            <h2 className="text-xl font-bold text-slate-900">Inventory</h2>
            <p className="text-sm text-slate-500 mt-0.5">
              {inventory.length} item{inventory.length !== 1 ? 's' : ''} total
              {lowStockCount > 0 && (
                <span className="ml-2 text-rose-600 font-medium">
                  · {lowStockCount} low stock
                </span>
              )}
            </p>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <Button
              variant="secondary"
              onClick={refreshInventory}
              disabled={loading}
            >
              {loading ? 'Refreshing…' : 'Refresh'}
            </Button>
            <Button
              onClick={() => {
                setNewName('');
                setNewQty('');
                setAddError('');
                setAddOpen(true);
              }}
            >
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4"/>
              </svg>
              Add Item
            </Button>
          </div>
        </div>

        {/* Low stock legend */}
        <div className="flex items-center gap-2 text-xs text-slate-500">
          <span className="inline-block w-3 h-3 bg-rose-100 rounded border border-rose-200" />
          <span>Rows highlighted in red have low stock (≤ {LOW_STOCK} units)</span>
        </div>

        {successMsg && (
          <div className="flex items-center gap-3 p-4 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800">
            <svg className="w-5 h-5 text-emerald-500 shrink-0" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd"/>
            </svg>
            <p className="text-sm font-medium">{successMsg}</p>
          </div>
        )}

        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-6 py-5">
            {inventory.length === 0 ? (
              <EmptyState type="no-inventory" />
            ) : (
              <Table headers={['Item Name', 'Quantity', 'Stock Status', 'Actions']}>
                {inventory.map((item) => {
                  const isLow = item.quantity <= LOW_STOCK;
                  return (
                    <tr key={item.id} className={isLow ? 'bg-rose-50' : 'hover:bg-slate-50 transition-colors'}>
                      <td className="px-6 py-3.5 text-sm font-medium text-slate-900">{item.name}</td>
                      <td className={`px-6 py-3.5 text-sm font-bold ${isLow ? 'text-rose-700' : 'text-slate-900'}`}>
                        {item.quantity}
                      </td>
                      <td className="px-6 py-3.5">
                        {isLow ? (
                          <Badge variant="red">Low Stock</Badge>
                        ) : (
                          <Badge variant="green">In Stock</Badge>
                        )}
                      </td>
                      <td className="px-6 py-3.5">
                        <button
                          type="button"
                          onClick={() => openUpdate(item.name, item.quantity)}
                          className="inline-flex items-center gap-1.5 text-sm font-medium text-indigo-600 hover:text-indigo-700 transition-colors"
                        >
                          <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                          </svg>
                          Update Stock
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </Table>
            )}
          </div>
        </div>
      </div>

      {/* Add Item Modal */}
      <Modal isOpen={addOpen} onClose={() => setAddOpen(false)} title="Add New Inventory Item">
        <div className="space-y-4">
          <Input
            id="add-item-name"
            label="Item Name"
            placeholder="e.g. Whiteboard Markers"
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            required
          />
          <Input
            id="add-item-qty"
            label="Initial Quantity"
            type="number"
            min={1}
            placeholder="e.g. 50"
            value={newQty}
            onChange={(e) => setNewQty(e.target.value)}
            required
          />
          {addError && (
            <p className="text-xs text-rose-600 flex items-center gap-1">
              <svg className="w-3 h-3 shrink-0" viewBox="0 0 12 12" fill="currentColor" aria-hidden="true">
                <path fillRule="evenodd" d="M6 1a5 5 0 100 10A5 5 0 006 1zm-.75 2.75a.75.75 0 011.5 0v3a.75.75 0 01-1.5 0v-3zm.75 6a.75.75 0 100-1.5.75.75 0 000 1.5z" clipRule="evenodd"/>
              </svg>
              {addError}
            </p>
          )}
          <div className="flex gap-3 pt-1">
            <Button onClick={handleAddItem} disabled={addLoading}>
              {addLoading ? 'Adding…' : 'Add Item'}
            </Button>
            <Button variant="secondary" onClick={() => setAddOpen(false)}>Cancel</Button>
          </div>
        </div>
      </Modal>

      {/* Update Stock Modal */}
      <Modal isOpen={updateOpen} onClose={() => setUpdateOpen(false)} title={`Update Stock: ${updateName}`}>
        <div className="space-y-4">
          <Input
            id="update-qty"
            label="New Quantity"
            type="number"
            min={0}
            value={updateQty}
            onChange={(e) => setUpdateQty(e.target.value)}
            required
          />
          {updateError && (
            <p className="text-xs text-rose-600">{updateError}</p>
          )}
          <div className="flex gap-3 pt-1">
            <Button onClick={handleUpdateStock} disabled={updateLoading}>
              {updateLoading ? 'Updating…' : 'Update Stock'}
            </Button>
            <Button variant="secondary" onClick={() => setUpdateOpen(false)}>Cancel</Button>
          </div>
        </div>
      </Modal>
    </DashboardLayout>
  );
}
