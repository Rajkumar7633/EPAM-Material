export type UserRole = 'admin' | 'employee';

export interface User {
  id: string;
  name: string;
  email: string;
  role: UserRole;
  token: string;
}

export type RequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface SupplyRequest {
  id: string;
  itemName: string;
  quantity: number;
  reason: string;
  status: RequestStatus;
  requestedBy: string;
  requestedAt: string;
}

export interface RequestItem {
  itemName: string;
  quantity: number;
}

export interface FullRequest {
  id: string;
  date: string;
  items: RequestItem[];
  remarks: string;
  status: RequestStatus;
  rejectionReason?: string;
  requestedBy: string;
  updatedAt?: string;
}

export interface InventoryItem {
  id: string;
  name: string;
  category: string;
  quantity: number;
  unit: string;
  lastUpdated: string;
}
