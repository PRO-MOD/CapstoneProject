import { Component, OnInit } from '@angular/core';
// --- IMPORT FormControl FOR THE VALIDATOR ---
import { FormBuilder, FormGroup, Validators, FormControl } from '@angular/forms';
import { Router } from '@angular/router';
import { VendorService } from '../../../services/vendor.service';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-request-payment',
  templateUrl: './request-payment.component.html',
  styleUrls: ['./request-payment.component.css']
})
export class RequestPaymentComponent implements OnInit {
  paymentForm!: FormGroup;
  isSubmitting = false;
  message = '';
  messageType = '';

  // --- NEW PROPERTY TO HOLD TODAY'S DATE FOR THE INPUT ---
  minDate: string;

  constructor(
    private fb: FormBuilder,
    private vendorService: VendorService,
    private router: Router
  ) {
    // Set the minDate property to today's date in 'YYYY-MM-DD' format
    this.minDate = new Date().toISOString().split('T')[0];
  }

  ngOnInit(): void {
    this.paymentForm = this.fb.group({
      amount: [null, [Validators.required, Validators.min(1)]],
      // --- APPLY THE CUSTOM VALIDATOR HERE ---
      dueDate: ['', [Validators.required, this.futureDateValidator]],
      invoiceUrl: ['', Validators.required],
      serviceDescription: ['', [Validators.required, Validators.minLength(10)]]
    });
  }
  
  // --- NEW CUSTOM VALIDATOR FUNCTION ---
  private futureDateValidator(control: FormControl): { [s: string]: boolean } | null {
    if (control.value) {
      const selectedDate = new Date(control.value);
      const today = new Date();
      // Set time to 00:00:00 to compare dates only
      today.setHours(0, 0, 0, 0);

      if (selectedDate < today) {
        return { 'pastDate': true };
      }
    }
    return null;
  }
  
  get f() { return this.paymentForm.controls; }

  onSubmit(): void {
    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.vendorService.createPaymentRequest(this.paymentForm.value).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Payment request submitted successfully! You will be notified of its status.', 'success');
        setTimeout(() => this.router.navigate(['/vendor/payments']), 2000);
      },
      error: (err) => {
        this.showMessage(err.error?.message || 'Failed to submit request.', 'danger');
        this.isSubmitting = false;
      }
    });
  }

  private showMessage(msg: string, type: 'success' | 'danger'): void {
    this.message = msg;
    this.messageType = type;
  }
}