export interface Payslip {
  payrollRunId: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  organizationName: string;
  month: number;
  year: number;
  basicSalary: number;
  hra: number;
  da: number;
  otherAllowances: number;
  pf: number;
  grossSalary: number;
  bonus: number;
  deductions: number;
  netSalary: number;
  pdfUrl?: string; // Not used in this implementation, but good to have
}