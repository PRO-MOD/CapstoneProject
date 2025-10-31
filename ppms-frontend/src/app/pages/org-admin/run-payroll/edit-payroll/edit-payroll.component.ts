import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { first } from 'rxjs/operators';
import { PayrollService } from '../../../../services/payroll.service';
import { PayrollEntryService, PayrollEntryUpdateRequest } from '../../../../services/payroll-entry.service';
import { PayrollRun, PayrollEntry } from '../../../../models/payroll.model';

@Component({
  selector: 'app-edit-payroll',
  templateUrl: './edit-payroll.component.html',
  styleUrls: ['./edit-payroll.component.css']
})
export class EditPayrollComponent implements OnInit {
  payrollRun: PayrollRun | null = null;
  isLoading = true;
  message = '';
  messageType = '';
  private payrollRunId!: number;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private payrollService: PayrollService,
    private payrollEntryService: PayrollEntryService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.payrollRunId = +id;
      this.loadPayrollRun();
    } else {
      this.showMessage('Payroll run ID not found.', 'danger');
    }
  }

  loadPayrollRun(): void {
    this.isLoading = true;
    this.payrollService.getPayrollRunById(this.payrollRunId).pipe(first()).subscribe({
      next: (data) => {
        this.payrollRun = data;
        this.isLoading = false;
      },
      error: (err) => {
        this.showMessage(err.error?.message || 'Failed to load payroll details.', 'danger');
        this.isLoading = false;
      }
    });
  }

  updateEntry(entry: PayrollEntry): void {
    
    const payload: PayrollEntryUpdateRequest = {
      empId: entry.empId,
      bonus: entry.bonus,
      deductions: entry.deductions,
      workingHours: entry.workingHours
    };
    
  
    this.payrollEntryService.updatePayrollEntry(entry.payrollEntryId, payload).pipe(first()).subscribe({
      next: (updatedEntry) => {
        const index = this.payrollRun?.entries.findIndex(e => e.payrollEntryId === updatedEntry.payrollEntryId);
        if (this.payrollRun && index !== -1) {
          this.payrollRun.entries[index!] = updatedEntry;
        }
        this.showMessage(`Entry for ${entry.empName} updated successfully. Net salary recalculated.`, 'success');
      },
      error: () => this.showMessage(`Failed to update entry for ${entry.empName}.`, 'danger')
    });
  }

 

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => (this.message = ''), 5000);
  }
}