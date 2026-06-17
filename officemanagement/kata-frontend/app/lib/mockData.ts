import type { User, SupplyRequest, InventoryItem, FullRequest } from './types';

export const mockUsers: User[] = [
  { id: '1', name: 'Alice Johnson', email: 'admin@company.com', role: 'admin', token: '' },
  { id: '2', name: 'Bob Smith', email: 'emp@company.com', role: 'employee', token: '' },
];

export const mockRequests: SupplyRequest[] = [
  {
    id: '1',
    itemName: 'A4 Paper',
    quantity: 5,
    reason: 'Monthly supply',
    status: 'PENDING',
    requestedBy: 'Bob Smith',
    requestedAt: '2026-04-15',
  },
  {
    id: '2',
    itemName: 'Blue Pens',
    quantity: 20,
    reason: 'Running low on stock',
    status: 'APPROVED',
    requestedBy: 'Bob Smith',
    requestedAt: '2026-04-10',
  },
  {
    id: '3',
    itemName: 'Stapler',
    quantity: 1,
    reason: 'Existing stapler is broken',
    status: 'REJECTED',
    requestedBy: 'Bob Smith',
    requestedAt: '2026-04-08',
  },
  {
    id: '4',
    itemName: 'Sticky Notes',
    quantity: 10,
    reason: 'Team planning board',
    status: 'PENDING',
    requestedBy: 'Bob Smith',
    requestedAt: '2026-04-18',
  },
];

export const mockInventory: InventoryItem[] = [
  { id: '1', name: 'A4 Paper', category: 'Paper', quantity: 100, unit: 'reams', lastUpdated: '2026-04-01' },
  { id: '2', name: 'Blue Pens', category: 'Stationery', quantity: 50, unit: 'pcs', lastUpdated: '2026-04-01' },
  { id: '3', name: 'Stapler', category: 'Equipment', quantity: 3, unit: 'pcs', lastUpdated: '2026-04-05' },
  { id: '4', name: 'Sticky Notes', category: 'Stationery', quantity: 30, unit: 'packs', lastUpdated: '2026-04-01' },
  { id: '5', name: 'Whiteboard Markers', category: 'Stationery', quantity: 5, unit: 'pcs', lastUpdated: '2026-04-10' },
  { id: '6', name: 'Scissors', category: 'Equipment', quantity: 2, unit: 'pcs', lastUpdated: '2026-03-28' },
];

export const mockFullRequests: FullRequest[] = [
  {
    id: 'REQ-001',
    date: '2026-04-15',
    items: [
      { itemName: 'A4 Paper', quantity: 5 },
      { itemName: 'Blue Pens', quantity: 20 },
    ],
    remarks: 'Monthly stationery top-up',
    status: 'PENDING',
    requestedBy: 'Bob Smith',
  },
  {
    id: 'REQ-002',
    date: '2026-04-10',
    items: [{ itemName: 'Stapler', quantity: 1 }],
    remarks: 'Old stapler is broken',
    status: 'APPROVED',
    requestedBy: 'Bob Smith',
    updatedAt: '2026-04-11',
  },
  {
    id: 'REQ-003',
    date: '2026-04-08',
    items: [{ itemName: 'Sticky Notes', quantity: 10 }],
    remarks: 'Team planning board',
    status: 'REJECTED',
    rejectionReason: 'Sufficient stock available — please check inventory.',
    requestedBy: 'Bob Smith',
    updatedAt: '2026-04-09',
  },
  {
    id: 'REQ-004',
    date: '2026-04-18',
    items: [
      { itemName: 'Whiteboard Markers', quantity: 6 },
      { itemName: 'A4 Paper', quantity: 3 },
    ],
    remarks: '',
    status: 'PENDING',
    requestedBy: 'Bob Smith',
  },
];
