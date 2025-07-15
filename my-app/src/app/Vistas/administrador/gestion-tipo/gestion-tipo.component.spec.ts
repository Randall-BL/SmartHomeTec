import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GestionTipoComponent } from './gestion-tipo.component';

describe('GestionTipoComponent', () => {
  let component: GestionTipoComponent;
  let fixture: ComponentFixture<GestionTipoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionTipoComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GestionTipoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
