import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { first } from 'rxjs/operators';
import { AuthService } from '../../services/auth.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {
  registerForm!: FormGroup;
  loading = false;
  submitted = false;
  error = '';
  successMessage = '';
  public readonly recaptchaSiteKey = '6LdhNeYrAAAAAHn4jK2W3IS9VvQvn0CAdcIyDk4-';

  constructor(
    private formBuilder: FormBuilder,
    private router: Router,
    private authService: AuthService
  ) {
    if (this.authService.currentUserValue) {
      this.authService.navigateToDashboard();
    }
  }

  ngOnInit(): void {
    this.registerForm = this.formBuilder.group({
      name: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      contactNumber: ['', [Validators.required, Validators.pattern('^\\+91[6-9]\\d{9}$')]],
      recaptcha: ['', Validators.required]
    });
  }

  get f() { return this.registerForm.controls; }

  onSubmit(): void {
    this.submitted = true;
    this.error = '';
    this.successMessage = '';

    if (this.registerForm.invalid) {
      this.error = 'Invalid Inputs.';
      return;
    }

    this.loading = true;

    this.authService.register(this.registerForm.value)
      .pipe(first())
      .subscribe({
        next: (response) => {
          this.successMessage = response.message || 'Registration successful! Please check your email to verify your account.';
          this.registerForm.reset();
          this.submitted = false;
          this.loading = false;
        },
        error: (err: HttpErrorResponse) => {
          this.loading = false;
          this.error = this.getServerErrorMessage(err, 'An unknown error occurred.');
        }
      });
  }

  
  private getServerErrorMessage(error: HttpErrorResponse, defaultMsg: string): string {
    if (error.error instanceof ErrorEvent) {
      return 'Network error: Please check your internet connection.';
    }
    switch (error.status) {
      case 400: return error.error?.message || 'Invalid input data.';
      case 401: return 'Unauthorized request.';
      case 403: return 'Forbidden. You cannot perform this action.';
      case 409: return error.error?.message || 'Email already exists.';
      case 500: return 'Server error. Please try again later.';
      default: return error.error?.message || defaultMsg;
    }
  }
}
