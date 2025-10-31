import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ConcernService, Concern } from '../../../services/concern.service';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-raise-concern',
  templateUrl: './raise-concern.component.html',
  styleUrls: ['./raise-concern.component.css']
})
export class RaiseConcernComponent implements OnInit {
  concernForm!: FormGroup;
  isSubmitting = false;
  message = '';
  messageType = '';

  
  concernHistory: Concern[] = [];
  isLoadingHistory = true;

  constructor(
    private fb: FormBuilder,
    private concernService: ConcernService
  ) { }

  ngOnInit(): void {
    const defaultMonth = new Date().toISOString().slice(0, 7);
    this.concernForm = this.fb.group({
      payrollMonth: [defaultMonth, Validators.required],
      message: ['', [Validators.required, Validators.minLength(10)]]
    });

    this.loadConcernHistory(); 
  }

 
  loadConcernHistory(): void {
    this.isLoadingHistory = true;
    this.concernService.getConcernsForEmployee().pipe(first()).subscribe({
      next: (data) => {
        this.concernHistory = data.sort((a, b) => b.concernId - a.concernId);
        this.isLoadingHistory = false;
      },
      error: () => {
      
        this.isLoadingHistory = false;
       
      }
    });
  }

  onSubmit(): void {
    if (this.concernForm.invalid) {
      this.concernForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    const [year, month] = this.concernForm.value.payrollMonth.split('-').map(Number);
    const payload = { year, month, message: this.concernForm.value.message };

    this.concernService.raiseConcern(payload).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Your concern has been submitted successfully.', 'success');
        this.concernForm.reset({ payrollMonth: new Date().toISOString().slice(0, 7) });
        this.isSubmitting = false;
        this.loadConcernHistory(); 
      },
      error: (err) => {
        this.showMessage(err.error?.message || 'Failed to submit concern.', 'danger');
        this.isSubmitting = false;
      }
    });
  }
  
  
  getStatusClass(status: string): string {
    if (status === 'RESOLVED') return 'badge bg-success';
    if (status === 'REJECTED') return 'badge bg-danger';
    if (status === 'RAISED') return 'badge bg-warning text-dark';
    return 'badge bg-secondary';
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => this.message = '', 7000);
  }
}