import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RoleService } from '../../../services/role.service';
import { OrgRole } from '../../../models/role.model';
import { first } from 'rxjs/operators';

@Component({
  selector: 'app-manage-roles',
  templateUrl: './manage-roles.component.html',
  styleUrls: ['./manage-roles.component.css']
})
export class ManageRolesComponent implements OnInit {
  roleForm!: FormGroup;
  roles: OrgRole[] = [];
  isLoading = true;
  isSubmitting = false;
  message = '';
  messageType = '';
  submitted = false;

  constructor(private fb: FormBuilder, private roleService: RoleService) {}

  ngOnInit(): void {
    this.roleForm = this.fb.group({
      orgRoleName: ['', Validators.required],
      basicSalary: [0, [Validators.required, Validators.min(0)]],
      hra: [0, [Validators.required, Validators.min(0)]],
      da: [0, [Validators.required, Validators.min(0)]],
      pf: [0, [Validators.required, Validators.min(0)]],
      otherAllowances: [0, [Validators.required, Validators.min(0)]],
    });

    this.loadRoles();

   
    this.roleForm.get('basicSalary')?.valueChanges.subscribe(basic => {
      if (typeof basic === 'number' && basic > 0) {
        this.roleForm.patchValue(
          {
            hra: basic * 0.40, 
            da: basic * 0.20,  
            pf: basic * 0.12,  
          },
          { emitEvent: false } 
        );
      }
    });
  }

  get f() {
    return this.roleForm.controls;
  }

  loadRoles(): void {
    this.isLoading = true;
    this.roleService.getAllRoles().pipe(first()).subscribe({
      next: (data) => {
        this.roles = data;
        this.isLoading = false;
      },
      error: (err) => {
        this.isLoading = false;
        this.showMessage('Failed to load roles. Please try again later.', 'danger');
        console.error('Error loading roles:', err);
      }
    });
  }

  onSubmit(): void {
    this.submitted = true;
    if (this.roleForm.invalid) {
      this.showMessage('Please correct the highlighted errors before submitting.', 'danger');
      return;
    }

    this.isSubmitting = true;
    this.roleService.createRole(this.roleForm.value).pipe(first()).subscribe({
      next: () => {
        this.showMessage('Role created successfully!', 'success');
        this.roleForm.reset({ basicSalary: 0, hra: 0, da: 0, pf: 0, otherAllowances: 0 });
        this.submitted = false;
        this.loadRoles();
        this.isSubmitting = false;
      },
      error: (err) => {
        console.error('Error creating role:', err);
        this.showMessage('Failed to create role. Please try again later.', 'danger');
        this.isSubmitting = false;
      }
    });
  }

  calculateNetSalary(role: OrgRole): number {
    return role.basicSalary + role.hra + role.da + role.otherAllowances - role.pf;
  }

  private showMessage(msg: string, type: string): void {
    this.message = msg;
    this.messageType = type;
    setTimeout(() => (this.message = ''), 4000);
  }

   deleteRole(id: number, name: string): void {
    if (confirm(`Are you sure you want to delete the role "${name}"?`)) {
      this.roleService.deleteRole(id).pipe(first()).subscribe({
        next: () => {
          this.showMessage('Role deleted successfully!', 'success');
          this.loadRoles();
        },
        error: (err) => {
          this.showMessage(err.error?.message || 'Failed to delete role.', 'danger');
        }
      });
    }
  }
}
