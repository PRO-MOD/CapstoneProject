import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApproveVendorPaymentsComponent } from './approve-vendor-payments.component';

describe('ApproveVendorPaymentsComponent', () => {
  let component: ApproveVendorPaymentsComponent;
  let fixture: ComponentFixture<ApproveVendorPaymentsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ApproveVendorPaymentsComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ApproveVendorPaymentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
