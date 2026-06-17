'use client';

/**
 * AppContext — unified store for the Office Supply Management System.
 *
 * Wraps UserContext, RequestsContext, and InventoryContext into a single
 * provider and exposes everything through one hook: useAppContext().
 *
 * Usage in any page or component:
 *   const { currentUser, requests, approveRequest, getMyRequests } = useAppContext();
 */

import { createContext, useContext, type ReactNode } from 'react';
import { UserProvider, useUser } from './UserContext';
import { RequestsProvider, useRequests } from './RequestsContext';
import { InventoryProvider, useInventory } from './InventoryContext';
import type { RequestStatus, FullRequest } from '../lib/types';

// ---------------------------------------------------------------------------
// Shape
// ---------------------------------------------------------------------------

interface AppContextType {
  // --- User ---
  currentUser: ReturnType<typeof useUser>['currentUser'];
  /** Login with real credentials via backend API */
  loginUser: ReturnType<typeof useUser>['loginUser'];
  /** Log out and clear tokens */
  logout: ReturnType<typeof useUser>['logout'];

  // --- Requests ---
  requests: ReturnType<typeof useRequests>['requests'];
  /** Submit a new PENDING supply request for the current user. */
  addRequest: ReturnType<typeof useRequests>['addRequest'];
  /** Mark a request APPROVED. */
  approveRequest: ReturnType<typeof useRequests>['approveRequest'];
  /** Mark a request REJECTED with a reason. */
  rejectRequest: ReturnType<typeof useRequests>['rejectRequest'];
  /** Refresh requests from backend. */
  refreshRequests: ReturnType<typeof useRequests>['refreshRequests'];
  requestsLoading: boolean;

  // --- Inventory ---
  inventory: ReturnType<typeof useInventory>['inventory'];
  /** Refresh inventory from backend. */
  refreshInventory: ReturnType<typeof useInventory>['refreshInventory'];
  /** Add new inventory item. */
  addInventoryItem: ReturnType<typeof useInventory>['addItem'];
  /** Update stock quantity. */
  updateInventoryStock: ReturnType<typeof useInventory>['updateStock'];
  inventoryLoading: boolean;

  // --- Derived selectors ---
  /** Find a single request by its ID. */
  getRequestById: (id: string) => FullRequest | undefined;
  /** Returns only requests submitted by the current user. */
  getMyRequests: () => FullRequest[];
  /** Filter the full request list by status. */
  getRequestsByStatus: (status: RequestStatus) => FullRequest[];
  /** Shortcut: all PENDING requests. */
  getPendingRequests: () => FullRequest[];
}

// ---------------------------------------------------------------------------
// Context
// ---------------------------------------------------------------------------

const AppContext = createContext<AppContextType | null>(null);

// ---------------------------------------------------------------------------
// Inner bridge — reads from slice contexts and combines them
// ---------------------------------------------------------------------------

function AppContextBridge({ children }: { children: ReactNode }) {
  const { currentUser, loginUser, logout } = useUser();
  const { requests, addRequest, approveRequest, rejectRequest, refreshRequests, loading: requestsLoading } = useRequests();
  const { inventory, refreshInventory, addItem, updateStock, loading: inventoryLoading } = useInventory();

  const value: AppContextType = {
    // User
    currentUser,
    loginUser,
    logout,

    // Requests
    requests,
    addRequest,
    approveRequest,
    rejectRequest,
    refreshRequests,
    requestsLoading,

    // Inventory
    inventory,
    refreshInventory,
    addInventoryItem: addItem,
    updateInventoryStock: updateStock,
    inventoryLoading,

    // Derived selectors
    getRequestById: (id) => requests.find((r) => r.id === id),

    getMyRequests: () =>
      requests.filter((r) => r.requestedBy === (currentUser?.email ?? '')),

    getRequestsByStatus: (status) =>
      requests.filter((r) => r.status === status),

    getPendingRequests: () =>
      requests.filter((r) => r.status === 'PENDING'),
  };

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

// ---------------------------------------------------------------------------
// AppProvider — nest all slice providers, then bridge
// ---------------------------------------------------------------------------

/**
 * Wrap your root layout with <AppProvider> to make useAppContext() available
 * everywhere. The individual slice providers (UserProvider, InventoryProvider,
 * RequestsProvider) are nested here so you only need one import.
 */
export function AppProvider({ children }: { children: ReactNode }) {
  return (
    <UserProvider>
      <InventoryProvider>
        <RequestsProvider>
          <AppContextBridge>{children}</AppContextBridge>
        </RequestsProvider>
      </InventoryProvider>
    </UserProvider>
  );
}

// ---------------------------------------------------------------------------
// Hook
// ---------------------------------------------------------------------------

/**
 * useAppContext() — access all application state and actions in one call.
 *
 * @example
 * const { currentUser, requests, approveRequest } = useAppContext();
 */
export function useAppContext(): AppContextType {
  const ctx = useContext(AppContext);
  if (!ctx) {
    throw new Error('useAppContext must be used inside <AppProvider>');
  }
  return ctx;
}
