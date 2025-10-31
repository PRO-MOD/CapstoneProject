export interface PayrollRun {
  payrollRunId: number;
  batchName: string;
  batchMonth: string; // "YYYY-MM"
  batchSize: number;
  status: string;
  entries: PayrollEntry[];
  rejectionReason?: string;
}

export interface PayrollEntry {
  payrollEntryId: number; // <-- FIX: ADD THIS LINE
  empId: number;
  empName: string;
  grossSalary: number;
  bonus: number;
  deductions: number;
  netSalary: number;
  status: string;
  workingHours: number;
}