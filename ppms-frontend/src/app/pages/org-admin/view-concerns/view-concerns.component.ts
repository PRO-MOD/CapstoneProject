import { Component, OnInit } from '@angular/core';
import { ConcernService, Concern } from '../../../services/concern.service';
import { first } from 'rxjs/operators';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-view-concerns',
  templateUrl: './view-concerns.component.html',
  styleUrls: ['./view-concerns.component.css']
})
export class ViewConcernsComponent implements OnInit {
  concerns: Concern[] = [];
  isLoading = true;
  isProcessing = false;
  message = '';
  messageType: 'success' | 'danger' | 'warning' | '' = '';
  filterStatus: 'ALL' | 'RAISED' | 'RESOLVED' = 'RAISED';

  constructor(private concernService: ConcernService) {}

  ngOnInit(): void {
    this.loadConcerns();
  }

  
  loadConcerns(): void {
    this.isLoading = true;
    this.concernService.getAllConcernsForOrg().pipe(first()).subscribe({
      next: (data) => {
        this.concerns = (data || []).sort((a, b) => (b.concernId ?? 0) - (a.concernId ?? 0));
        this.isLoading = false;
      },
      error: (error: HttpErrorResponse) => {
        console.error('Error loading concerns:', error);
        this.isLoading = false;
        this.showMessage(this.getServerErrorMessage(error, 'Failed to load concerns.'), 'danger');
      }
    });
  }

 
  get filteredConcerns(): Concern[] {
    if (!Array.isArray(this.concerns)) return [];
    if (this.filterStatus === 'ALL') return this.concerns;
    return this.concerns.filter((c) => c.status?.toUpperCase() === this.filterStatus);
  }

  
 updateStatus(concernId: number, status: 'RESOLVED' | 'REJECTED'): void {
    const actionText = status === 'RESOLVED' ? 'resolving' : 'rejecting';
    const reason = prompt(`Please provide a reason for ${actionText} this concern:`);

    if (reason && reason.trim()) {
      this.concernService.updateConcernStatus(concernId, status, reason).pipe(first()).subscribe({
        next: () => {
          this.showMessage(`Concern has been marked as ${status.toLowerCase()}.`, 'success');
          this.loadConcerns(); 
        },
        error: () => this.showMessage('Failed to update concern status.', 'danger')
      });
    } else if (reason !== null) {
      alert('A reason is required to resolve or reject a concern.');
    }
  }
 
  getStatusClass(status: string): string {
    if (!status) return 'badge bg-secondary';
    switch (status.toUpperCase()) {
      case 'RESOLVED': return 'badge bg-success';
      case 'RAISED': return 'badge bg-warning text-dark';
      default: return 'badge bg-secondary';
    }
  }

 
  private getServerErrorMessage(error: HttpErrorResponse, defaultMsg: string): string {
    if (error.error instanceof ErrorEvent) {
      return 'Network error: Please check your internet connection.';
    }
    switch (error.status) {
      case 400: return error.error?.message || 'Invalid request parameters.';
      case 401: return 'Unauthorized request. Please log in again.';
      case 403: return 'You do not have permission for this action.';
      case 404: return 'Requested resource not found.';
      case 409: return 'Conflict occurred. Please refresh and retry.';
      case 500: return 'Internal server error. Please try again later.';
      default: return error.error?.message || defaultMsg;
    }
  }


  private showMessage(msg: string, type: 'success' | 'danger' | 'warning'): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => {
      this.message = '';
      this.messageType = '';
    }, 5000);
  }
}
