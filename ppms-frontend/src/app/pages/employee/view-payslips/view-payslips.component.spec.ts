import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ViewPayslipsComponent } from './view-payslips.component';

describe('ViewPayslipsComponent', () => {
  let component: ViewPayslipsComponent;
  let fixture: ComponentFixture<ViewPayslipsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ViewPayslipsComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ViewPayslipsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
