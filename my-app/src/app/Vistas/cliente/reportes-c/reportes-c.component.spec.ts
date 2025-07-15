import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ReportesCComponent } from './reportes-c.component';

describe('ReportesCComponent', () => {
  let component: ReportesCComponent;
  let fixture: ComponentFixture<ReportesCComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReportesCComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ReportesCComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
