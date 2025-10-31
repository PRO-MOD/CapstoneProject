import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ManageVendorPaymentsComponent } from './manage-vendor-payments.component';

describe('ManageVendorPaymentsComponent', () => {
  let component: ManageVendorPaymentsComponent;
  let fixture: ComponentFixture<ManageVendorPaymentsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ManageVendorPaymentsComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ManageVendorPaymentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
