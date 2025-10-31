import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, provideHttpClient, withInterceptors } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NgxCaptchaModule } from 'ngx-captcha';
import { CommonModule } from '@angular/common';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

import { jwtInterceptor } from './security/jwt.interceptor';


import { NavbarComponent } from './components/navbar/navbar.component';
import { FooterComponent } from './components/footer/footer.component';
import { HomeComponent } from './pages/home/home.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { NotFoundComponent } from './pages/not-found/not-found.component';
import { KycUploadComponent } from './pages/register/kyc-upload/kyc-upload.component';


import { DashboardComponent as OrgAdminDashboard } from './pages/org-admin/dashboard/dashboard.component';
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
import { DashboardComponent as BankAdminDashboard } from './pages/bank-admin/dashboard/dashboard.component';
import { ApproveOrgsComponent } from './pages/bank-admin/approve-orgs/approve-orgs.component';
import { ApproveEmployeesComponent } from './pages/bank-admin/approve-employees/approve-employees.component';
import { ApprovePayrollsComponent } from './pages/bank-admin/approve-payrolls/approve-payrolls.component';
import { ApproveVendorPaymentsComponent } from './pages/bank-admin/approve-vendor-payments/approve-vendor-payments.component';
import { DashboardComponent as EmployeeDashboard } from './pages/employee/dashboard/dashboard.component';
import { ViewPayslipsComponent } from './pages/employee/view-payslips/view-payslips.component';
import { RaiseConcernComponent } from './pages/employee/raise-concern/raise-concern.component';
import { DashboardComponent as ClientDashboard } from './pages/client/dashboard/dashboard.component';
import { ViewInvoicesComponent as ClientInvoices } from './pages/client/view-invoices/view-invoices.component';
import { DashboardComponent as VendorDashboard } from './pages/vendor/dashboard/dashboard.component';
import { RequestPaymentComponent } from './pages/vendor/request-payment/request-payment.component';
import { ViewPaymentsComponent } from './pages/vendor/view-payments/view-payments.component';

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent,
    FooterComponent,
    HomeComponent,
    LoginComponent,
    RegisterComponent,
    KycUploadComponent, 
    NotFoundComponent,
    OrgAdminDashboard,
    ManageEmployeesComponent,
    ManageDepartmentsComponent,
    ManageRolesComponent,
    ManageClientsComponent,
    ManageVendorsComponent,
    ManageVendorPaymentsComponent, 
    RunPayrollComponent,
    EditPayrollComponent, 
    OrgAdminInvoices,
    ViewConcernsComponent,
    BankAdminDashboard,
    ApproveOrgsComponent,
    ApproveEmployeesComponent,
    ApprovePayrollsComponent,
    ApproveVendorPaymentsComponent,
    EmployeeDashboard,
    ViewPayslipsComponent,
    RaiseConcernComponent,
    ClientDashboard,
    ClientInvoices,
    VendorDashboard,
    RequestPaymentComponent, 
    ViewPaymentsComponent
  ],
  imports: [
    CommonModule,
    NgxCaptchaModule,
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
  ],
  providers: [
    provideHttpClient(withInterceptors([jwtInterceptor]))
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
