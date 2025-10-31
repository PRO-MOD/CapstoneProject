import { Component, OnInit } from '@angular/core';
import { OrganizationService } from '../../../services/organization.service';
import { Organization } from '../../../models/organization.model';
import { KycStatus } from '../../../models/kyc-status.enum'; // Import the enum
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-approve-orgs',
  templateUrl: './approve-orgs.component.html',
  styleUrls: ['./approve-orgs.component.css']
})
export class ApproveOrgsComponent implements OnInit {
  pendingOrgs: Organization[] = [];
  isLoading = true;
  message = '';
  messageType = '';

  constructor(private orgService: OrganizationService) { }

  ngOnInit(): void {
    this.loadPendingOrganizations();
  }

  loadPendingOrganizations(): void {
    this.isLoading = true;
    this.orgService.getPendingRequests().pipe(first()).subscribe({
      next: (data) => {
        this.pendingOrgs = data;
        this.isLoading = false;
      },
      error: () => {
        this.showMessage('Failed to load pending organizations.', 'danger');
        this.isLoading = false;
      }
    });
  }

  approve(orgId: number): void {
    this.orgService.approveKyc(orgId).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Organization approved successfully!', 'success');
        const org = this.pendingOrgs.find(o => o.id === orgId);
        if (org) {
            org.status = KycStatus.APPROVED; 
        }
      },
      error: () => this.showMessage('Failed to approve organization.', 'danger')
    });
  }

   reject(orgId: number): void {
    const reason = prompt("Please provide a reason for rejecting this organization:");
    if (reason && reason.trim()) {
      this.orgService.rejectKyc(orgId, reason).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Organization rejected successfully.', 'success');
          const org = this.pendingOrgs.find(o => o.id === orgId);
          if (org) org.status = KycStatus.REJECTED;
        },
        error: () => this.showMessage('Failed to reject organization.', 'danger')
      });
    } else if (reason !== null) {
      alert('A reason is required for rejection.');
    }
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => {
      this.message = '';
    }, 5000);
  }
}