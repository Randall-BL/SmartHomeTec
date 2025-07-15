import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AgregarDispComponent } from './agregar-disp.component';

describe('AgregarDispComponent', () => {
  let component: AgregarDispComponent;
  let fixture: ComponentFixture<AgregarDispComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AgregarDispComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AgregarDispComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
