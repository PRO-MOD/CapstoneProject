import { Component, OnInit } from '@angular/core';
import { OrganizationService } from '../../../services/organization.service';
import { PayrollService } from '../../../services/payroll.service';
import { Organization } from '../../../models/organization.model';
import { PayrollRun, PayrollEntry } from '../../../models/payroll.model';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-approve-payrolls',
  templateUrl: './approve-payrolls.component.html',
  styleUrls: ['./approve-payrolls.component.css']
})
export class ApprovePayrollsComponent implements OnInit {
  organizations: Organization[] = [];
  pendingPayrolls: PayrollRun[] = [];
  selectedOrgId: number | null = null;
  isLoadingOrgs = true;
  isLoadingPayrolls = false;
  message = '';
  messageType = '';
  selectedPayroll: PayrollRun | null = null; 

  constructor(
    private organizationService: OrganizationService,
    private payrollService: PayrollService
  ) {}

  ngOnInit(): void {
    this.loadOrganizations();
  }

  loadOrganizations(): void {
    this.isLoadingOrgs = true;
    this.organizationService.getAllRequests().pipe(first()).subscribe({
      next: (data: Organization[]) => {
        this.organizations = data.filter(org => org.status === 'APPROVED');
        this.isLoadingOrgs = false;
      },
      error: () => {
        this.showMessage('Failed to load organizations.', 'danger');
        this.isLoadingOrgs = false;
      }
    });
  }

  onOrgSelect(event: Event): void {
    const orgId = (event.target as HTMLSelectElement).value;
    if (orgId) {
      this.selectedOrgId = +orgId;
      this.loadPendingPayrolls();
    } else {
      this.selectedOrgId = null;
      this.pendingPayrolls = [];
    }
  }

  loadPendingPayrolls(): void {
    if (!this.selectedOrgId) return;
    this.isLoadingPayrolls = true;
    this.payrollService.getPendingPayrollsForOrg(this.selectedOrgId).pipe(first()).subscribe({
      next: (data) => {
        this.pendingPayrolls = data;
        this.isLoadingPayrolls = false;
      },
      error: () => {
        this.showMessage('Failed to load pending payrolls.', 'danger');
        this.isLoadingPayrolls = false;
      }
    });
  }

  calculateTotalAmount(entries: PayrollEntry[]): number {
    if (!entries) {
      return 0;
    }
    return entries.reduce((acc, entry) => acc + entry.netSalary, 0);
  }

  approve(payrollRunId: number): void {
    this.payrollService.approvePayroll(payrollRunId).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Payroll run approved successfully!', 'success');
        const payroll = this.pendingPayrolls.find(p => p.payrollRunId === payrollRunId);
        if (payroll) payroll.status = 'APPROVED';
      },
      error: () => this.showMessage('Failed to approve payroll run.', 'danger')
    });
  }

  reject(payrollRunId: number): void {
    const reason = prompt("Please provide a reason for rejecting this payroll run:");
    if (reason && reason.trim()) {
      this.payrollService.rejectPayroll(payrollRunId, reason).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Payroll run rejected successfully.', 'success');
          const payroll = this.pendingPayrolls.find(p => p.payrollRunId === payrollRunId);
          if (payroll) payroll.status = 'REJECTED';
        },
        error: () => this.showMessage('Failed to reject payroll run.', 'danger')
      });
    } else if (reason !== null) {
      alert('A reason is required for rejection.');
    }
  }

  viewEntries(payroll: PayrollRun): void {
    this.selectedPayroll = payroll;
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => (this.message = ''), 5000);
  }
}
