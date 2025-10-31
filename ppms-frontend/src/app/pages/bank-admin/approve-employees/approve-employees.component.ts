import { Component, OnInit } from '@angular/core';
import { EmployeeService } from '../../../services/employee.service';
import { OrganizationService } from '../../../services/organization.service';
import { Organization } from '../../../models/organization.model';
import { Employee } from '../../../models/employee.model';
import { KycStatus } from '../../../models/kyc-status.enum';
import { first } from 'rxjs/operators';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-approve-employees',
  templateUrl: './approve-employees.component.html',
  styleUrls: ['./approve-employees.component.css']
})
export class ApproveEmployeesComponent implements OnInit {
  organizations: Organization[] = [];
  pendingEmployees: Employee[] = [];
  selectedOrgId: number | null = null;
  isLoadingOrgs = true;
  isLoadingEmployees = false;
  message = '';
  messageType: 'success' | 'danger' | 'info' = 'info';

  constructor(
    private employeeService: EmployeeService,
    private organizationService: OrganizationService
  ) { }

  ngOnInit(): void {
    this.loadOrganizations();
  }

  
  loadOrganizations(): void {
    this.isLoadingOrgs = true;
    this.organizationService.getAllRequests().pipe(first()).subscribe({
      next: (data) => {
        this.organizations = data.filter(org => org.status === KycStatus.APPROVED);
        this.isLoadingOrgs = false;
      },
      error: (err: HttpErrorResponse) => {
        this.isLoadingOrgs = false;
        this.showMessage(this.getErrorMessage(err, 'Failed to load organizations.'), 'danger');
      }
    });
  }

  
  onOrgSelect(event: Event): void {
    const orgId = (event.target as HTMLSelectElement).value;
    if (orgId) {
      this.selectedOrgId = +orgId;
      this.loadPendingEmployees();
    } else {
      this.selectedOrgId = null;
      this.pendingEmployees = [];
    }
  }

 
  loadPendingEmployees(): void {
    if (!this.selectedOrgId) return;
    this.isLoadingEmployees = true;
    this.pendingEmployees = [];
    
    this.employeeService.getPendingEmployeesForOrg(this.selectedOrgId).pipe(first()).subscribe({
      next: (data) => {
        this.pendingEmployees = data;
        this.isLoadingEmployees = false;
      },
      error: (err: HttpErrorResponse) => {
        this.isLoadingEmployees = false;
        this.showMessage(this.getErrorMessage(err, 'Failed to load pending employees.'), 'danger');
      }
    });
  }

  
  approve(empId: number): void {
    this.employeeService.approveEmployee(empId).pipe(first()).subscribe({
      next: () => {
        this.updateEmployeeStatus(empId, KycStatus.APPROVED);
        this.showMessage('Employee approved successfully!', 'success');
      },
      error: (err: HttpErrorResponse) => {
        this.showMessage(this.getErrorMessage(err, 'Failed to approve employee.'), 'danger');
      }
    });
  }

  
 reject(empId: number): void {
    const reason = prompt("Please provide a reason for rejecting this employee's KYC:");
    if (reason && reason.trim()) {
      this.employeeService.rejectEmployee(empId, reason).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Employee rejected successfully.', 'success');
          const emp = this.pendingEmployees.find(e => e.empId === empId);
          if (emp) emp.kycStatus = KycStatus.REJECTED;
        },
        error: () => this.showMessage('Failed to reject employee.', 'danger')
      });
    } else if (reason !== null) {
      alert('A reason is required for rejection.');
    }
  }

  
  private updateEmployeeStatus(empId: number, status: KycStatus): void {
    const emp = this.pendingEmployees.find(e => e.empId === empId);
    if (emp) emp.kycStatus = status;
  }

  
  private getErrorMessage(err: HttpErrorResponse, fallback: string): string {
    if (err.error instanceof ErrorEvent) {
      return 'Network error: Please check your internet connection.';
    }
    switch (err.status) {
      case 400: return err.error?.message || 'Invalid request.';
      case 401: return 'Unauthorized action. Please login.';
      case 403: return 'Forbidden action.';
      case 404: return 'Resource not found.';
      case 500: return 'Server error. Please try again later.';
      default: return err.error?.message || fallback;
    }
  }

  
  private showMessage(msg: string, type: 'success' | 'danger' | 'info'): void {
    this.message = msg;
    this.messageType = type;
    if (msg) setTimeout(() => this.message = '', 6000);
  }
}
