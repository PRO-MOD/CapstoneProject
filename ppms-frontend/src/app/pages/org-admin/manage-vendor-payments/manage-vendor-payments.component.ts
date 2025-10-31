import { Component, OnInit } from '@angular/core';
import { VendorService } from '../../../services/vendor.service';
import { VendorPayment } from '../../../models/vendor.model';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-manage-vendor-payments',
  templateUrl: './manage-vendor-payments.component.html',
  styleUrls: ['./manage-vendor-payments.component.css']
})
export class ManageVendorPaymentsComponent implements OnInit {
  payments: VendorPayment[] = [];
  isLoading = true;
  message = '';
  messageType = '';

  constructor(private vendorService: VendorService) { }

  ngOnInit(): void {
    this.loadPayments();
  }

  loadPayments(): void {
    this.isLoading = true;
    this.vendorService.getAllVendorPaymentsForOrg().pipe(first()).subscribe({
      next: data => {
        this.payments = data.sort((a, b) => b.vendorPaymentId - a.vendorPaymentId);
        this.isLoading = false;
      },
      error: () => {
        this.showMessage('Failed to load vendor payment requests.', 'danger');
        this.isLoading = false;
      }
    });
  }

  approve(paymentId: number): void {
    this.vendorService.orgApprovePayment(paymentId).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Payment request approved and forwarded to the bank.', 'success');
        const payment = this.payments.find(p => p.vendorPaymentId === paymentId);
        if (payment) payment.status = 'ORG_APPROVED';
      },
      error: (err) => this.showMessage(err.error?.message || 'Failed to approve payment.', 'danger')
    });
  }

  reject(paymentId: number): void {
    const reason = prompt('Please provide a reason for rejecting this payment request:');
    if (reason && reason.trim()) {
      this.vendorService.orgRejectPayment(paymentId, reason).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Payment request has been rejected.', 'success');
          const payment = this.payments.find(p => p.vendorPaymentId === paymentId);
          if (payment) payment.status = 'ORG_REJECTED';
        },
        error: (err) => this.showMessage(err.error?.message || 'Failed to reject payment.', 'danger')
      });
    } else if (reason !== null) {
      alert('A reason is required to reject a payment request.');
    }
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'PAID':
      case 'BANK_APPROVED':
        return 'badge bg-success';
      case 'PENDING':
        return 'badge bg-primary';
      case 'ORG_APPROVED':
        return 'badge bg-info text-dark';
      case 'BANK_REJECTED':
      case 'ORG_REJECTED':
        return 'badge bg-danger';
      default:
        return 'badge bg-secondary';
    }
  }
  
  getStatusText(status: string): string {
    return status.replace(/_/g, ' ');
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => this.message = '', 6000);
  }
}