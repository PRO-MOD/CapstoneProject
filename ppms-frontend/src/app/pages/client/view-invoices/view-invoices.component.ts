import { Component, OnInit } from '@angular/core';
import { InvoiceService, ClientInvoice } from '../../../services/invoice.service';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-view-invoices',
  templateUrl: './view-invoices.component.html',
  styleUrls: ['./view-invoices.component.css']
})
export class ViewInvoicesComponent implements OnInit {
  invoices: ClientInvoice[] = [];
  isLoading = true;
  message = '';
  messageType = '';

  constructor(private invoiceService: InvoiceService) { }

  ngOnInit(): void {
    this.loadInvoices();
  }

  loadInvoices(): void {
    this.isLoading = true;
   
    this.invoiceService.getInvoicesForCurrentClient().pipe(first()).subscribe({
      next: (data) => {
        if (data.length === 0) {
            this.message = 'You have no invoices at this time.';
        }
        this.invoices = data.sort((a, b) => (b.invoiceId ?? 0) - (a.invoiceId ?? 0));
        this.isLoading = false;
      },
      error: (err) => {
        
        this.message = err.error?.message || 'Failed to load your invoices.';
        this.isLoading = false;
      }
    });
  }

  approveInvoice(invoiceId: number | undefined): void {
    if (!invoiceId) return;
    
    
    if (confirm('This simulates a successful payment. Do you want to approve and pay this invoice?')) {
      
      this.invoiceService.approveInvoice(invoiceId).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Invoice marked as paid successfully!', 'success');
          this.loadInvoices(); 
        },
        error: (err) => this.showMessage(err.error?.message || 'Failed to process payment approval.', 'danger')
      });
    }
  }

  rejectInvoice(invoiceId: number | undefined): void {
    if (!invoiceId) return;

    const reason = prompt('Please provide a reason for rejecting this invoice:');
    if (reason && reason.trim()) {
    
      this.invoiceService.rejectInvoice(invoiceId, reason).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Invoice has been rejected.', 'success');
          this.loadInvoices(); 
        },
        error: (err) => this.showMessage(err.error?.message || 'Failed to reject the invoice.', 'danger')
      });
    } else if (reason !== null) { 
        alert('A reason is required to reject an invoice.');
    }
  }

  getStatusClass(status: string | undefined): string {
    if (!status) return 'badge bg-secondary';
    switch (status.toUpperCase()) {
      case 'PAID': return 'badge bg-success';
      case 'PENDING': return 'badge bg-warning text-dark';
      case 'REJECTED': return 'badge bg-danger';
      case 'OVERDUE': return 'badge bg-danger';
      default: return 'badge bg-secondary';
    }
  }
  
  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => this.message = '', 5000);
  }
}