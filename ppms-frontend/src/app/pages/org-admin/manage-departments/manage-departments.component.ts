import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { DepartmentService } from '../../../services/department.service';
import { Department } from '../../../models/department.model';
import { first } from 'rxjs/operators';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-manage-departments',
  templateUrl: './manage-departments.component.html',
  styleUrls: ['./manage-departments.component.css']
})
export class ManageDepartmentsComponent implements OnInit {
  departmentForm!: FormGroup;
  departments: Department[] = [];
  isLoading = true;
  isSubmitting = false;
  message = '';
  messageType = '';

  constructor(
    private fb: FormBuilder,
    private departmentService: DepartmentService
  ) {}

  ngOnInit(): void {
this.departmentForm = this.fb.group({
  deptName: [
    '',
    [
      Validators.required,
      Validators.minLength(2),
      Validators.maxLength(50),
      Validators.pattern(/^[a-zA-Z\s]+$/) 
    ]
  ]
});

    this.loadDepartments();
  }

  loadDepartments(): void {
    this.isLoading = true;
    this.departmentService.getAllDepartments().pipe(first()).subscribe({
      next: (data) => {
        this.departments = data || [];
        this.isLoading = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Load Error:', err);
        this.isLoading = false;
        this.showMessage(
          err.error?.message || 'Failed to load departments. Please try again later.',
          'danger'
        );
      }
    });
  }

  onSubmit(): void {
    if (this.departmentForm.invalid) {
      this.departmentForm.markAllAsTouched();
      this.showMessage('Please correct the highlighted errors.', 'danger');
      return;
    }

    this.isSubmitting = true;
    const deptName = this.departmentForm.value.deptName.trim();

   
    if (this.departments.some(d => d.deptName.toLowerCase() === deptName.toLowerCase())) {
      this.showMessage('Department already exists.', 'danger');
      this.isSubmitting = false;
      return;
    }

    this.departmentService.createDepartment(deptName).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Department created successfully!', 'success');
        this.departmentForm.reset();
        this.loadDepartments();
        this.isSubmitting = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Create Error:', err);
        this.isSubmitting = false;

        let errorMsg = 'Failed to create department.';
        if (err.status === 400) {
          errorMsg = err.error?.message || 'Invalid department name.';
        } else if (err.status === 409) {
          errorMsg = 'A department with this name already exists.';
        } else if (err.status === 500) {
          errorMsg = 'Server error occurred. Please try again later.';
        }

        this.showMessage(errorMsg, 'danger');
      }
    });
  }

    deleteDepartment(id: number, name: string): void {
    if (confirm(`Are you sure you want to delete the department "${name}"?`)) {
      this.departmentService.deleteDepartment(id).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Department deleted successfully!', 'success');
          this.loadDepartments(); 
        },
        error: (err) => {
         
          this.showMessage(err.error?.message || 'Failed to delete department.', 'danger');
        }
      });
    }
  }


  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => this.message = '', 4000);
  }

  
  get f() {
    return this.departmentForm.controls;
  }
}
