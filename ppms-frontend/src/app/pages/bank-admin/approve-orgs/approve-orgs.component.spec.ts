import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApproveOrgsComponent } from './approve-orgs.component';

describe('ApproveOrgsComponent', () => {
  let component: ApproveOrgsComponent;
  let fixture: ComponentFixture<ApproveOrgsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ApproveOrgsComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ApproveOrgsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
