import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApprovePayrollsComponent } from './approve-payrolls.component';

describe('ApprovePayrollsComponent', () => {
  let component: ApprovePayrollsComponent;
  let fixture: ComponentFixture<ApprovePayrollsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ApprovePayrollsComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ApprovePayrollsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
