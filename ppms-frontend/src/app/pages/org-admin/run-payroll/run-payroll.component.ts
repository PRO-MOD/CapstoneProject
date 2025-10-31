import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, FormArray, FormControl, Validators } from '@angular/forms';
import { PayrollService } from '../../../services/payroll.service';
import { EmployeeService } from '../../../services/employee.service';
import { Employee } from '../../../models/employee.model';
import { PayrollRun } from '../../../models/payroll.model';
import { first } from 'rxjs/operators';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-run-payroll',
  templateUrl: './run-payroll.component.html',
  styleUrls: ['./run-payroll.component.css']
})
export class RunPayrollComponent implements OnInit {
  payrollForm!: FormGroup;

  allApprovedEmployees: Employee[] = [];
  pastPayrollRuns: PayrollRun[] = [];
  processedEmployeeIds = new Set<number>();

  availableEmployees: Employee[] = [];

  isLoadingEmployees = true;
  isLoadingRuns = true;
  isSubmitting = false;

  message = '';
  messageType = '';

  constructor(
    private fb: FormBuilder,
    private payrollService: PayrollService,
    private employeeService: EmployeeService
  ) {}

  ngOnInit(): void {
    const currentMonth = new Date().toISOString().slice(0, 7); // YYYY-MM
    this.payrollForm = this.fb.group({
      batchName: ['', Validators.required],
      batchMonth: [currentMonth, Validators.required],
      employeeIds: this.fb.array([], [Validators.required, Validators.minLength(1)])
    });

    this.loadInitialData();

    this.payrollForm.get('batchMonth')?.valueChanges.subscribe(() => {
      this.calculateProcessedEmployees();
    });
  }

  loadInitialData(): void {
    this.isLoadingEmployees = true;
    this.isLoadingRuns = true;

    forkJoin({
      employees: this.employeeService.getAllEmployeesForOrg().pipe(first()),
      payrolls: this.payrollService.getAllPayrollRunsForOrg().pipe(first())
    }).subscribe({
      next: ({ employees, payrolls }) => {
        this.allApprovedEmployees = employees.filter(emp => emp.kycStatus === 'APPROVED');
        this.pastPayrollRuns = payrolls.sort((a, b) => b.payrollRunId - a.payrollRunId);

        this.calculateProcessedEmployees();

        this.isLoadingEmployees = false;
        this.isLoadingRuns = false;
      },
      error: () => {
        this.showMessage('Failed to load initial payroll data. Please refresh the page.', 'danger');
        this.isLoadingEmployees = false;
        this.isLoadingRuns = false;
      }
    });
  }

  private normalizeMonth(monthStr: string): string {
    // Converts "10-2025" → "2025-10", or keeps "2025-10" unchanged
    if (!monthStr) return '';
    const parts = monthStr.split('-');
    if (parts.length === 2) {
      if (parts[0].length === 4) return monthStr; // already YYYY-MM
      else return `${parts[1]}-${parts[0].padStart(2, '0')}`; // convert MM-YYYY → YYYY-MM
    }
    return monthStr;
  }

  calculateProcessedEmployees(): void {
    const selectedMonth = this.payrollForm.get('batchMonth')?.value;
    this.processedEmployeeIds.clear();
    if (!selectedMonth) return;

    const normalizedMonth = this.normalizeMonth(selectedMonth);

    this.pastPayrollRuns
      .filter(run => this.normalizeMonth(run.batchMonth) === normalizedMonth  &&  run.status !== 'REJECTED')
      .forEach(run => {
        if (run.entries) {
          run.entries.forEach(entry => this.processedEmployeeIds.add(Number(entry.empId)));
        }
      });

    this.availableEmployees = this.allApprovedEmployees.filter(
      emp => !this.processedEmployeeIds.has(Number(emp.empId))
    );

   
    const employeeIds = this.payrollForm.get('employeeIds') as FormArray;
    employeeIds.clear();

    const selectAllCheckbox = document.getElementById('selectAll') as HTMLInputElement;
    if (selectAllCheckbox) selectAllCheckbox.checked = false;

    console.log('Selected Month:', selectedMonth);
    console.log('Normalized Month:', normalizedMonth);
    console.log('All Payroll Runs:', this.pastPayrollRuns);
    console.log('Processed Employee IDs:', [...this.processedEmployeeIds]);
    console.log('Available Employees:', this.availableEmployees);
  }

  onCheckboxChange(event: any): void {
    const employeeIds: FormArray = this.payrollForm.get('employeeIds') as FormArray;
    const isChecked = (event.target as HTMLInputElement).checked;
    const value = event.target.value;

    if (isChecked) employeeIds.push(new FormControl(value));
    else {
      const index = employeeIds.controls.findIndex(x => x.value == value);
      if (index !== -1) employeeIds.removeAt(index);
    }
  }

  toggleSelectAll(event: any): void {
    const employeeIds = this.payrollForm.get('employeeIds') as FormArray;
    const isChecked = (event.target as HTMLInputElement).checked;

    employeeIds.clear();
    if (isChecked) {
      this.availableEmployees.forEach(emp => {
        employeeIds.push(new FormControl(emp.empId.toString()));
      });
    }
  }

  isEmployeeProcessed(empId: number): boolean {
    return this.processedEmployeeIds.has(Number(empId));
  }

  isEmployeeSelected(empId: number): boolean {
    const employeeIds = this.payrollForm.get('employeeIds') as FormArray;
    return employeeIds.controls.some(control => control.value == empId.toString());
  }

  get selectedEmployeeCount(): number {
    return (this.payrollForm.get('employeeIds') as FormArray).length;
  }

  onSubmit(): void {
    if (this.payrollForm.invalid) {
      this.showMessage('Please provide a batch name, month, and select at least one employee.', 'danger');
      return;
    }

    this.isSubmitting = true;
    const { batchName, batchMonth, employeeIds } = this.payrollForm.value;

    this.payrollService.runPayroll(employeeIds, batchMonth, batchName).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Payroll batch created successfully!', 'success');
        this.isSubmitting = false;
        this.payrollForm.reset({ batchMonth: batchMonth });
        (this.payrollForm.get('employeeIds') as FormArray).clear();
        this.loadInitialData();
      },
      error: (err) => {
        this.showMessage(err.error?.message || 'Failed to create payroll run.', 'danger');
        this.isSubmitting = false;
      }
    });
  }

    
  selectFirstTen(): void {
    const employeeIds = this.payrollForm.get('employeeIds') as FormArray;
    employeeIds.clear();

    const firstTen = this.availableEmployees.slice(0, 10);
    firstTen.forEach(emp => {
      employeeIds.push(new FormControl(emp.empId.toString()));
    });
  }


  getStatusClass(status: string): string {
    switch (status) {
      case 'APPROVED': return 'badge bg-success';
      case 'PENDING_BANK_APPROVAL':
      case 'INITIATED': return 'badge bg-warning text-dark';
      case 'REJECTED': return 'badge bg-danger';
      default: return 'badge bg-secondary';
    }
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => this.message = '', 7000);
  }
}
