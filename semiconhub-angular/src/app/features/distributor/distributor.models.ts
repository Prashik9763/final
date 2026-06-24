export interface DistributorInventoryItem {
  id: string;
  chipId: string;
  chipName: string;
  distributorCompanyName: string;
  warehouseLocation: string;
  stock: number;
  price: number;
  status: 'Available' | 'Limited' | 'Out of Stock';
  imageUrl?: string;
}

export interface DistributorChipOption {
  chipId: string;
  chipName: string;
  manufacturerCompanyName?: string;
}

export interface DistributorShipment {
  id: string;
  orderId?: string;
  orderNumber?: string;
  trackingNumber: string;
  logisticsPartner: string;
  status: 'In Transit' | 'Delivered' | 'Processing';
  shippedAt?: string;
  deliveredAt?: string;
}

export interface DistributorOrder {
  id: string;
  orderNumber: string;
  buyerCompanyName: string;
  distributorCompanyName: string;
  chipName: string;
  chipType: string;
  quantity: number;
  unitPrice: number;
  totalAmount: number;
  currentStatus: 'ORDER_RECEIVED' | 'PROCESSING' | 'PACKED' | 'DISPATCHED' | 'OUT_FOR_DELIVERY' | 'DELIVERED' | 'CANCELLED';
  trackingNumber?: string;
  logisticsPartner?: string;
  trackingUrl?: string;
  shippingNotes?: string;
  orderDate: string;
  lastUpdatedAt?: string;
  deliveredAt?: string;
  latestTrackingStatus?: string;
  latestTrackingLocation?: string;
  latestTrackingNotes?: string;
  latestTrackingAt?: string;
}

export interface DistributorNotification {
  id: string;
  title: string;
  description: string;
  type: string;
  isRead: boolean;
  time: string;
}

export interface DistributorSettingsProfile {
  organizationName: string;
  registrationId: string;
  businessEmail: string;
  region: string;
}

export interface DistributorAnalyticsReport {
  analyticsId: string;
  companyId: string;
  companyName: string;
  reportType: string;
  metricValue: string;
  generatedAt: string;
}
