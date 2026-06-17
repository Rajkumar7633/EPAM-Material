'use client';

import { createContext, useContext, useState, useEffect, useCallback, type ReactNode } from 'react';
import type { InventoryItem } from '../lib/types';
import { useUser } from './UserContext';
import * as api from '../lib/api';

interface InventoryContextType {
  inventory: InventoryItem[];
  refreshInventory: () => Promise<void>;
  addItem: (itemName: string, quantity: number) => Promise<void>;
  updateStock: (itemName: string, quantity: number) => Promise<void>;
  loading: boolean;
}

const InventoryContext = createContext<InventoryContextType | null>(null);

function toInventoryItem(item: api.InventoryItemAPI): InventoryItem {
  return {
    id: String(item.id),
    name: item.itemName,
    category: 'General',
    quantity: item.quantity,
    unit: 'pcs',
    lastUpdated: new Date().toISOString().split('T')[0],
  };
}

export function InventoryProvider({ children }: { children: ReactNode }) {
  const { currentUser } = useUser();
  const [inventory, setInventory] = useState<InventoryItem[]>([]);
  const [loading, setLoading] = useState(false);

  const refreshInventory = useCallback(async () => {
    if (!currentUser || !currentUser.token) return;
    // /api/inventory/all requires ADMIN role
    if (currentUser.role !== 'admin') {
      setInventory([]);
      return;
    }
    setLoading(true);
    try {
      const data = await api.getAllInventory();
      setInventory(data.map(toInventoryItem));
    } catch (err) {
      console.error('Failed to fetch inventory:', err);
      setInventory([]);
    } finally {
      setLoading(false);
    }
  }, [currentUser]);

  const addItem = async (itemName: string, quantity: number) => {
    await api.addInventoryItem(itemName, quantity);
    await refreshInventory();
  };

  const updateStock = async (itemName: string, quantity: number) => {
    await api.updateStock(itemName, quantity);
    await refreshInventory();
  };

  useEffect(() => {
    refreshInventory();
  }, [refreshInventory]);

  return (
    <InventoryContext.Provider value={{ inventory, refreshInventory, addItem, updateStock, loading }}>
      {children}
    </InventoryContext.Provider>
  );
}

export function useInventory(): InventoryContextType {
  const ctx = useContext(InventoryContext);
  if (!ctx) throw new Error('useInventory must be used inside <InventoryProvider>');
  return ctx;
}
