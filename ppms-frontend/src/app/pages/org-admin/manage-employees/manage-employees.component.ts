import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { first } from 'rxjs/operators';
import { DepartmentService } from '../../../services/department.service';
import { RoleService } from '../../../services/role.service';
import { EmployeeService } from '../../../services/employee.service';
import { Department } from '../../../models/department.model';
import { OrgRole } from '../../../models/role.model';
import { Employee, BulkUploadResponse } from '../../../models/employee.model';
import { KycStatus } from '../../../models/kyc-status.enum';

@Component({
  selector: 'app-manage-employees',
  templateUrl: './manage-employees.component.html',
  styleUrls: ['./manage-employees.component.css']
})
export class ManageEmployeesComponent implements OnInit {
  employeeForm!: FormGroup;
  bulkUploadForm!: FormGroup;
  
  departments: Department[] = [];
  roles: OrgRole[] = [];
  employees: Employee[] = [];
  
  selectedFile: File | null = null;
  selectedCsvFile: File | null = null;
  selectedZipFile: File | null = null;

  isLoadingLists = true;
  isLoadingEmployees = true;
  isSubmitting = false;
  isBulkSubmitting = false;
  message = '';
  messageType = '';

  constructor(
    private fb: FormBuilder,
    private departmentService: DepartmentService,
    private roleService: RoleService,
    private employeeService: EmployeeService
  ) { }

  ngOnInit(): void {
    
    this.employeeForm = this.fb.group({
      name: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required, Validators.pattern('^\\+91[6-9]\\d{9}$')]],
      joiningDate: ['', Validators.required],
      deptId: ['', Validators.required],
      orgRoleId: ['', Validators.required],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });

   
    this.bulkUploadForm = this.fb.group({
      csvFile: [null, Validators.required],
      zipFile: [null, Validators.required]
    });

    this.loadInitialData();
    this.loadEmployees();
  }

  loadInitialData(): void {
    this.isLoadingLists = true;
    Promise.all([
      this.departmentService.getAllDepartments().pipe(first()).toPromise(),
      this.roleService.getAllRoles().pipe(first()).toPromise()
    ]).then(([depts, roles]) => {
      this.departments = depts || [];
      this.roles = roles || [];
      this.isLoadingLists = false;
    }).catch(() => {
      this.showMessage('Failed to load departments or roles.', 'danger');
      this.isLoadingLists = false;
    });
  }

  loadEmployees(): void {
    this.isLoadingEmployees = true;
    this.employeeService.getAllEmployeesForOrg().pipe(first()).subscribe({
      next: data => {
        this.employees = data.sort((a, b) => b.empId - a.empId);
        this.isLoadingEmployees = false;
      },
      error: () => {
        this.showMessage('Failed to load employee list.', 'danger');
        this.isLoadingEmployees = false;
      }
    });
  }

  
  onFileChange(event: Event): void {
    const element = event.currentTarget as HTMLInputElement;
    if (element.files && element.files.length > 0) {
      const file = element.files[0];
      if (file.type !== 'application/pdf') {
        this.showMessage('Invalid file type. Please upload a PDF document.', 'danger');
        this.selectedFile = null;
        element.value = ''; 
        return;
      }
      this.selectedFile = file;
    }
  }

 
  onSubmit(): void {
    if (this.employeeForm.invalid || !this.selectedFile) {
      this.employeeForm.markAllAsTouched();
      this.showMessage('Please fill all fields and select a valid PDF file for KYC.', 'danger');
      return;
    }

    if (this.selectedFile.type !== 'application/pdf') {
      this.showMessage('Invalid file type. Please select a PDF document.', 'danger');
      return;
    }

    this.isSubmitting = true;
    const formData = new FormData();
    const requestDto = {
      name: this.employeeForm.value.name,
      email: this.employeeForm.value.email,
      phone: this.employeeForm.value.phone,
      joiningDate: this.employeeForm.value.joiningDate,
      deptId: this.employeeForm.value.deptId,
      orgRoleId: this.employeeForm.value.orgRoleId,
      password: this.employeeForm.value.password
    };
    formData.append('request', new Blob([JSON.stringify(requestDto)], { type: 'application/json' }));
    formData.append('kycFile', this.selectedFile, this.selectedFile.name);

    this.employeeService.createEmployee(formData).pipe(first()).subscribe({
      next: (response) => {
        this.showMessage(`Employee ${response.name} created successfully! An email with credentials has been sent.`, 'success');
        this.employeeForm.reset();
        this.selectedFile = null;
        (document.getElementById('kycFile') as HTMLInputElement).value = ''; 
        this.loadEmployees();
        this.isSubmitting = false;
      },
      error: (err) => {
        this.showMessage(err.error?.message || 'Failed to create employee.', 'danger');
        this.isSubmitting = false;
      }
    });
  }

  onCsvFileChange(event: Event): void {
    const element = event.currentTarget as HTMLInputElement;
    if (element.files && element.files.length > 0) {
      this.selectedCsvFile = element.files[0];
      this.bulkUploadForm.patchValue({ csvFile: this.selectedCsvFile });
    }
  }

  onZipFileChange(event: Event): void {
    const element = event.currentTarget as HTMLInputElement;
    if (element.files && element.files.length > 0) {
      this.selectedZipFile = element.files[0];
      this.bulkUploadForm.patchValue({ zipFile: this.selectedZipFile });
    }
  }

  onBulkSubmit(): void {
    if (this.bulkUploadForm.invalid) {
      this.showMessage('Please select both a CSV and a ZIP file.', 'danger');
      return;
    }

    this.isBulkSubmitting = true;
    const formData = new FormData();
    formData.append('csvFile', this.selectedCsvFile!, this.selectedCsvFile!.name);
    formData.append('zipFile', this.selectedZipFile!, this.selectedZipFile!.name);

    this.employeeService.bulkCreateEmployees(formData).pipe(first()).subscribe({
      next: (response: BulkUploadResponse) => {
        let resultMsg = `<strong>Bulk Upload Complete!</strong><br>${response.successCount} employees were onboarded successfully.`;
        if (response.failureCount > 0) {
          resultMsg += `<br>${response.failureCount} records failed.<ul>`;
          response.errors.forEach(err => {
            resultMsg += `<li><small>${err}</small></li>`;
          });
          resultMsg += `</ul>`;
          this.showMessage(resultMsg, 'danger');
        } else {
          this.showMessage(resultMsg, 'success');
        }
        this.bulkUploadForm.reset();
        this.loadEmployees();
        this.isBulkSubmitting = false;
      },
      error: (err) => {
        this.showMessage(err.error?.message || 'A critical error occurred during bulk upload.', 'danger');
        this.isBulkSubmitting = false;
      }
    });
  }

  deleteEmployee(id: number, name: string): void {
    if (confirm(`Are you sure you want to delete the employee "${name}"? This action cannot be undone.`)) {
      this.employeeService.deleteEmployee(id).pipe(first()).subscribe({
        next: () => {
          this.showMessage(`Employee "${name}" has been deleted successfully.`, 'success');
          this.loadEmployees();
        },
        error: (err) => {
          this.showMessage(err.error?.message || `Failed to delete employee "${name}".`, 'danger');
        }
      });
    }
  }

  getKycStatusClass(status: KycStatus): string {
    switch (status) {
      case KycStatus.APPROVED: return 'badge bg-success';
      case KycStatus.PENDING_APPROVAL:
      case KycStatus.UPLOADED: return 'badge bg-warning text-dark';
      case KycStatus.REJECTED: return 'badge bg-danger';
      default: return 'badge bg-secondary';
    }
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    if (type !== 'danger') {
      setTimeout(() => this.message = '', 8000);
    }
  }
}
