import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GestionTiendaComponent } from './gestion-tienda.component';

describe('GestionTiendaComponent', () => {
  let component: GestionTiendaComponent;
  let fixture: ComponentFixture<GestionTiendaComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionTiendaComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GestionTiendaComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
