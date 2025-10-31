import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ViewConcernsComponent } from './view-concerns.component';

describe('ViewConcernsComponent', () => {
  let component: ViewConcernsComponent;
  let fixture: ComponentFixture<ViewConcernsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ViewConcernsComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ViewConcernsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
