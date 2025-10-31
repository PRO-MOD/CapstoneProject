export interface VendorPayment {
  vendorPaymentId: number;
  vendorId: number;
  orgId: number;
  amount: number;
  dueDate: string; // YYYY-MM-DD
  paymentDate?: string;
  serviceDescription: string;
  status: string; // PENDING, ORG_APPROVED, BANK_APPROVED, etc.
  invoiceUrl: string;
  rejectionReason?: string;
}