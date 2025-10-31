import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { first } from 'rxjs/operators';
import { OrganizationService } from '../../../services/organization.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-kyc-upload',
  templateUrl: './kyc-upload.component.html',
  styleUrls: ['./kyc-upload.component.css']
})
export class KycUploadComponent implements OnInit {
  kycForm!: FormGroup;
  loading = false;
  message = '';
  messageType: 'success' | 'danger' | 'info' = 'info';

  isLoadingToken = true;
  isTokenValid = false;

  private token = '';
  private selectedFile: File | null = null;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private orgService: OrganizationService
  ) {}

  ngOnInit(): void {
    this.kycForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required],
      kycFile: [null, Validators.required] 
    });

    this.route.queryParams.subscribe(params => {
      this.token = params['token'];
      if (this.token) {
        this.verifyTokenOnLoad();
      } else {
        this.showMessage('No verification token found. Please use the link from your email.', 'danger');
        this.isLoadingToken = false;
      }
    });
  }

  verifyTokenOnLoad(): void {
    this.isLoadingToken = true;
    this.orgService.verifyEmailToken(this.token).pipe(first()).subscribe({
      next: (responseMessage) => {
        this.showMessage(responseMessage, 'info');
        this.isTokenValid = true;
        this.isLoadingToken = false;
      },
      error: (err: HttpErrorResponse) => {
        this.showMessage(err.error?.message || 'Invalid or expired token. Please register again.', 'danger');
        this.isTokenValid = false;
        this.isLoadingToken = false;
      }
    });
  }

  get f() { return this.kycForm.controls; }

  
  onFileChange(event: Event): void {
    const element = event.currentTarget as HTMLInputElement;
    const fileList: FileList | null = element.files;
    if (fileList && fileList.length > 0) {
      const file = fileList[0];

    
      const allowedTypes = ['application/pdf'];
      if (!allowedTypes.includes(file.type)) {
        this.showMessage('Only PDF files are allowed.', 'danger');
        this.selectedFile = null;
        this.kycForm.get('kycFile')?.setValue(null);
        element.value = ''; 
        return;
      }

     
      if (file.size > 5 * 1024 * 1024) {
        this.showMessage('File size must be less than 5MB.', 'danger');
        this.selectedFile = null;
        this.kycForm.get('kycFile')?.setValue(null);
        element.value = '';
        return;
      }

      this.selectedFile = file;
      this.kycForm.patchValue({ kycFile: this.selectedFile });
    }
  }

  onSubmit(): void {
    this.message = '';

    
    if (this.kycForm.invalid || !this.selectedFile) {
      this.showMessage('Please fill all fields and select a valid PDF KYC file.', 'danger');
      return;
    }

   
    if (!this.token) {
      this.showMessage('Verification token is missing. Cannot proceed.', 'danger');
      return;
    }
    if (this.selectedFile.type !== 'application/pdf') {
      this.showMessage('Invalid file type selected. Please choose a PDF.', 'danger');
      return;
    }
    if (this.selectedFile.size > 5 * 1024 * 1024) {
      this.showMessage('Selected file is too large. Max allowed size is 5MB.', 'danger');
      return;
    }

    this.loading = true;

    const formData = new FormData();
    const requestDto = {
      email: this.f['email'].value,
      password: this.f['password'].value,
      token: this.token
    };

    formData.append('request', new Blob([JSON.stringify(requestDto)], { type: 'application/json' }));
    formData.append('kycFile', this.selectedFile, this.selectedFile.name);

    this.orgService.uploadKyc(formData).pipe(first()).subscribe({
      next: () => {
        this.showMessage('KYC uploaded successfully! You will be notified via email upon bank approval.', 'success');
        this.loading = false;
        this.kycForm.disable(); 
        setTimeout(() => this.router.navigate(['/login']), 5000);
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        this.showMessage(this.getErrorMessage(err), 'danger');
      }
    });
  }

  private getErrorMessage(err: HttpErrorResponse): string {
    if (err.error instanceof ErrorEvent) {
      return 'Network error: Please check your internet connection.';
    }
    switch (err.status) {
      case 400: return err.error?.message || 'Invalid input data.';
      case 401: return 'Unauthorized. Incorrect credentials.';
      case 403: return 'Forbidden action.';
      case 413: return 'Uploaded file is too large.';
      case 500: return 'Server error. Please try again later.';
      default: return err.error?.message || 'An unknown error occurred.';
    }
  }

  private showMessage(msg: string, type: 'success' | 'danger' | 'info'): void {
    this.message = msg;
    this.messageType = type;
   
    setTimeout(() => this.message = '', 5000);
  }
}
