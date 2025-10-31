import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { VendorService, Vendor } from '../../../services/vendor.service';
import { first } from 'rxjs/operators';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-manage-vendors',
  templateUrl: './manage-vendors.component.html',
  styleUrls: ['./manage-vendors.component.css']
})
export class ManageVendorsComponent implements OnInit {
  vendorForm!: FormGroup;
  vendors: Vendor[] = [];
  isLoading = true;
  isSubmitting = false;
  message = '';
  messageType: 'success' | 'danger' | 'warning' | '' = '';

  constructor(
    private fb: FormBuilder,
    private vendorService: VendorService
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.loadVendors();
  }

  
  private initForm(): void {
    this.vendorForm = this.fb.group({
      vendorName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [
        Validators.required,
        Validators.pattern(/^\+91[6-9]\d{9}$/)
      ]],
      address: [''],
      bankAccountNumber: ['', [
        Validators.required,
        Validators.pattern('^[0-9]{10}$')
      ]],
      ifsc: ['', [
        Validators.required,
        Validators.pattern('^[A-Z]{4}0[A-Z0-9]{6}$')
      ]],
      password: ['', [
        Validators.required,
        Validators.minLength(6)
      ]]
    });
  }

  
  get f() {
    return this.vendorForm.controls;
  }

 
  isInvalid(controlName: string): boolean {
    const control = this.vendorForm.get(controlName);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }

 
  loadVendors(): void {
    this.isLoading = true;
    this.vendorService.getAllVendors().pipe(first()).subscribe({
      next: (data) => {
        this.vendors = data || [];
        this.isLoading = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading vendors:', err);
        this.showMessage(this.getServerErrorMessage(err, 'Failed to load vendors.'), 'danger');
        this.isLoading = false;
      }
    });
  }

  
  onSubmit(): void {
    if (this.vendorForm.invalid) {
    
      this.vendorForm.markAllAsTouched();
      this.showMessage('Please fix validation errors before submitting.', 'warning');
      return;
    }

    this.isSubmitting = true;
    this.vendorService.registerVendor(this.vendorForm.value).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Vendor registered successfully! Login credentials have been sent.', 'success');
        this.vendorForm.reset();
        this.loadVendors();
        this.isSubmitting = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error registering vendor:', err);
        this.showMessage(this.getServerErrorMessage(err, 'Failed to register vendor.'), 'danger');
        this.isSubmitting = false;
      }
    });
  }

  
  deleteVendor(vendorId: number): void {
    if (!vendorId || isNaN(vendorId)) {
      this.showMessage('Invalid vendor ID.', 'danger');
      return;
    }

    if (!confirm('Are you sure you want to delete this vendor? This action cannot be undone.')) return;

    this.isSubmitting = true;
    this.vendorService.deleteVendor(vendorId).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Vendor deleted successfully.', 'success');
        this.loadVendors();
        this.isSubmitting = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error deleting vendor:', err);
        this.showMessage(this.getServerErrorMessage(err, 'Failed to delete vendor.'), 'danger');
        this.isSubmitting = false;
      }
    });
  }

  
  private getServerErrorMessage(error: HttpErrorResponse, defaultMsg: string): string {
    if (error.error instanceof ErrorEvent) {
      return 'Network error: Please check your internet connection.';
    }
    switch (error.status) {
      case 400: return error.error?.message || 'Invalid request parameters.';
      case 401: return 'Unauthorized. Please login again.';
      case 403: return 'You do not have permission to perform this action.';
      case 404: return 'Requested resource not found.';
      case 409: return error.error?.message || 'Conflict occurred. Please try again.';
      case 500: return 'Internal server error. Please try later.';
      default: return error.error?.message || defaultMsg;
    }
  }

  
  private showMessage(msg: string, type: 'success' | 'danger' | 'warning'): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => {
      this.message = '';
      this.messageType = '';
    }, 5000);
  }
}
