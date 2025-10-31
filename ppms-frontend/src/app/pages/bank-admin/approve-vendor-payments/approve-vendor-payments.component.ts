import { Component, OnInit } from '@angular/core';
import { VendorService } from '../../../services/vendor.service';
import { VendorPayment } from '../../../models/vendor.model';
import { first } from 'rxjs/operators';
import { OrganizationService } from '../../../services/organization.service';
import { Organization } from '../../../models/organization.model';

@Component({
  selector: 'app-approve-vendor-payments',
  templateUrl: './approve-vendor-payments.component.html',
  styleUrls: ['./approve-vendor-payments.component.css']
})
export class ApproveVendorPaymentsComponent implements OnInit {
  pendingPayments: VendorPayment[] = [];
  organizations: Organization[] = [];
  isLoading = true;
  message = '';
  messageType = '';

  constructor(
    private vendorService: VendorService,
    private organizationService: OrganizationService 
  ) { }

  ngOnInit(): void {
    this.loadOrganizationsAndPayments();
  }
  
  
  loadOrganizationsAndPayments(): void {
    this.isLoading = true;
    this.organizationService.getAllRequests().pipe(first()).subscribe({
      next: (orgs) => {
        this.organizations = orgs;
        this.loadPendingPayments(); 
      },
      error: () => {
        this.showMessage('Failed to load organizations list.', 'danger');
        this.isLoading = false;
      }
    });
  }

  loadPendingPayments(): void {
    this.vendorService.getPendingBankApprovals().pipe(first()).subscribe({
      next: (data) => {
        this.pendingPayments = data;
        this.isLoading = false;
      },
      error: () => {
        this.showMessage('Failed to load pending vendor payments.', 'danger');
        this.isLoading = false;
      }
    });
  }

  getOrgName(orgId: number): string {
    const org = this.organizations.find(o => o.id === orgId);
    return org ? org.orgName : 'Unknown Organization';
  }

  approve(paymentId: number): void {
    this.vendorService.approvePayment(paymentId).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Vendor payment approved and processed!', 'success');
        this.loadPendingPayments(); 
      },
      error: () => this.showMessage('Failed to approve payment.', 'danger')
    });
  }

  reject(paymentId: number): void {
    const reason = prompt("Please provide a reason for rejection:");
    if (reason) {
      this.vendorService.rejectPayment(paymentId, reason).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Vendor payment rejected.', 'success');
          this.loadPendingPayments(); 
        },
        error: () => this.showMessage('Failed to reject payment.', 'danger')
      });
    }
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => this.message = '', 5000);
  }
}