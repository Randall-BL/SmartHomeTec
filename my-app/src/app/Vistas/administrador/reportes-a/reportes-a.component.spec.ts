import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ReportesAComponent } from './reportes-a.component';

describe('ReportesAComponent', () => {
  let component: ReportesAComponent;
  let fixture: ComponentFixture<ReportesAComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReportesAComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ReportesAComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
