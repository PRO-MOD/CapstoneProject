import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, FormControl } from '@angular/forms';
import { first } from 'rxjs/operators';
import { InvoiceService, ClientInvoice } from '../../../services/invoice.service';
import { ClientService, Client } from '../../../services/client.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-view-invoices',
  templateUrl: './view-invoices.component.html',
  styleUrls: ['./view-invoices.component.css']
})
export class ViewInvoicesComponent implements OnInit {
  invoiceForm!: FormGroup;
  clients: Client[] = [];
  invoices: ClientInvoice[] = [];

  isLoadingClients = true;
  isLoadingInvoices = true;
  isSubmitting = false;
  message = '';
  messageType = '';

  
  minDate: string;

  constructor(
    private fb: FormBuilder,
    private invoiceService: InvoiceService,
    private clientService: ClientService
  ) {
   
    this.minDate = new Date().toISOString().split('T')[0];
  }

  ngOnInit(): void {
    this.initForm();
    this.loadClients();
    this.loadInvoices();
  }

 
  private initForm(): void {
    this.invoiceForm = this.fb.group({
      clientId: ['', Validators.required],
      projectName: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50)]],
      description: ['', Validators.maxLength(300)],
      amount: [null, [Validators.required, Validators.min(0.01)]],
      
      dueDate: ['', [Validators.required, this.futureDateValidator]],
      documentUrl: ['']
    });
  }

 
  private futureDateValidator(control: FormControl): { [s: string]: boolean } | null {
    if (control.value) {
      const selectedDate = new Date(control.value);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      if (selectedDate < today) {
        return { 'pastDate': true };
      }
    }
    return null;
  }

  
  loadClients(): void {
    this.isLoadingClients = true;
    this.clientService.getAllClients().pipe(first()).subscribe({
      next: (data) => {
        this.clients = data || [];
        this.isLoadingClients = false;
      },
      error: (error: HttpErrorResponse) => {
        this.isLoadingClients = false;
        console.error('Client load error:', error);
        this.showMessage(
          error.error?.message || 'Unable to load client list. Please check your connection.',
          'danger'
        );
      }
    });
  }

  
  loadInvoices(): void {
    this.isLoadingInvoices = true;
    this.invoiceService.getAllInvoicesForOrg().pipe(first()).subscribe({
      next: (data) => {
        this.invoices = (data || []).sort((a, b) => (b.invoiceId ?? 0) - (a.invoiceId ?? 0));
        this.isLoadingInvoices = false;
      },
      error: (error: HttpErrorResponse) => {
        this.isLoadingInvoices = false;
        console.error('Invoice load error:', error);
        this.showMessage(
          error.error?.message || 'Failed to load invoices. Please try again later.',
          'danger'
        );
      }
    });
  }

 
  onSubmit(): void {
    if (this.invoiceForm.invalid) {
      this.invoiceForm.markAllAsTouched();
      this.showMessage('Please fix the highlighted errors before submitting.', 'warning');
      return;
    }

    this.isSubmitting = true;
    this.invoiceService.createInvoice(this.invoiceForm.value).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Invoice created and sent to client successfully!', 'success');
        this.invoiceForm.reset();
        this.loadInvoices();
        this.isSubmitting = false;
      },
      error: (error: HttpErrorResponse) => {
        console.error('Invoice creation error:', error);
        const errMsg = this.getServerErrorMessage(error);
        this.showMessage(errMsg, 'danger');
        this.isSubmitting = false;
      }
    });
  }

 
  getStatusClass(status: string | undefined): string {
    if (!status) return 'badge bg-secondary';
    switch (status.toUpperCase()) {
      case 'PAID': return 'badge bg-success';
      case 'PENDING': return 'badge bg-warning text-dark';
      case 'REJECTED':
      case 'OVERDUE': return 'badge bg-danger';
      default: return 'badge bg-secondary';
    }
  }

  
  private getServerErrorMessage(error: HttpErrorResponse): string {
    if (error.error instanceof ErrorEvent) {
      return 'Network or client error occurred. Please try again.';
    }
    switch (error.status) {
      case 400: return error.error?.message || 'Invalid input. Please check your data.';
      case 401: return 'You are not authorized to perform this action.';
      case 404: return 'Requested resource not found.';
      case 500: return 'Internal server error. Please try again later.';
      default: return 'Unexpected error occurred. Please try again.';
    }
  }


  private showMessage(msg: string, type: 'success' | 'danger' | 'warning'): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => this.message = '', 5000);
  }
}
