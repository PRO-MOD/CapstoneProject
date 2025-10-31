import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { NotFoundComponent } from './pages/not-found/not-found.component';
import { authGuard } from './security/auth.guard';


import { KycUploadComponent } from './pages/register/kyc-upload/kyc-upload.component';


import { DashboardComponent as OrgAdminDashboard } from './pages/org-admin/dashboard/dashboard.component';
import { DashboardComponent as BankAdminDashboard } from './pages/bank-admin/dashboard/dashboard.component';
import { DashboardComponent as EmployeeDashboard } from './pages/employee/dashboard/dashboard.component';
import { DashboardComponent as ClientDashboard } from './pages/client/dashboard/dashboard.component';
import { DashboardComponent as VendorDashboard } from './pages/vendor/dashboard/dashboard.component';


import { ManageEmployeesComponent } from './pages/org-admin/manage-employees/manage-employees.component';
import { ManageDepartmentsComponent } from './pages/org-admin/manage-departments/manage-departments.component';
import { ManageRolesComponent } from './pages/org-admin/manage-roles/manage-roles.component';
import { ManageClientsComponent } from './pages/org-admin/manage-clients/manage-clients.component';
import { ManageVendorsComponent } from './pages/org-admin/manage-vendors/manage-vendors.component';

import { ManageVendorPaymentsComponent } from './pages/org-admin/manage-vendor-payments/manage-vendor-payments.component';
import { RunPayrollComponent } from './pages/org-admin/run-payroll/run-payroll.component';
import { EditPayrollComponent } from './pages/org-admin/run-payroll/edit-payroll/edit-payroll.component';
import { ViewInvoicesComponent as OrgAdminInvoices } from './pages/org-admin/view-invoices/view-invoices.component';
import { ViewConcernsComponent } from './pages/org-admin/view-concerns/view-concerns.component';


import { ApproveOrgsComponent } from './pages/bank-admin/approve-orgs/approve-orgs.component';
import { ApproveEmployeesComponent } from './pages/bank-admin/approve-employees/approve-employees.component';
import { ApprovePayrollsComponent } from './pages/bank-admin/approve-payrolls/approve-payrolls.component';
import { ApproveVendorPaymentsComponent } from './pages/bank-admin/approve-vendor-payments/approve-vendor-payments.component';


import { ViewPayslipsComponent } from './pages/employee/view-payslips/view-payslips.component';
import { RaiseConcernComponent } from './pages/employee/raise-concern/raise-concern.component';


import { ViewInvoicesComponent as ClientInvoices } from './pages/client/view-invoices/view-invoices.component';


import { RequestPaymentComponent } from './pages/vendor/request-payment/request-payment.component';
import { ViewPaymentsComponent } from './pages/vendor/view-payments/view-payments.component';


const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'upload-kyc', component: KycUploadComponent },

  
  { path: 'org-admin/dashboard', component: OrgAdminDashboard, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'bank-admin/dashboard', component: BankAdminDashboard, canActivate: [authGuard], data: { roles: ['ROLE_BANK_ADMIN'] } },
  { path: 'employee/dashboard', component: EmployeeDashboard, canActivate: [authGuard], data: { roles: ['ROLE_EMPLOYEE'] } },
  { path: 'client/dashboard', component: ClientDashboard, canActivate: [authGuard], data: { roles: ['ROLE_CLIENT'] } },
  { path: 'vendor/dashboard', component: VendorDashboard, canActivate: [authGuard], data: { roles: ['ROLE_VENDOR'] } },

  
  { path: 'org-admin/employees', component: ManageEmployeesComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/departments', component: ManageDepartmentsComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/roles', component: ManageRolesComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/clients', component: ManageClientsComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/vendors', component: ManageVendorsComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  
  { path: 'org-admin/vendor-payments', component: ManageVendorPaymentsComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/payroll', component: RunPayrollComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/payroll/edit/:id', component: EditPayrollComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/invoices', component: OrgAdminInvoices, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },
  { path: 'org-admin/concerns', component: ViewConcernsComponent, canActivate: [authGuard], data: { roles: ['ROLE_ORG_ADMIN'] } },

 
  { path: 'bank-admin/approve-organizations', component: ApproveOrgsComponent, canActivate: [authGuard], data: { roles: ['ROLE_BANK_ADMIN'] } },
  { path: 'bank-admin/approve-employees', component: ApproveEmployeesComponent, canActivate: [authGuard], data: { roles: ['ROLE_BANK_ADMIN'] } },
  { path: 'bank-admin/approve-payrolls', component: ApprovePayrollsComponent, canActivate: [authGuard], data: { roles: ['ROLE_BANK_ADMIN'] } },
  { path: 'bank-admin/approve-vendor-payments', component: ApproveVendorPaymentsComponent, canActivate: [authGuard], data: { roles: ['ROLE_BANK_ADMIN'] } },

 
  { path: 'employee/payslips', component: ViewPayslipsComponent, canActivate: [authGuard], data: { roles: ['ROLE_EMPLOYEE'] } },
  { path: 'employee/concerns', component: RaiseConcernComponent, canActivate: [authGuard], data: { roles: ['ROLE_EMPLOYEE'] } },

 
  { path: 'client/invoices', component: ClientInvoices, canActivate: [authGuard], data: { roles: ['ROLE_CLIENT'] } },

 
  { path: 'vendor/request-payment', component: RequestPaymentComponent, canActivate: [authGuard], data: { roles: ['ROLE_VENDOR'] } },
  { path: 'vendor/payments', component: ViewPaymentsComponent, canActivate: [authGuard], data: { roles: ['ROLE_VENDOR'] } },

  
  { path: '**', component: NotFoundComponent }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
