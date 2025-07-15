import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { DispositivosService } from '../../../services/dispositivos.service';

@Component({
  selector: 'app-gestion-tipo',
  standalone: true,
  imports: [
    FormsModule, HttpClientModule
  ],
  templateUrl: './gestion-tipo.component.html',
  styleUrl: './gestion-tipo.component.css',
  providers: [DispositivosService]
})
export class GestionTipoComponent {
  nombre: string = '';
  descripcion: string = '';
  garantia: string = '';
  tipoEncontrado: boolean = false;

  constructor(
    private router: Router,
    private dispositivosService: DispositivosService
  ) {}

  backToAdmin() {
    this.router.navigate(['/sidenavA']);
  }

  Enviar() {
    console.log("Formulario enviado");

    const camposFaltantes = [];

    // Validar campos faltantes
    if (!this.nombre) camposFaltantes.push('Nombre');
    if (!this.descripcion) camposFaltantes.push('Descripción');
    if (!this.garantia) camposFaltantes.push('Garantía');

    // Si hay campos faltantes, muestra una alerta
    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
      return;
    }

    // Verificar si el tipo de dispositivo ya está registrado
    this.dispositivosService.verificarTipo(this.nombre).subscribe(
      response => {
        console.log("Tipo de dispositivo encontrado", response);
        this.tipoEncontrado = true;

        // Si el tipo existe, actualizar descripción y garantía
        this.dispositivosService.actualizarDescripcionGarantia(this.nombre, this.descripcion, this.garantia)
          .subscribe(
            updateResponse => {
              console.log('Tipo de dispositivo actualizado correctamente', updateResponse);
              alert('Actualización exitosa');
              this.backToAdmin();
            },
            updateError => {
              console.error('Error al actualizar el tipo de dispositivo', updateError);
              alert('Hubo un error al actualizar el tipo de dispositivo');
            }
          );
      },
      error => {
        if (error.status === 404) {
          console.log("El tipo de dispositivo no está registrado");
          this.tipoEncontrado = false;
          alert('Tipo de dispositivo no encontrado.');
        } else {
          console.error("Error al verificar el tipo de dispositivo", error);
          alert('Hubo un error al verificar el tipo de dispositivo');
        }
      }
    );
  }
}
