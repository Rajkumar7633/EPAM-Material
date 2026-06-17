'use client';

import {
  createContext,
  useContext,
  useState,
  useEffect,
  useCallback,
  type ReactNode,
} from 'react';
import type { FullRequest, RequestItem, RequestStatus } from '../lib/types';
import { useUser } from './UserContext';
import * as api from '../lib/api';

interface RequestsContextType {
  requests: FullRequest[];
  addRequest: (items: RequestItem[], remarks: string) => Promise<void>;
  approveRequest: (id: string) => Promise<void>;
  rejectRequest: (id: string, reason: string) => Promise<void>;
  refreshRequests: () => Promise<void>;
  loading: boolean;
}

const RequestsContext = createContext<RequestsContextType | null>(null);

/** Convert backend SupplyRequestAPI to frontend FullRequest */
function toFullRequest(r: api.SupplyRequestAPI): FullRequest {
  return {
    id: r.requestId,
    date: r.submittedAt ? r.submittedAt.split('T')[0] : '',
    items: [{ itemName: r.itemName, quantity: r.quantity }],
    remarks: r.remarks || '',
    status: r.status as RequestStatus,
    rejectionReason: r.rejectionReason || undefined,
    requestedBy: r.userEmail,
    updatedAt: r.resolvedAt ? r.resolvedAt.split('T')[0] : undefined,
  };
}

export function RequestsProvider({ children }: { children: ReactNode }) {
  const { currentUser } = useUser();
  const [requests, setRequests] = useState<FullRequest[]>([]);
  const [loading, setLoading] = useState(false);

  const refreshRequests = useCallback(async () => {
    if (!currentUser || !currentUser.token) return;
    setLoading(true);
    try {
      let data: api.SupplyRequestAPI[];
      if (currentUser.role === 'admin') {
        data = await api.getAllRequests();
      } else {
        data = await api.getMyRequests();
      }
      setRequests(data.map(toFullRequest));
    } catch (err) {
      console.error('Failed to fetch requests:', err);
    } finally {
      setLoading(false);
    }
  }, [currentUser]);

  useEffect(() => {
    refreshRequests();
  }, [refreshRequests]);

  const addRequest = async (items: RequestItem[], remarks: string) => {
    // Submit each item as a separate request (backend handles one item per request)
    for (const item of items) {
      await api.submitRequest(item.itemName, item.quantity, remarks);
    }
    await refreshRequests();
  };

  const approveRequest = async (id: string) => {
    await api.approveRequest(id);
    await refreshRequests();
  };

  const rejectRequest = async (id: string, reason: string) => {
    await api.rejectRequest(id, reason);
    await refreshRequests();
  };

  return (
    <RequestsContext.Provider value={{ requests, addRequest, approveRequest, rejectRequest, refreshRequests, loading }}>
      {children}
    </RequestsContext.Provider>
  );
}

export function useRequests(): RequestsContextType {
  const ctx = useContext(RequestsContext);
  if (!ctx) throw new Error('useRequests must be used inside <RequestsProvider>');
  return ctx;
}
