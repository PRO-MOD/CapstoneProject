import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ClientService, Client } from '../../../services/client.service';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-manage-clients',
  templateUrl: './manage-clients.component.html',
  styleUrls: ['./manage-clients.component.css']
})
export class ManageClientsComponent implements OnInit {
  clientForm!: FormGroup;
  clients: Client[] = [];
  isLoading = true;
  isSubmitting = false;
  message = '';
  messageType = '';

  constructor(
    private fb: FormBuilder,
    private clientService: ClientService
  ) {}

  ngOnInit(): void {
    this.clientForm = this.fb.group({
      clientName: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50)]],
      contactPerson: ['', [Validators.required, Validators.pattern(/^[a-zA-Z\s]+$/)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\+91[6-9]\d{9}$/)]], 
      address: ['', [Validators.required, Validators.minLength(5)]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });

    this.loadClients();
  }

  
  loadClients(): void {
    this.isLoading = true;
    this.clientService.getAllClients().pipe(first()).subscribe({
      next: data => {
        this.clients = data;
        this.isLoading = false;
      },
      error: err => {
        console.error('Client load error:', err);
        this.showMessage('Failed to load clients. Please try again later.', 'danger');
        this.isLoading = false;
      }
    });
  }

 
  onSubmit(): void {
    if (this.clientForm.invalid) {
      this.clientForm.markAllAsTouched();
      this.showMessage('Please fill all required fields correctly before submitting.', 'danger');
      return;
    }

    this.isSubmitting = true;

    this.clientService.registerClient(this.clientForm.value)
      .pipe(first())
      .subscribe({
        next: () => {
          this.showMessage('Client registered successfully! Login credentials have been sent.', 'success');
          this.clientForm.reset();
          this.loadClients();
          this.isSubmitting = false;
        },
        error: (err) => {
          console.error('Client registration error:', err);
          const errorMsg = err.error?.message || 'Registration failed due to a server error.';
          this.showMessage(errorMsg, 'danger');
          this.isSubmitting = false;
        }
      });
  }

 
  deleteClient(clientId: number): void {
    if (!clientId || isNaN(clientId)) {
      this.showMessage('Invalid client ID. Please refresh the page.', 'danger');
      return;
    }

    if (confirm('Are you sure you want to delete this client? This action cannot be undone.')) {
      this.clientService.deleteClient(clientId)
        .pipe(first())
        .subscribe({
          next: () => {
            this.showMessage('Client deleted successfully.', 'success');
            this.loadClients();
          },
          error: (err) => {
            console.error('Delete error:', err);
            this.showMessage(err.error?.message || 'Failed to delete client. Please try again.', 'danger');
          }
        });
    }
  }

 
  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => (this.message = ''), 6000);
  }

  
  get f() {
    return this.clientForm.controls;
  }
}
