import { Component, OnInit } from '@angular/core';
import { VendorService } from '../../../services/vendor.service';
import { VendorPayment } from '../../../models/vendor.model';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-view-payments',
  templateUrl: './view-payments.component.html',
  styleUrls: ['./view-payments.component.css']
})
export class ViewPaymentsComponent implements OnInit {
  payments: VendorPayment[] = [];
  isLoading = true;
  message = '';

  constructor(private vendorService: VendorService) { }

  ngOnInit(): void {
    this.loadPayments();
  }

  loadPayments(): void {
    this.isLoading = true;
    this.vendorService.getPaymentsForVendor().pipe(first()).subscribe({
      next: (data) => {
        this.payments = data.sort((a, b) => b.vendorPaymentId - a.vendorPaymentId);
        this.isLoading = false;
      },
      error: (err) => {
        this.message = err.error?.message || 'Failed to load payment history.';
        this.isLoading = false;
      }
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'PAID':
      case 'BANK_APPROVED':
        return 'badge bg-success';
      case 'PENDING':
      case 'ORG_APPROVED':
        return 'badge bg-warning text-dark';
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
}