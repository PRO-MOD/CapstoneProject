import { Component, OnInit } from '@angular/core';
import { PayslipService } from '../../../services/payslip.service';
import { Payslip } from '../../../models/payslip.model';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-view-payslips',
  templateUrl: './view-payslips.component.html',
  styleUrls: ['./view-payslips.component.css']
})
export class ViewPayslipsComponent implements OnInit {
  payslips: Payslip[] = [];
  isLoading = true;
  message = '';

  constructor(private payslipService: PayslipService) { }

  ngOnInit(): void {
    this.loadPayslips();
  }

  loadPayslips(): void {
    this.isLoading = true;
    this.payslipService.getPayslipsForEmployee().pipe(first()).subscribe({
      next: (data) => {
        
        this.payslips = data.sort((a, b) => {
          const dateA = new Date(this.getYearFromPayslip(b), a.month - 1);
          const dateB = new Date(this.getYearFromPayslip(b), b.month - 1);
          return dateB.getTime() - dateA.getTime();
        });
        this.isLoading = false;
      },
      error: (err) => {
        this.message = err.error?.message || 'Failed to load payslips. You may not have any approved payrolls yet.';
        this.isLoading = false;
      }
    });
  }
  
  
  getYearFromPayslip(payslip: Payslip): number {
  
    const currentYear = new Date().getFullYear();
    const currentMonth = new Date().getMonth() + 1;
    return (payslip.month > currentMonth) ? currentYear -1 : currentYear;
  }
  
  getMonthName(monthNumber: number): string {
    const date = new Date();
    date.setMonth(monthNumber - 1);
    return date.toLocaleString('default', { month: 'long' });
  }

  downloadPdf(payslip: Payslip): void {
    const year = this.getYearFromPayslip(payslip);
    this.payslipService.downloadPayslipPdf(year, payslip.month).pipe(first()).subscribe(blob => {
      const a = document.createElement('a');
      const objectUrl = URL.createObjectURL(blob);
      a.href = objectUrl;
      a.download = `payslip_${year}_${payslip.month}.pdf`;
      a.click();
      URL.revokeObjectURL(objectUrl);
    });
  }
}